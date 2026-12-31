/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * JoinAndRender sample - a layer joined with a database table and rendered by
 * values of this table (Java Swing).
 *
 * What the sample shows:
 *   - Joining attributes of a vector layer with a table of an external database
 *     (Microsoft Access file opened with the UCanAccess JDBC driver)
 *   - Matching shapes with database records by a common key
 *   - Filling shapes with a color between the start and the end color, depending
 *     on the value of the selected field
 *   - Changing colors, the field and the transparency of the layer
 *
 * Key TatukGIS classes and methods used:
 *   TGIS_LayerVector.setJoinJDBC      - connects the layer with query results
 *   setJoinPrimary, setJoinForeign    - keys of the layer and of the table
 *   TGIS_ParamsRender                 - expression, range, zones and colors
 *   TGIS_Color.getRenderColor         - color calculated by the renderer
 *   TGIS_Layer.setTransparency        - transparency of the whole layer
 *   TGIS_ControlLegend                - legend with ranges of values
 *
 * Similar sample with charts: JoinAndChart. It has also the JDBC driver used
 * by this sample.
 * =============================================================================
 */
package joinandrender;

import java.awt.Color;
import java.awt.Toolkit;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JColorChooser;
import javax.swing.JOptionPane;
import tatukgis.jdk.TGIS_BrushStyle;
import tatukgis.jdk.TGIS_Color;
import tatukgis.jdk.TGIS_FrameworkUtils;
import tatukgis.jdk.TGIS_LabelPosition;
import tatukgis.jdk.TGIS_LayerSHP;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_Utils;

/**
 * Main frame of the JoinAndRender sample.
 */
public class JoinAndRenderUI extends javax.swing.JFrame {

    private Connection connection;

    public JoinAndRenderUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tlbMain = new javax.swing.JToolBar();
        btnFullExtent = new javax.swing.JButton();
        btnZoomIn = new javax.swing.JButton();
        btnZoomOut = new javax.swing.JButton();
        sepField = new javax.swing.JToolBar.Separator();
        cmbField = new javax.swing.JComboBox<>();
        sepColors = new javax.swing.JToolBar.Separator();
        pnlColorStart = new javax.swing.JPanel();
        pnlColorEnd = new javax.swing.JPanel();
        sepTransparency = new javax.swing.JToolBar.Separator();
        sldTransparency = new javax.swing.JSlider();
        splMain = new javax.swing.JSplitPane();
        GIS_Legend = new tatukgis.jdk.TGIS_ControlLegend();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();
        lblStatus = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("JoinAndRender - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });

        tlbMain.setRollover(true);

        btnFullExtent.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/FullExtent.png"))); // NOI18N
        btnFullExtent.setToolTipText("Full extent");
        btnFullExtent.setFocusable(false);
        btnFullExtent.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnFullExtent.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnFullExtent.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFullExtentActionPerformed(evt);
            }
        });
        tlbMain.add(btnFullExtent);

        btnZoomIn.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/ZoomIn.png"))); // NOI18N
        btnZoomIn.setToolTipText("Zoom in");
        btnZoomIn.setFocusable(false);
        btnZoomIn.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnZoomIn.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnZoomIn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnZoomInActionPerformed(evt);
            }
        });
        tlbMain.add(btnZoomIn);

        btnZoomOut.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/ZoomOut.png"))); // NOI18N
        btnZoomOut.setToolTipText("Zoom out");
        btnZoomOut.setFocusable(false);
        btnZoomOut.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnZoomOut.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnZoomOut.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnZoomOutActionPerformed(evt);
            }
        });
        tlbMain.add(btnZoomOut);
        tlbMain.add(sepField);

        cmbField.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "pop2000", "under18", "asia", "black", "white", "hisp_lat", "male2000", "female2000" }));
        cmbField.setToolTipText("Field used to render the layer");
        cmbField.setMaximumSize(new java.awt.Dimension(145, 24));
        cmbField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFieldActionPerformed(evt);
            }
        });
        tlbMain.add(cmbField);
        tlbMain.add(sepColors);

        pnlColorStart.setBackground(new java.awt.Color(0, 255, 255));
        pnlColorStart.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlColorStart.setToolTipText("Click to change the start color");
        pnlColorStart.setMaximumSize(new java.awt.Dimension(42, 22));
        pnlColorStart.setPreferredSize(new java.awt.Dimension(42, 22));
        pnlColorStart.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                pnlColorStartMouseClicked(evt);
            }
        });
        tlbMain.add(pnlColorStart);

        pnlColorEnd.setBackground(new java.awt.Color(0, 0, 128));
        pnlColorEnd.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlColorEnd.setToolTipText("Click to change the end color");
        pnlColorEnd.setMaximumSize(new java.awt.Dimension(42, 22));
        pnlColorEnd.setPreferredSize(new java.awt.Dimension(42, 22));
        pnlColorEnd.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                pnlColorEndMouseClicked(evt);
            }
        });
        tlbMain.add(pnlColorEnd);
        tlbMain.add(sepTransparency);

        sldTransparency.setToolTipText("Transparency");
        sldTransparency.setValue(100);
        sldTransparency.setMaximumSize(new java.awt.Dimension(140, 24));
        sldTransparency.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                sldTransparencyStateChanged(evt);
            }
        });
        tlbMain.add(sldTransparency);

        getContentPane().add(tlbMain, java.awt.BorderLayout.NORTH);

        GIS_Legend.setPreferredSize(new java.awt.Dimension(200, 560));
        GIS_Legend.setGIS_Viewer(GIS);
        splMain.setLeftComponent(GIS_Legend);

        GIS.setPreferredSize(new java.awt.Dimension(650, 560));
        splMain.setRightComponent(GIS);

        getContentPane().add(splMain, java.awt.BorderLayout.CENTER);

        lblStatus.setText("Use the slider to change transparency");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        getContentPane().add(lblStatus, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Connects with the database and opens the layer.
     */
    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        TGIS_LayerSHP ll;
        String        folder;

        folder = TGIS_Utils.GisSamplesDataDirDownload() + "/World/Countries/USA";

        try {
            connection = DriverManager.getConnection(
                "jdbc:ucanaccess://" + folder + "/Statistical/Stats.mdb;lockmdb=true;ignorecase=true", "", ""
            );
        }
        catch (SQLException ex) {
            showError(ex);
            return;
        }

        // create a layer and set label parameters
        ll = new TGIS_LayerSHP();
        ll.setPath(folder + "/States/California/tl_2008_06_county.shp");
        ll.setName("tl_2008_06_county");
        ll.setUseConfig(false);
        ll.getParams().getLabels().setField("name");
        ll.getParams().getLabels().setPattern(TGIS_BrushStyle.Clear);
        ll.getParams().getLabels().setOutlineWidth(0);
        ll.getParams().getLabels().setColor(TGIS_Color.getBlack());
        ll.getParams().getLabels().getFont().setColor(TGIS_Color.getWhite());
        ll.getParams().getLabels().setPosition((1 << TGIS_LabelPosition.MiddleCenter) | (1 << TGIS_LabelPosition.Flow));

        GIS.Add(ll);
        GIS.FullExtent();

        renderLayer();
    }//GEN-LAST:event_formWindowOpened

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        try {
            if (connection != null)
                connection.close();
        }
        catch (SQLException ex) {
            Logger.getLogger(JoinAndRenderUI.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_formWindowClosing

    /**
     * Joins the layer with the table and renders it by the selected field.
     */
    private void renderLayer() {
        TGIS_LayerVector ll;
        ResultSet        data;
        String           field;
        double           vmin;
        double           vmax;

        if (GIS.getIsEmpty()) return;

        ll = (TGIS_LayerVector) GIS.getItems().getItems(0);
        field = cmbField.getSelectedItem().toString();

        try {
            // find min and max values of the field
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT min(" + field + ") AS mini, max(" + field + ") AS maxi FROM ce2000t"
                 )) {
                rs.next();
                vmin = rs.getDouble("mini");
                vmax = rs.getDouble("maxi");
            }

            // Connect the layer with query results. The result set must be at the
            // first record, and it must stay open because the layer uses it.
            ll.setJoinJDBCQuery("SELECT * FROM ce2000t ORDER BY fips");
            data = connection.createStatement(
                ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY
            ).executeQuery(ll.getJoinJDBCQuery());
            data.next();
            ll.setJoinJDBC(data);
        }
        catch (SQLException ex) {
            showError(ex);
            return;
        }

        // set primary and foreign keys
        ll.setJoinPrimary("cntyidfp");
        ll.setJoinForeign("fips");

        // render results: 10 zones between the start and the end color
        ll.getParams().getRender().setExpression(field);
        ll.getParams().getRender().setZones(10);
        ll.getParams().getRender().setMinVal(vmin);
        ll.getParams().getRender().setMaxVal(vmax);
        ll.getParams().getRender().setStartColor(TGIS_FrameworkUtils.FromPlatformColor(pnlColorStart.getBackground()));
        ll.getParams().getRender().setEndColor(TGIS_FrameworkUtils.FromPlatformColor(pnlColorEnd.getBackground()));
        ll.getParams().getArea().setColor(TGIS_Color.getRenderColor());
        ll.getParams().getArea().setShowLegend(true);

        GIS.InvalidateWholeMap();
    }

    private void cmbFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFieldActionPerformed
        renderLayer();
    }//GEN-LAST:event_cmbFieldActionPerformed

    private void pnlColorStartMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_pnlColorStartMouseClicked
        chooseColor(pnlColorStart);
    }//GEN-LAST:event_pnlColorStartMouseClicked

    private void pnlColorEndMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_pnlColorEndMouseClicked
        chooseColor(pnlColorEnd);
    }//GEN-LAST:event_pnlColorEndMouseClicked

    /**
     * Changes the color of the panel and renders the layer with it.
     */
    private void chooseColor(javax.swing.JPanel _panel) {
        Color color;

        color = JColorChooser.showDialog(this, "Select color", _panel.getBackground());
        if (color == null) return;

        _panel.setBackground(color);
        renderLayer();
    }

    private void sldTransparencyStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_sldTransparencyStateChanged
        TGIS_LayerVector ll;

        if (GIS.getIsEmpty()) return;

        ll = (TGIS_LayerVector) GIS.getItems().getItems(0);
        ll.setTransparency(sldTransparency.getValue());
        GIS.InvalidateWholeMap();
    }//GEN-LAST:event_sldTransparencyStateChanged

    private void btnFullExtentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFullExtentActionPerformed
        GIS.FullExtent();
    }//GEN-LAST:event_btnFullExtentActionPerformed

    private void btnZoomInActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnZoomInActionPerformed
        GIS.setZoom(GIS.getZoom() * 2);
    }//GEN-LAST:event_btnZoomInActionPerformed

    private void btnZoomOutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnZoomOutActionPerformed
        GIS.setZoom(GIS.getZoom() / 2);
    }//GEN-LAST:event_btnZoomOutActionPerformed

    private void showError(Exception _ex) {
        JOptionPane.showMessageDialog(this, _ex.getMessage(), getTitle(), JOptionPane.ERROR_MESSAGE);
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
            java.util.logging.Logger.getLogger(JoinAndRenderUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(JoinAndRenderUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(JoinAndRenderUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(JoinAndRenderUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new JoinAndRenderUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private tatukgis.jdk.TGIS_ControlLegend GIS_Legend;
    private javax.swing.JButton btnFullExtent;
    private javax.swing.JButton btnZoomIn;
    private javax.swing.JButton btnZoomOut;
    private javax.swing.JComboBox<String> cmbField;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JPanel pnlColorEnd;
    private javax.swing.JPanel pnlColorStart;
    private javax.swing.JToolBar.Separator sepColors;
    private javax.swing.JToolBar.Separator sepField;
    private javax.swing.JToolBar.Separator sepTransparency;
    private javax.swing.JSlider sldTransparency;
    private javax.swing.JSplitPane splMain;
    private javax.swing.JToolBar tlbMain;
    // End of variables declaration//GEN-END:variables
}
