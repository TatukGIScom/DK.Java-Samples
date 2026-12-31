/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * FlowLayer sample - flow layer which computes the velocity in code.
 *
 * The layer has no source of data. It overrides methods of TGIS_LayerFlow:
 *   doField    - sets the velocity of each cell of the view by setVelocity
 *   doFieldKey - text which names the field; when it changes, the layer reads
 *                the field again
 *   doMaxSpeed - speed of the fastest particles
 */
package flowlayer;

import tatukgis.jdk.TGIS_Extent;
import tatukgis.jdk.TGIS_LayerFlow;
import tatukgis.jdk.TGIS_Point;

/**
 * Whirlwind: a Rankine vortex turning anticlockwise, with a weak inflow.
 */
public class WhirlwindFlow extends TGIS_LayerFlow {

    // how far the whirlwind reaches, in radii
    private static final double REACH = 8;

    // part of the speed which goes to the centre
    private static final double INFLOW = 0.3;

    private TGIS_Point centre;
    private double     radius;

    public WhirlwindFlow(TGIS_Point _centre, double _radius) {
        super();
        centre = _centre;
        radius = _radius;
    }

    public void setCentre(TGIS_Point _centre) {
        centre = _centre;
    }

    @Override
    protected boolean doField(TGIS_Extent _extent, int _cols, int _rows) {
        double  w;
        double  h;
        double  dx;
        double  dy;
        double  dist;
        double  speed;
        boolean res;

        res = false;
        w = (_extent.XMax - _extent.XMin) / _cols;
        h = (_extent.YMax - _extent.YMin) / _rows;

        for (int r = 0; r < _rows; r++) {
            for (int c = 0; c < _cols; c++) {
                // from the centre of the whirlwind to the centre of the cell
                dx = _extent.XMin + (c + 0.5) * w - centre.X;
                dy = _extent.YMax - (r + 0.5) * h - centre.Y;
                dist = Math.sqrt(dx * dx + dy * dy);
                if (dist == 0 || dist > REACH * radius) continue;

                // it turns as a solid body inside the radius and slows down
                // outside; the inflow makes spirals
                speed = dist < radius ? dist / radius : radius / dist;
                setVelocity(
                    c, r,
                    speed * (-dy - INFLOW * dx) / dist,
                    speed * ( dx - INFLOW * dy) / dist
                );
                res = true;
            }
        }
        return res;
    }

    @Override
    protected String doFieldKey() {
        return centre.X + " " + centre.Y + " " + radius;
    }

    @Override
    protected double doMaxSpeed() {
        return 1;
    }
}
