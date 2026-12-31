/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * PointCloudProcessing sample - colors of point clouds, meshes and rasters.
 */
package pointcloudprocessing;

import RemObjects.Elements.System.VarParameter;
import java.util.Arrays;
import tatukgis.jdk.TGIS_Color;
import tatukgis.jdk.TGIS_ColorMap;
import tatukgis.jdk.TGIS_ColorMapMode;
import tatukgis.jdk.TGIS_ColorRampNames;
import tatukgis.jdk.TGIS_Layer;
import tatukgis.jdk.TGIS_LayerPixel;
import tatukgis.jdk.TGIS_LayerPixelLock;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_Shape;
import tatukgis.jdk.TGIS_Utils;

/**
 * Sets colors of layers.
 */
class LayerStyle {

    // field with Z of a point
    private static final String FIELD_Z = "GIS_COORD_Z";

    // field of TGIS_LayerPDAL made of Red, Green and Blue
    private static final String FIELD_COLOR = "Color";

    // number of colors of points and meshes
    private static final int Z_ZONES = 10;

    // points checked to find out if a cloud has own colors
    private static final int COLOR_POINTS = 1000;

    // values of a grid read to find the range of its colors
    private static final int GRID_VALUES = 100000;

    // grids of integers with at most this range of values show classes
    private static final int MAX_CLASSES = 32;

    // colors of classes by the class number of LAS
    private static final String[] CLASS_COLORS = {
        "120:170:220:255", // created, never classified
        "120:110:220:255", // unclassified
        "175:110:40:255",  // ground
        "170:220:90:255",  // low vegetation
        "80:180:60:255",   // medium vegetation
        "20:120:40:255",   // high vegetation
        "230:60:50:255",   // building
        "230:60:200:255",  // noise
        "250:200:40:255",  // model key point
        "40:110:230:255",  // water
        "140:80:150:255",  // rail
        "250:140:60:255",  // road surface
        "200:200:60:255"   // overlap
    };

    private LayerStyle() {
    }

    /**
     * Sets colors of an open layer.
     */
    static void apply(TGIS_Layer _layer) {
        if (_layer instanceof TGIS_LayerPixel)
            styleGrid((TGIS_LayerPixel) _layer);
        else if (_layer instanceof TGIS_LayerVector && !hasColors((TGIS_LayerVector) _layer))
            styleByZ((TGIS_LayerVector) _layer);
    }

    /**
     * Checks if points have own colors. Some clouds have dimensions Red, Green
     * and Blue without any colors in them.
     */
    private static boolean hasColors(TGIS_LayerVector _layer) {
        TGIS_Shape shp;
        Object     val;

        if (_layer.FindField(FIELD_COLOR) < 0) return false;

        shp = _layer.FindFirst(_layer.getExtent());
        for (int i = 0; shp != null && i < COLOR_POINTS; i++) {
            val = shp.GetField(FIELD_COLOR);
            if (val instanceof Number && ((Number) val).longValue() != 0)
                return true;
            shp = _layer.FindNext();
        }
        return false;
    }

    /**
     * Sets colors of points or triangles by their Z.
     */
    private static void styleByZ(TGIS_LayerVector _layer) {
        double zmin;
        double zmax;

        zmin = _layer.getExtent3D().ZMin;
        zmax = _layer.getExtent3D().ZMax;
        if (!(zmax > zmin)) return;

        _layer.getParams().getRender().setExpression(FIELD_Z);
        _layer.getParams().getRender().setMinVal(zmin);
        _layer.getParams().getRender().setMaxVal(zmax);
        _layer.getParams().getRender().setZones(Z_ZONES);
        _layer.getParams().getRender().setColorRamp(
            TGIS_Utils.getGisColorRampList().ByName(TGIS_ColorRampNames.getTurbo())
        );

        // the text form also removes the Color field of TGIS_LayerPDAL
        _layer.getParams().getMarker().setColorAsText("RENDERER");
        _layer.getParams().getArea().setColor(TGIS_Color.getRenderColor());
        _layer.getParams().getArea().setOutlineColor(TGIS_Color.getRenderColor());
    }

    /**
     * Sets colors of a grid: classes have colors of LAS classes, other values
     * a color ramp between their 2nd and 98th percentile, so a few extreme
     * values do not leave other values in one color.
     */
    private static void styleGrid(TGIS_LayerPixel _layer) {
        boolean dtm;
        float[] vals;
        double  vmin;
        double  vmax;
        double  lo;
        double  hi;

        // images with many bands, like RGB, keep their colors
        if (_layer.getBandsCount() != 1) return;

        // a band of bytes, like classes, is also shown as a grid
        if (!_layer.getIsGridImage())
            _layer.setIsGridImage(true);

        // shading is good for elevation, on other values it is only a noise
        dtm = _layer.getName().startsWith("dtm");
        _layer.getParams().getPixel().setGridShadow(dtm);

        vals = readValues(_layer);
        if (vals.length == 0) return;

        // the ramp covers all values; a cell outside it has no color
        Arrays.sort(vals);
        vmin = Math.min(vals[0], _layer.getMinHeight());
        vmax = Math.max(vals[vals.length - 1], _layer.getMaxHeight());
        if (!(vmax - vmin > 1e-6)) return;

        if (vmax - vmin <= MAX_CLASSES && areIntegers(vals)) {
            styleClasses(_layer, (int) Math.round(vmin), (int) Math.round(vmax));
            return;
        }

        lo = vals[(int) (vals.length * 2L / 100)];
        hi = vals[(int) Math.min(vals.length - 1, vals.length * 98L / 100)];
        if (!(hi > lo)) {
            lo = vmin;
            hi = vmax;
        }
        _layer.GenerateRampEx(
            vmin, vmax,
            stretchColorMap(
                dtm ? TGIS_ColorRampNames.getDEMScreen() : TGIS_ColorRampNames.getTurbo(),
                100 * (lo - vmin) / (vmax - vmin),
                100 * (hi - vmin) / (vmax - vmin)
            ),
            null
        );
    }

    /**
     * Reads some values of the grid, evenly from the whole extent.
     */
    private static float[] readValues(TGIS_LayerPixel _layer) {
        TGIS_LayerPixelLock               lock;
        VarParameter<TGIS_LayerPixelLock> par;
        float[]                           res;
        float                             val;
        long                              cells;
        long                              step;
        long                              k;
        int                               cnt;

        res = new float[GRID_VALUES + 1];
        cnt = 0;
        k = 0;
        lock = _layer.LockPixels(_layer.getExtent(), _layer.getCS(), false);
        try {
            cells = (long) (lock.getBounds().Right - lock.getBounds().Left + 1)
                    * (lock.getBounds().Bottom - lock.getBounds().Top + 1);
            step = Math.max(1, cells / GRID_VALUES);

            for (int y = lock.getBounds().Top; y <= lock.getBounds().Bottom; y++) {
                for (int x = lock.getBounds().Left; x <= lock.getBounds().Right; x++) {
                    k++;
                    if (k % step != 0 || cnt >= res.length) continue;

                    val = lock.getGrid()[y][x];
                    if (Float.isNaN(val) || val == _layer.getNoDataValue()) continue;
                    res[cnt] = val;
                    cnt++;
                }
            }
        }
        finally {
            par = new VarParameter<>(lock);
            _layer.UnlockPixels(par);
        }
        return Arrays.copyOf(res, cnt);
    }

    private static boolean areIntegers(float[] _vals) {
        for (float val : _vals) {
            if (val != Math.rint(val))
                return false;
        }
        return true;
    }

    /**
     * Makes a zone for each class.
     */
    private static void styleClasses(TGIS_LayerPixel _layer, int _min, int _max) {
        _layer.getParams().getPixel().getAltitudeMapZones().Clear();
        for (int i = _min; i <= _max; i++) {
            _layer.getParams().getPixel().getAltitudeMapZones().Add(
                i + "," + i + "," + CLASS_COLORS[Math.abs(i) % CLASS_COLORS.length] + "," + i
            );
        }
    }

    /**
     * Color ramp with colors between two positions (0..100); the first and the
     * last color are used outside them.
     */
    private static TGIS_ColorMap[] stretchColorMap(String _ramp, double _low, double _high) {
        TGIS_ColorMap[] map;
        TGIS_ColorMap[] res;

        map = TGIS_Utils.getGisColorRampList().ByName(_ramp).RealizeColorMap(TGIS_ColorMapMode.Continuous, 0, false);
        res = new TGIS_ColorMap[map.length + 2];
        res[0] = colorAt(0, map[0].RGB);
        for (int i = 0; i < map.length; i++)
            res[i + 1] = colorAt(_low + map[i].Index * (_high - _low) / 100, map[i].RGB);
        res[res.length - 1] = colorAt(100, map[map.length - 1].RGB);
        return res;
    }

    private static TGIS_ColorMap colorAt(double _index, TGIS_Color _color) {
        TGIS_ColorMap res;

        res = new TGIS_ColorMap();
        res.Index = _index;
        res.RGB = _color;
        return res;
    }
}
