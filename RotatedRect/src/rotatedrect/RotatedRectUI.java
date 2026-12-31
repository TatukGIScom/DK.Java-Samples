/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * RotatedRect sample - custom drawing on the viewer canvas with rotation and an
 * overlap (collision) test of two rotated rectangles (Java Swing).
 *
 * What the sample shows:
 *   - Loading a base map raster (world satellite image) into the GIS viewer
 *   - Using a PaintListener to draw custom graphics on top of the map
 *   - Drawing two rotated rectangles directly on the viewer canvas
 *     (one in the middle of the viewer, one following the mouse cursor)
 *   - Updating the rotation angle in real time with a javax.swing.Timer
 *   - Testing whether the rotated rectangles overlap with the Separating
 *     Axis Theorem (SAT) - the precise test
 *   - Comparing it with the axis-aligned bounding box (AABB) test - the fast
 *     but "boxy" test that reports overlaps which do not really exist
 *   - Using a bounding circle check as a quick early exit of the SAT test
 *   - Scaling the drawn graphics with the viewer PPI (high DPI screens)
 *
 * Key TatukGIS classes used:
 *   TGIS_ViewerWnd           - map viewer
 *   PaintListener.AfterPaint - called after the map has been painted
 *   PaintEvent.getCanvas     - canvas (Graphics) to draw on
 *   TGIS_ViewerWnd.getPPI    - viewer resolution used to scale the drawing
 *   Lock / Unlock            - batch map changes into a single repaint
 * =============================================================================
 */
package rotatedrect;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Stroke;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import javax.swing.Timer;
import tatukgis.jdk.PaintEvent;
import tatukgis.jdk.PaintListener;
import tatukgis.jdk.RenderEvent;
import tatukgis.jdk.TGIS_Utils;

/**
 * Main frame of the RotatedRect sample: a map viewer with two rotating
 * rectangles drawn on top of the map.
 */
public class RotatedRectUI extends javax.swing.JFrame {

    // time between two steps of the animation, in milliseconds
    private static final int TIMER_INTERVAL = 16;

    // advances the rotation angle and repaints the viewer
    private Timer timer;

    // current rotation angle in radians; increased on every timer tick
    private float angle;

    /**
     * Rectangle rotated around its center.
     */
    private static class RotatedRectangle {
        Point2D.Float   center;
        Point2D.Float[] corners;
        float           maxRadius;
    }

    public RotatedRectUI() {
        initComponents();
        initOwn();
    }

    /**
     * Connects the drawing with the viewer and creates the animation timer.
     */
    private void initOwn() {
        GIS.addPaintListener(new PaintListener() {
            @Override
            public void BeforePaint(PaintEvent _e) {
            }

            @Override
            public void BeforePaintRenderer(RenderEvent _e) {
            }

            @Override
            public void AfterPaint(PaintEvent _e) {
                drawRectangles((Graphics2D) _e.getCanvas());
            }

            @Override
            public void AfterPaintRenderer(RenderEvent _e) {
            }

            @Override
            public void PaintExtra(RenderEvent _e) {
            }
        });

        timer = new Timer(TIMER_INTERVAL, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent _e) {
                angle = angle + 0.02f; // rotate over time
                GIS.repaint();         // trigger redraw
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        GIS = new tatukgis.jdk.TGIS_ViewerWnd();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("RotatedRect - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });

        GIS.setPreferredSize(new java.awt.Dimension(800, 600));
        getContentPane().add(GIS, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        GIS.Lock();
        try {
            GIS.Open(TGIS_Utils.GisSamplesDataDirDownload() + "/World/VisibleEarth/world_8km.jpg");
            GIS.setZoom(GIS.getZoom() * 4);
        }
        finally {
            GIS.Unlock();
        }

        timer.start();
    }//GEN-LAST:event_formWindowOpened

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        timer.stop();
    }//GEN-LAST:event_formWindowClosing

    // -------------------------------------------------------------------------
    // overlap tests
    // -------------------------------------------------------------------------

    /**
     * Calculates corners of a rectangle rotated around its center.
     */
    private static RotatedRectangle rotatedCorners(
        Point2D.Float _center,
        float         _width,
        float         _height,
        float         _angle
    ) {
        final int[] xMult = { -1, 1, 1, -1 };
        final int[] yMult = { -1, -1, 1, 1 };
        RotatedRectangle result;
        float cosA, sinA, dx, dy;

        result = new RotatedRectangle();
        result.center = _center;
        result.corners = new Point2D.Float[4];

        // bounding circle radius = half of the rectangle diagonal
        result.maxRadius = (float) Math.hypot(_width / 2, _height / 2);

        cosA = (float) Math.cos(_angle);
        sinA = (float) Math.sin(_angle);

        for (int i = 0; i < 4; i++) {
            // corner offset from the center before rotation ...
            dx = xMult[i] * _width / 2;
            dy = yMult[i] * _height / 2;

            // ... rotated around the center
            result.corners[i] = new Point2D.Float(
                _center.x + (dx * cosA - dy * sinA),
                _center.y + (dx * sinA + dy * cosA)
            );
        }
        return result;
    }

    /**
     * Projects both rectangles onto the axis. If the projections do not overlap
     * then the axis separates the rectangles.
     */
    private static boolean isAxisSeparating(
        RotatedRectangle _rectA,
        RotatedRectangle _rectB,
        Point2D.Float    _axis
    ) {
        float minA, maxA, minB, maxB, dot;

        minA = _rectA.corners[0].x * _axis.x + _rectA.corners[0].y * _axis.y;
        maxA = minA;
        minB = _rectB.corners[0].x * _axis.x + _rectB.corners[0].y * _axis.y;
        maxB = minB;

        for (int i = 1; i < 4; i++) {
            dot = _rectA.corners[i].x * _axis.x + _rectA.corners[i].y * _axis.y;
            minA = Math.min(minA, dot);
            maxA = Math.max(maxA, dot);

            dot = _rectB.corners[i].x * _axis.x + _rectB.corners[i].y * _axis.y;
            minB = Math.min(minB, dot);
            maxB = Math.max(maxB, dot);
        }

        return minA > maxB || minB > maxA;
    }

    /**
     * Precise overlap test: Separating Axis Theorem. Two convex shapes do not
     * overlap only if there is an axis that separates them, and for rectangles
     * it is enough to check the normals of two edges of each rectangle.
     */
    private static boolean areOverlapping(RotatedRectangle _rectA, RotatedRectangle _rectB) {
        RotatedRectangle rect;
        Point2D.Float    axis;

        // quick rejection: bounding circles do not touch
        if (_rectA.center.distance(_rectB.center) > _rectA.maxRadius + _rectB.maxRadius)
            return false;

        for (int i = 0; i < 2; i++) {
            rect = i == 0 ? _rectA : _rectB;
            for (int j = 0; j < 2; j++) {
                // edge normal is the candidate separating axis
                axis = new Point2D.Float(
                    -(rect.corners[j + 1].y - rect.corners[j].y),
                    rect.corners[j + 1].x - rect.corners[j].x
                );
                if (isAxisSeparating(_rectA, _rectB, axis))
                    return false;
            }
        }
        return true;
    }

    /**
     * Axis-aligned bounding box of a rotated rectangle.
     */
    private static Rectangle2D.Float boundingBox(RotatedRectangle _rect) {
        Rectangle2D.Float result;

        result = new Rectangle2D.Float(_rect.corners[0].x, _rect.corners[0].y, 0, 0);
        for (int i = 1; i < 4; i++)
            result.add(_rect.corners[i]);
        return result;
    }

    // -------------------------------------------------------------------------
    // drawing
    // -------------------------------------------------------------------------

    private static void drawRotatedRect(
        Graphics2D       _canvas,
        RotatedRectangle _rect,
        Color            _fill,
        Color            _outline
    ) {
        Polygon polygon;

        polygon = new Polygon();
        for (int i = 0; i < 4; i++)
            polygon.addPoint(Math.round(_rect.corners[i].x), Math.round(_rect.corners[i].y));

        _canvas.setColor(_fill);
        _canvas.fillPolygon(polygon);
        _canvas.setColor(_outline);
        _canvas.setStroke(new BasicStroke(2));
        _canvas.drawPolygon(polygon);
    }

    private static void drawBoundingCircle(Graphics2D _canvas, RotatedRectangle _rect) {
        _canvas.drawOval(
            Math.round(_rect.center.x - _rect.maxRadius),
            Math.round(_rect.center.y - _rect.maxRadius),
            Math.round(2 * _rect.maxRadius),
            Math.round(2 * _rect.maxRadius)
        );
    }

    /**
     * Draws both rectangles and the results of the tests on top of the map.
     * Called each time the viewer has been painted.
     */
    private void drawRectangles(Graphics2D _canvas) {
        RotatedRectangle  r1, r2;
        Rectangle2D.Float aabb1, aabb2;
        boolean           isCollision, isBoxCollision;
        Point             mouse;
        float             ppi;
        Color             oldColor;
        Stroke            oldStroke;

        mouse = GIS.getMousePosition();
        if (mouse == null) // the cursor is outside of the viewer
            mouse = new Point(GIS.getWidth() / 4, GIS.getHeight() / 4);

        ppi = GIS.getPPI() / 100f;

        // rectangle 1 rotates in the middle of the viewer
        r1 = rotatedCorners(
            new Point2D.Float(GIS.getWidth() / 2f, GIS.getHeight() / 2f), 160 * ppi, 90 * ppi, angle
        );

        // rectangle 2 follows the mouse and rotates in the opposite direction
        r2 = rotatedCorners(
            new Point2D.Float(mouse.x, mouse.y), 120 * ppi, 70 * ppi, -angle * 1.3f
        );

        aabb1 = boundingBox(r1);
        aabb2 = boundingBox(r2);
        isCollision = areOverlapping(r1, r2);
        isBoxCollision = aabb1.intersects(aabb2);

        oldColor = _canvas.getColor();
        oldStroke = _canvas.getStroke();

        // bounding circles
        _canvas.setColor(new Color(166, 202, 240));
        _canvas.setStroke(new BasicStroke(
            1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[] { 1, 2 }, 0
        ));
        drawBoundingCircle(_canvas, r1);
        drawBoundingCircle(_canvas, r2);

        // axis-aligned bounding boxes
        _canvas.setColor(new Color(192, 192, 192));
        _canvas.setStroke(new BasicStroke(
            1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[] { 6, 3 }, 0
        ));
        _canvas.draw(aabb1);
        _canvas.draw(aabb2);

        // rotated rectangles - reddish when they overlap, greenish otherwise
        if (isCollision) {
            drawRotatedRect(_canvas, r1, new Color(255, 204, 204), Color.RED);
            drawRotatedRect(_canvas, r2, new Color(255, 204, 204), Color.RED);
        }
        else {
            drawRotatedRect(_canvas, r1, new Color(204, 255, 204), new Color(0, 128, 0));
            drawRotatedRect(_canvas, r2, new Color(204, 255, 204), new Color(0, 128, 0));
        }

        // results of both tests
        _canvas.setFont(getFont());
        _canvas.setColor(Color.WHITE);
        _canvas.drawString("SAT Collision (Precise): " + isCollision, 10, 20);
        _canvas.drawString("AABB Collision (Boxy): " + isBoxCollision, 10, 40);
        if (isBoxCollision && !isCollision) {
            _canvas.setColor(Color.ORANGE);
            _canvas.drawString("AABBs overlap, but actual shapes do not", 10, 60);
        }

        _canvas.setColor(oldColor);
        _canvas.setStroke(oldStroke);
    }

    public static void main(String args[]) {
        /* Set the Windows look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Windows".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(RotatedRectUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(RotatedRectUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(RotatedRectUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(RotatedRectUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new RotatedRectUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    // End of variables declaration//GEN-END:variables
}
