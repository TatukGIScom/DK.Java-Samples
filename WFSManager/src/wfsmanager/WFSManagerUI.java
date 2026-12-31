/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * WFSManager sample - layers from Web Feature Service servers (Java Swing).
 *
 * What the sample shows:
 *   - Connecting to a WFS server and reading its layers, output formats and
 *     coordinate systems (GetCapabilities request),
 *     see WFSForm.btnGetLayersActionPerformed
 *   - Showing the description of a layer, locating it on the map
 *   - Building the address of a layer with the version, coordinate system,
 *     output format, number of features and bounding box,
 *     see WFSForm.btnAddLayerActionPerformed
 *   - Opening the layer from this address, see addCoverage
 *   - Opening a server with all its layers as one layer
 *
 * Key TatukGIS classes and methods used:
 *   TGIS_ViewerWnd            - map viewer
 *   TGIS_ControlLegend        - list of layers
 *   TGIS_FileWFS              - connection to a WFS server
 *   TGIS_WFSFeature           - description of a layer available on the server
 *   TGIS_FileWFS.MakeUrl      - address of the data
 *   TGIS_LayerWFS             - all layers of a server
 *   TGIS_Utils.GisCreateLayer - creates a layer of the type found by the path
 *   TGIS_CSFactory, ExtentFromCS
 *                             - conversion of an extent between coordinate
 *                               systems
 *
 * An internet connection is required.
 * =============================================================================
 */
package wfsmanager;

import java.awt.Toolkit;
import javax.swing.JOptionPane;
import tatukgis.jdk.TGIS_Layer;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerMode;

/**
 * Main frame of the WFSManager sample.
 */
public class WFSManagerUI extends javax.swing.JFrame {

    public WFSManagerUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tlbMain = new javax.swing.JToolBar();
        btnNew = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();
        sepMode = new javax.swing.JToolBar.Separator();
        btnFullExtent = new javax.swing.JButton();
        btnZoom = new javax.swing.JButton();
        btnDrag = new javax.swing.JButton();
        splMain = new javax.swing.JSplitPane();
        GIS_Legend = new tatukgis.jdk.TGIS_ControlLegend();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("WFSManager - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));

        tlbMain.setRollover(true);

        btnNew.setText("New layer...");
        btnNew.setToolTipText("Connect to a server and add a layer");
        btnNew.setFocusable(false);
        btnNew.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNewActionPerformed(evt);
            }
        });
        tlbMain.add(btnNew);

        btnClose.setText("Close all");
        btnClose.setToolTipText("Remove all layers");
        btnClose.setFocusable(false);
        btnClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCloseActionPerformed(evt);
            }
        });
        tlbMain.add(btnClose);
        tlbMain.add(sepMode);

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

        btnZoom.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/Zoom.png"))); // NOI18N
        btnZoom.setToolTipText("Zoom mode");
        btnZoom.setFocusable(false);
        btnZoom.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnZoom.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnZoom.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnZoomActionPerformed(evt);
            }
        });
        tlbMain.add(btnZoom);

        btnDrag.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/Drag.png"))); // NOI18N
        btnDrag.setToolTipText("Drag mode");
        btnDrag.setFocusable(false);
        btnDrag.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnDrag.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnDrag.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDragActionPerformed(evt);
            }
        });
        tlbMain.add(btnDrag);

        getContentPane().add(tlbMain, java.awt.BorderLayout.NORTH);

        GIS_Legend.setPreferredSize(new java.awt.Dimension(200, 560));
        GIS_Legend.setGIS_Viewer(GIS);
        splMain.setLeftComponent(GIS_Legend);

        GIS.setPreferredSize(new java.awt.Dimension(700, 560));
        splMain.setRightComponent(GIS);

        getContentPane().add(splMain, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnNewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNewActionPerformed
        new WFSForm(this, GIS).setVisible(true);
    }//GEN-LAST:event_btnNewActionPerformed

    /**
     * Opens the layer and adds it to the viewer.
     *
     * @param _path address of the data
     */
    public void addCoverage(String _path) {
        TGIS_Layer ll;

        try {
            ll = TGIS_Utils.GisCreateLayer("", _path);
            if (ll == null) return;

            ll.ReadConfig();
            GIS.Add(ll);
        }
        catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), getTitle(), JOptionPane.ERROR_MESSAGE);
            return;
        }

        GIS_Legend.setGIS_Layer(ll);
        if (GIS.getItems().getCount() == 1)
            GIS.FullExtent();
        else
            GIS.InvalidateWholeMap();
    }

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        GIS.Close();
    }//GEN-LAST:event_btnCloseActionPerformed

    private void btnFullExtentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFullExtentActionPerformed
        if (GIS.getIsEmpty()) return;
        GIS.FullExtent();
    }//GEN-LAST:event_btnFullExtentActionPerformed

    private void btnZoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnZoomActionPerformed
        GIS.setMode(TGIS_ViewerMode.Zoom);
    }//GEN-LAST:event_btnZoomActionPerformed

    private void btnDragActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDragActionPerformed
        GIS.setMode(TGIS_ViewerMode.Drag);
    }//GEN-LAST:event_btnDragActionPerformed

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
            java.util.logging.Logger.getLogger(WFSManagerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(WFSManagerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(WFSManagerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(WFSManagerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new WFSManagerUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private tatukgis.jdk.TGIS_ControlLegend GIS_Legend;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnDrag;
    private javax.swing.JButton btnFullExtent;
    private javax.swing.JButton btnNew;
    private javax.swing.JButton btnZoom;
    private javax.swing.JToolBar.Separator sepMode;
    private javax.swing.JSplitPane splMain;
    private javax.swing.JToolBar tlbMain;
    // End of variables declaration//GEN-END:variables
}
