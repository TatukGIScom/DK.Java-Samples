/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * FlowLayer sample - animated traces of a flow (Java Swing).
 *
 * A flow layer moves particles by a velocity field and draws their fading
 * trails above the map. It needs two values at each place: components of the
 * velocity (U to the east and V to the north), or a speed and a direction.
 *
 * What the sample shows:
 *   - Wind between buildings: the sample computes U and V grids in memory and
 *     TGIS_LayerFlowPixel reads them, see makeWind and WindField
 *   - Runoff on terrain: slope and aspect of an elevation grid are the speed
 *     and the direction, see makeRunoff
 *   - Whirlwind: a descendant of TGIS_LayerFlow computes the velocity in code,
 *     see WhirlwindFlow; a click on the map moves it
 *   - Properties of the traces, see applyStyle
 *
 * Key TatukGIS classes used:
 *   TGIS_LayerFlow       - base layer of animated traces
 *   TGIS_LayerFlowPixel  - traces of a velocity stored in grid layers
 *   TGIS_DemGenerator    - slope and aspect of an elevation grid
 *   TGIS_LayerPixel      - grids built in memory
 * =============================================================================
 */
package flowlayer;

import java.awt.Cursor;
import java.awt.Point;
import java.awt.Toolkit;
import java.io.File;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import tatukgis.jdk.TGIS_Color;
import tatukgis.jdk.TGIS_DemGenerator;
import tatukgis.jdk.TGIS_DemOperation;
import tatukgis.jdk.TGIS_DemOperationAspect;
import tatukgis.jdk.TGIS_DemOperationSlope;
import tatukgis.jdk.TGIS_DemSlopeMode;
import tatukgis.jdk.TGIS_LayerFlow;
import tatukgis.jdk.TGIS_LayerFlowBandMode;
import tatukgis.jdk.TGIS_LayerFlowPixel;
import tatukgis.jdk.TGIS_LayerPixel;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerMode;
import tatukgis.rtl.TPoint;

/**
 * Main frame of the FlowLayer sample.
 */
public class FlowLayerUI extends javax.swing.JFrame {

    private static final int CASE_WIND   = 0;
    private static final int CASE_RUNOFF = 1;

    private static final String FLOW_NAME = "flow";

    // values of the lists, in the order of their items
    private static final int[]    TRAILS      = {80, 92, 97};
    private static final double[] SPEEDS      = {0.5, 1, 2, 4, 8};
    private static final int[]    FRAME_TIMES = {20, 40, 80, 160, 320};
    private static final int[]    DENSITIES   = {10, 20, 40, 80};

    // item of the list of colors which is the best for each case
    private static final int[] CASE_COLORS = {0, 2, 6};

    // slope, in percent, which moves particles with the full speed
    private static final double RUNOFF_MAX_SLOPE = 4;

    // speed of the fastest particles; the wind far from buildings is 1
    private static final double WIND_MAX = 2;

    // radius of the whirlwind, in map units
    private static final double WHIRL_RADIUS = 300;

    private static final String[] CASE_INFO = {
        "WIND BETWEEN BUILDINGS\n\n"
        + "Data: footprints of buildings (buildings.shp) and a direction of the wind.\n\n"
        + "The sample computes a potential flow: the wind is even far away, goes around buildings and is faster "
        + "between them. Cells of 10 ft inside buildings are walls.\n\n"
        + "Setup:\n"
        + "1. Two grids built in memory (TGIS_LayerPixel.Build) get U (east) and V (north) by LockPixels; cells in "
        + "buildings keep the NoData value.\n"
        + "2. TGIS_LayerFlowPixel: Source = U, SourceV = V, BandMode = UV.\n"
        + "3. MaxSpeed = 2: the free wind is 1, so it moves with half of the speed.\n\n"
        + "The same setup reads U and V bands of winds or currents of a GRIB or NetCDF file.",

        "RUNOFF ON TERRAIN\n\n"
        + "Data: one elevation grid (elevation.grd).\n\n"
        + "The slope is the speed of the runoff and the aspect is the direction in which the terrain falls.\n\n"
        + "Setup:\n"
        + "1. TGIS_DemGenerator.Process with TGIS_DemOperationSlope (percent) and TGIS_DemOperationAspect (azimuth) "
        + "makes two grids of the size of the elevation grid.\n"
        + "2. TGIS_LayerFlowPixel: Source = slope, SourceV = aspect, BandMode = SpeedDirectionTo.\n"
        + "3. MaxSpeed = 4: slopes of 4% and more move with the full speed and have the last color of the ramp.\n\n"
        + "Flat cells have no aspect, so there are no particles there.",

        "WHIRLWIND\n\n"
        + "Data: none, only a formula.\n\n"
        + "A descendant of TGIS_LayerFlow overrides doField and sets the velocity of each cell of the view with "
        + "setVelocity. doFieldKey names the centre, so the layer reads the field again when it moves; doMaxSpeed is "
        + "the speed at the radius.\n\n"
        + "Setup: CS and Extent of the layer are set by the application (here those of the elevation grid), because "
        + "the layer has no source.\n\n"
        + "Click on the map to move the whirlwind."
    };

    private TGIS_LayerPixel  elevation;
    private TGIS_LayerVector buildings;
    private TGIS_LayerFlow   flow;

    // sources of the flow: slope and aspect, or U and V; they are not in the
    // viewer, so the form disposes them
    private TGIS_LayerPixel sourceA;
    private TGIS_LayerPixel sourceB;

    private Point   mouseDown;
    private boolean updating;

    public FlowLayerUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlSettings = new javax.swing.JPanel();
        cmbCase = new javax.swing.JComboBox<>();
        scrInfo = new javax.swing.JScrollPane();
        memInfo = new javax.swing.JTextArea();
        pnlStyle = new javax.swing.JPanel();
        lblWindFrom = new javax.swing.JLabel();
        cmbWindFrom = new javax.swing.JComboBox<>();
        lblColors = new javax.swing.JLabel();
        cmbColors = new javax.swing.JComboBox<>();
        lblTrail = new javax.swing.JLabel();
        cmbTrail = new javax.swing.JComboBox<>();
        lblSpeed = new javax.swing.JLabel();
        cmbSpeed = new javax.swing.JComboBox<>();
        lblFrameTime = new javax.swing.JLabel();
        cmbFrameTime = new javax.swing.JComboBox<>();
        lblDensity = new javax.swing.JLabel();
        cmbDensity = new javax.swing.JComboBox<>();
        chkAnimate = new javax.swing.JCheckBox();
        btnRestart = new javax.swing.JButton();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();
        lblStatus = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("FlowLayer - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });

        pnlSettings.setPreferredSize(new java.awt.Dimension(320, 640));
        pnlSettings.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 6, 6, 6));
        pnlSettings.setLayout(new java.awt.BorderLayout(0, 6));

        cmbCase.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Wind between buildings: computed U and V grids", "Runoff on terrain: slope and aspect of a DEM", "Whirlwind: own velocity field in code" }));
        cmbCase.setToolTipText("Where the velocity of the flow comes from");
        cmbCase.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbCaseActionPerformed(evt);
            }
        });
        pnlSettings.add(cmbCase, java.awt.BorderLayout.NORTH);

        memInfo.setEditable(false);
        memInfo.setLineWrap(true);
        memInfo.setWrapStyleWord(true);
        scrInfo.setViewportView(memInfo);

        pnlSettings.add(scrInfo, java.awt.BorderLayout.CENTER);

        pnlStyle.setLayout(new java.awt.GridLayout(0, 2, 6, 6));

        lblWindFrom.setText("Wind from");
        pnlStyle.add(lblWindFrom);

        cmbWindFrom.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "North", "Northeast", "East", "Southeast", "South", "Southwest", "West", "Northwest" }));
        cmbWindFrom.setSelectedIndex(6);
        cmbWindFrom.setToolTipText("Side from which the wind blows");
        cmbWindFrom.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbWindFromActionPerformed(evt);
            }
        });
        pnlStyle.add(cmbWindFrom);

        lblColors.setText("Colors");
        pnlStyle.add(lblColors);

        cmbColors.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "White", "Dark", "Blues1", "Ice1", "Arctic", "OrangeRed", "Turbo" }));
        cmbColors.setSelectedIndex(0);
        cmbColors.setToolTipText("Color ramp by the speed, from slow to fast, or one color");
        cmbColors.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                styleActionPerformed(evt);
            }
        });
        pnlStyle.add(cmbColors);

        lblTrail.setText("Trail");
        pnlStyle.add(lblTrail);

        cmbTrail.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Short trail", "Medium trail", "Long trail" }));
        cmbTrail.setSelectedIndex(1);
        cmbTrail.setToolTipText("Fade: the part of a trail kept from one frame to the next");
        cmbTrail.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                styleActionPerformed(evt);
            }
        });
        pnlStyle.add(cmbTrail);

        lblSpeed.setText("Speed");
        pnlStyle.add(lblSpeed);

        cmbSpeed.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "0.5 px", "1 px", "2 px", "4 px", "8 px" }));
        cmbSpeed.setSelectedIndex(2);
        cmbSpeed.setToolTipText("Pixels which a particle of the fastest flow moves in a frame");
        cmbSpeed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                styleActionPerformed(evt);
            }
        });
        pnlStyle.add(cmbSpeed);

        lblFrameTime.setText("Frame time");
        pnlStyle.add(lblFrameTime);

        cmbFrameTime.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "20 ms", "40 ms", "80 ms", "160 ms", "320 ms" }));
        cmbFrameTime.setSelectedIndex(1);
        cmbFrameTime.setToolTipText("Interval between frames; longer is slower");
        cmbFrameTime.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                styleActionPerformed(evt);
            }
        });
        pnlStyle.add(cmbFrameTime);

        lblDensity.setText("Particles");
        pnlStyle.add(lblDensity);

        cmbDensity.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "10", "20", "40", "80" }));
        cmbDensity.setSelectedIndex(2);
        cmbDensity.setToolTipText("Density of particles");
        cmbDensity.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                styleActionPerformed(evt);
            }
        });
        pnlStyle.add(cmbDensity);

        chkAnimate.setText("Animate");
        chkAnimate.setSelected(true);
        chkAnimate.setToolTipText("When off, each drawing of the map is the next frame");
        chkAnimate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                styleActionPerformed(evt);
            }
        });
        pnlStyle.add(chkAnimate);

        btnRestart.setText("Restart");
        btnRestart.setToolTipText("Starts with new particles");
        btnRestart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRestartActionPerformed(evt);
            }
        });
        pnlStyle.add(btnRestart);

        pnlSettings.add(pnlStyle, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlSettings, java.awt.BorderLayout.WEST);

        GIS.setPreferredSize(new java.awt.Dimension(740, 640));
        GIS.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                GISMousePressed(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                GISMouseReleased(evt);
            }
        });
        GIS.addMouseWheelListener(new java.awt.event.MouseWheelListener() {
            public void mouseWheelMoved(java.awt.event.MouseWheelEvent evt) {
                GISMouseWheelMoved(evt);
            }
        });
        getContentPane().add(GIS, java.awt.BorderLayout.CENTER);

        lblStatus.setText(" ");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        getContentPane().add(lblStatus, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        String path;

        path = TGIS_Utils.GisSamplesDataDirDownload() + "/Samples/3D/Building3D.ttkproject";
        if (!new File(path).exists()) {
            JOptionPane.showMessageDialog(this, "Sample data not found: " + path);
            return;
        }

        GIS.Open(path);
        elevation = (TGIS_LayerPixel) GIS.Get("elevation");
        buildings = (TGIS_LayerVector) GIS.Get("buildings");
        GIS.FullExtent();
        GIS.setMode(TGIS_ViewerMode.Drag);
        showCase();
    }//GEN-LAST:event_formWindowOpened

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        removeFlow();
    }//GEN-LAST:event_formWindowClosing

    // -------------------------------------------------------------------------
    // controls
    // -------------------------------------------------------------------------

    private void cmbCaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbCaseActionPerformed
        // colors which are the best for the case
        updating = true;
        cmbColors.setSelectedIndex(CASE_COLORS[cmbCase.getSelectedIndex()]);
        updating = false;

        showCase();
    }//GEN-LAST:event_cmbCaseActionPerformed

    private void cmbWindFromActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbWindFromActionPerformed
        showCase();
    }//GEN-LAST:event_cmbWindFromActionPerformed

    /**
     * Any change of the style is visible in the next frame.
     */
    private void styleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_styleActionPerformed
        if (updating || flow == null) return;

        applyStyle();
        if (!chkAnimate.isSelected())
            GIS.InvalidateTopmost();
    }//GEN-LAST:event_styleActionPerformed

    private void btnRestartActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRestartActionPerformed
        if (flow == null) return;

        flow.Restart();
        GIS.InvalidateTopmost();
    }//GEN-LAST:event_btnRestartActionPerformed

    private void GISMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_GISMousePressed
        mouseDown = evt.getPoint();
    }//GEN-LAST:event_GISMousePressed

    private void GISMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_GISMouseReleased
        if (!(flow instanceof WhirlwindFlow) || !SwingUtilities.isLeftMouseButton(evt)) return;

        // only a click, not a drag of the map
        if (mouseDown == null || mouseDown.distance(evt.getPoint()) > 3) return;

        ((WhirlwindFlow) flow).setCentre(GIS.ScreenToMap(new TPoint(evt.getX(), evt.getY())));
        GIS.InvalidateTopmost();
    }//GEN-LAST:event_GISMouseReleased

    private void GISMouseWheelMoved(java.awt.event.MouseWheelEvent evt) {//GEN-FIRST:event_GISMouseWheelMoved
        if (GIS.getIsEmpty()) return;

        if (evt.getWheelRotation() < 0)
            GIS.ZoomBy(8.0 / 9, evt.getX(), evt.getY());
        else
            GIS.ZoomBy(9.0 / 8, evt.getX(), evt.getY());
    }//GEN-LAST:event_GISMouseWheelMoved

    // -------------------------------------------------------------------------
    // flow layer
    // -------------------------------------------------------------------------

    /**
     * Makes a new flow layer for the selected case.
     */
    private void showCase() {
        long    start;
        boolean wind;

        if (elevation == null) return;

        removeFlow();

        start = System.currentTimeMillis();
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            switch (cmbCase.getSelectedIndex()) {
                case CASE_WIND:
                    flow = makeWind();
                    break;
                case CASE_RUNOFF:
                    flow = makeRunoff();
                    break;
                default:
                    flow = makeWhirlwind();
                    break;
            }
        }
        finally {
            setCursor(Cursor.getDefaultCursor());
        }

        // the flow is drawn above the map, so it is the last layer
        flow.setName(FLOW_NAME);
        flow.setCaption(cmbCase.getSelectedItem().toString());
        applyStyle();
        GIS.Add(flow);
        GIS.InvalidateWholeMap();

        memInfo.setText(CASE_INFO[cmbCase.getSelectedIndex()]);
        memInfo.setCaretPosition(0);
        wind = cmbCase.getSelectedIndex() == CASE_WIND;
        lblWindFrom.setEnabled(wind);
        cmbWindFrom.setEnabled(wind);
        if (sourceA == null)
            lblStatus.setText("No source: the layer computes the velocity of each view");
        else
            lblStatus.setText("Source of the flow made in " + (System.currentTimeMillis() - start) + " ms");
    }

    /**
     * Removes the flow layer, and then its sources.
     */
    private void removeFlow() {
        if (flow != null)
            GIS.Delete(flow.getName());
        flow = null;

        if (sourceA != null)
            sourceA.Dispose();
        if (sourceB != null)
            sourceB.Dispose();
        sourceA = null;
        sourceB = null;
    }

    /**
     * Wind around buildings, from computed grids.
     */
    private TGIS_LayerFlow makeWind() {
        WindField           wind;
        TGIS_LayerFlowPixel res;

        wind = new WindField(elevation.getExtent());
        wind.addBuildings(buildings);
        wind.compute(cmbWindFrom.getSelectedIndex() * 45);

        sourceA = makeGrid("wind_u", wind.getCols(), wind.getRows());
        sourceB = makeGrid("wind_v", wind.getCols(), wind.getRows());
        wind.write(sourceA, sourceB);

        res = new TGIS_LayerFlowPixel();
        res.setSource(sourceA);
        res.setSourceV(sourceB);
        res.setBandMode(TGIS_LayerFlowBandMode.UV);
        res.setMaxSpeed(WIND_MAX);
        return res;
    }

    /**
     * Water flowing down the terrain, from the slope and the aspect.
     */
    private TGIS_LayerFlow makeRunoff() {
        TGIS_LayerFlowPixel res;

        sourceA = makeDem("slope", new TGIS_DemOperationSlope(TGIS_DemSlopeMode.Percent, 1));
        sourceB = makeDem("aspect", new TGIS_DemOperationAspect(true));

        res = new TGIS_LayerFlowPixel();
        res.setSource(sourceA);
        res.setSourceV(sourceB);
        res.setBandMode(TGIS_LayerFlowBandMode.SpeedDirectionTo);
        res.setMaxSpeed(RUNOFF_MAX_SLOPE);
        return res;
    }

    /**
     * Whirlwind computed by the layer. There is no source, so the coordinate
     * system and the extent must be set.
     */
    private TGIS_LayerFlow makeWhirlwind() {
        WhirlwindFlow res;

        res = new WhirlwindFlow(TGIS_Utils.GisCenterPoint(elevation.getExtent()), WHIRL_RADIUS);
        res.setCS(elevation.getCS());
        res.setExtent(elevation.getExtent());
        return res;
    }

    /**
     * Makes an empty grid with the extent of the elevation.
     */
    private TGIS_LayerPixel makeGrid(String _name, int _cols, int _rows) {
        TGIS_LayerPixel res;

        res = new TGIS_LayerPixel();
        res.setName(_name);
        res.Build(true, elevation.getCS(), elevation.getExtent(), _cols, _rows);
        return res;
    }

    /**
     * Makes a grid of an operation on the elevation.
     */
    private TGIS_LayerPixel makeDem(String _name, TGIS_DemOperation _operation) {
        TGIS_LayerPixel res;

        res = makeGrid(_name, elevation.getBitWidth(), elevation.getBitHeight());
        new TGIS_DemGenerator().Process(elevation, elevation.getExtent(), res, _operation, null);
        return res;
    }

    /**
     * Sets properties of the flow layer from the lists.
     */
    private void applyStyle() {
        switch (cmbColors.getSelectedIndex()) {
            case 0:
                flow.setColorRamp("");
                flow.setColor(TGIS_Color.getWhite());
                break;
            case 1:
                flow.setColorRamp("");
                flow.setColor(TGIS_Color.FromRGB((byte) 20, (byte) 20, (byte) 20));
                break;
            default:
                // other items are names of ramps
                flow.setColorRamp(cmbColors.getSelectedItem().toString());
                break;
        }

        flow.setFade(TRAILS[cmbTrail.getSelectedIndex()]);
        flow.setSpeed(SPEEDS[cmbSpeed.getSelectedIndex()]);
        flow.setInterval(FRAME_TIMES[cmbFrameTime.getSelectedIndex()]);
        flow.setDensity(DENSITIES[cmbDensity.getSelectedIndex()]);
        flow.setAnimate(chkAnimate.isSelected());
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
            java.util.logging.Logger.getLogger(FlowLayerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FlowLayerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FlowLayerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FlowLayerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FlowLayerUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private javax.swing.JButton btnRestart;
    private javax.swing.JCheckBox chkAnimate;
    private javax.swing.JComboBox<String> cmbCase;
    private javax.swing.JComboBox<String> cmbColors;
    private javax.swing.JComboBox<String> cmbDensity;
    private javax.swing.JComboBox<String> cmbFrameTime;
    private javax.swing.JComboBox<String> cmbSpeed;
    private javax.swing.JComboBox<String> cmbTrail;
    private javax.swing.JComboBox<String> cmbWindFrom;
    private javax.swing.JLabel lblColors;
    private javax.swing.JLabel lblDensity;
    private javax.swing.JLabel lblFrameTime;
    private javax.swing.JLabel lblSpeed;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTrail;
    private javax.swing.JLabel lblWindFrom;
    private javax.swing.JTextArea memInfo;
    private javax.swing.JPanel pnlSettings;
    private javax.swing.JPanel pnlStyle;
    private javax.swing.JScrollPane scrInfo;
    // End of variables declaration//GEN-END:variables
}
