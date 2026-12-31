/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * FlowLayer sample - wind around buildings.
 *
 * Computes a potential flow: the wind is even far away, goes around buildings
 * and is faster between them. The result is written to two grid layers built in
 * memory, U (to the east) and V (to the north).
 */
package flowlayer;

import RemObjects.Elements.System.VarParameter;
import tatukgis.jdk.TGIS_Extent;
import tatukgis.jdk.TGIS_LayerPixel;
import tatukgis.jdk.TGIS_LayerPixelLock;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_Shape;
import tatukgis.jdk.TGIS_ShapePolygon;
import tatukgis.jdk.TGIS_Utils;

/**
 * Wind around footprints of buildings.
 */
class WindField {

    // size of a cell, in map units
    private static final double CELL_SIZE = 10;

    // steps of the relaxation of the potential, and its factor
    private static final int    STEPS = 200;
    private static final double OMEGA = 1.9;

    // fastest wind kept; the wind far from buildings is 1
    private static final double TOP_SPEED = 3;

    private final TGIS_Extent extent;
    private final int         cols;
    private final int         rows;
    private final boolean[]   solid;
    private double[]          phi;

    WindField(TGIS_Extent _extent) {
        extent = _extent;
        cols = (int) Math.round((_extent.XMax - _extent.XMin) / CELL_SIZE);
        rows = (int) Math.round((_extent.YMax - _extent.YMin) / CELL_SIZE);
        solid = new boolean[cols * rows];
    }

    int getCols() {
        return cols;
    }

    int getRows() {
        return rows;
    }

    /**
     * Marks cells which have centers inside buildings. No wind goes there.
     */
    void addBuildings(TGIS_LayerVector _buildings) {
        TGIS_Shape  shp;
        TGIS_Extent ext;
        double      dx;
        double      dy;
        int         c1;
        int         c2;
        int         r1;
        int         r2;

        dx = (extent.XMax - extent.XMin) / cols;
        dy = (extent.YMax - extent.YMin) / rows;

        for (shp = _buildings.FindFirst(extent); shp != null; shp = _buildings.FindNext()) {
            if (!(shp instanceof TGIS_ShapePolygon)) continue;

            ext = shp.getExtent();
            c1 = Math.max(0, (int) Math.floor((ext.XMin - extent.XMin) / dx));
            c2 = Math.min(cols - 1, (int) Math.floor((ext.XMax - extent.XMin) / dx));
            r1 = Math.max(0, (int) Math.floor((extent.YMax - ext.YMax) / dy));
            r2 = Math.min(rows - 1, (int) Math.floor((extent.YMax - ext.YMin) / dy));

            for (int r = r1; r <= r2; r++) {
                for (int c = c1; c <= c2; c++) {
                    if (TGIS_Utils.GisIsPointInsidePolygon(
                            TGIS_Utils.GisPoint(extent.XMin + (c + 0.5) * dx, extent.YMax - (r + 0.5) * dy),
                            (TGIS_ShapePolygon) shp))
                        solid[r * cols + c] = true;
                }
            }
        }
    }

    /**
     * Computes the potential of the wind.
     *
     * @param _from azimuth from which the wind blows, in degrees
     */
    void compute(double _from) {
        double angle;
        double ux;
        double uy;
        double sum;
        int    cnt;
        int    k;
        int[]  next;

        // potential of an even wind: it grows along the wind; rows go to the
        // south
        angle = Math.toRadians(_from + 180);
        ux = Math.sin(angle);
        uy = Math.cos(angle);
        phi = new double[cols * rows];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++)
                phi[r * cols + c] = ux * c - uy * r;
        }

        // each cell takes the mean of neighbours which are not buildings; the
        // border keeps the even wind
        next = new int[]{-1, 1, -cols, cols};
        for (int step = 0; step < STEPS; step++) {
            for (int r = 1; r < rows - 1; r++) {
                for (int c = 1; c < cols - 1; c++) {
                    k = r * cols + c;
                    if (solid[k]) continue;

                    sum = 0;
                    cnt = 0;
                    for (int n : next) {
                        if (solid[k + n]) continue;
                        sum += phi[k + n];
                        cnt++;
                    }
                    if (cnt > 0)
                        phi[k] += OMEGA * (sum / cnt - phi[k]);
                }
            }
        }
    }

    /**
     * Writes the wind, which is the gradient of the potential, to grid layers.
     */
    void write(TGIS_LayerPixel _u, TGIS_LayerPixel _v) {
        TGIS_LayerPixelLock               lockU;
        TGIS_LayerPixelLock               lockV;
        VarParameter<TGIS_LayerPixelLock> par;
        double                            u;
        double                            v;
        double                            speed;
        int                               k;

        lockU = _u.LockPixels(extent, _u.getCS(), true);
        lockV = _v.LockPixels(extent, _v.getCS(), true);
        try {
            for (int r = lockU.getBounds().Top; r <= lockU.getBounds().Bottom; r++) {
                for (int c = lockU.getBounds().Left; c <= lockU.getBounds().Right; c++) {
                    k = r * cols + c;
                    if (solid[k]) {
                        lockU.getGrid()[r][c] = _u.getNoDataValue();
                        lockV.getGrid()[r][c] = _v.getNoDataValue();
                        continue;
                    }

                    u = gradient(k, c, cols, 1);
                    v = -gradient(k, r, rows, cols);

                    // corners of buildings make peaks of the speed
                    speed = Math.sqrt(u * u + v * v);
                    if (speed > TOP_SPEED) {
                        u = u * TOP_SPEED / speed;
                        v = v * TOP_SPEED / speed;
                    }
                    lockU.getGrid()[r][c] = (float) u;
                    lockV.getGrid()[r][c] = (float) v;
                }
            }
        }
        finally {
            par = new VarParameter<>(lockU);
            _u.UnlockPixels(par);
            par = new VarParameter<>(lockV);
            _v.UnlockPixels(par);
        }
    }

    /**
     * Change of the potential along an axis: between both neighbours, or to
     * the one which is not a building.
     *
     * @param _k      index of the cell
     * @param _i      position of the cell on the axis
     * @param _count  number of cells on the axis
     * @param _stride difference of indexes of neighbours
     */
    private double gradient(int _k, int _i, int _count, int _stride) {
        boolean lo;
        boolean hi;

        lo = _i > 0 && !solid[_k - _stride];
        hi = _i < _count - 1 && !solid[_k + _stride];

        if (lo && hi)
            return (phi[_k + _stride] - phi[_k - _stride]) / 2;
        if (hi)
            return phi[_k + _stride] - phi[_k];
        if (lo)
            return phi[_k] - phi[_k - _stride];
        return 0;
    }
}
