/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * Window used to connect to a WMTS server and to add its layers to the viewer.
 */
package wmtsmanager;

import java.awt.Cursor;
import java.awt.Toolkit;
import javax.swing.JOptionPane;
import tatukgis.jdk.TGIS_LayerInfo;
import tatukgis.jdk.TGIS_LayerWMTS;
import tatukgis.jdk.TGIS_Tokenizer;
import tatukgis.jdk.TGIS_ViewerWnd;

public class WMTSForm extends javax.swing.JDialog {

    private final TGIS_ViewerWnd viewer;

    public WMTSForm(java.awt.Frame _parent, TGIS_ViewerWnd _viewer) {
        super(_parent, true);
        viewer = _viewer;
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMain = new javax.swing.JPanel();
        pnlServer = new javax.swing.JPanel();
        lblServer = new javax.swing.JLabel();
        cmbServer = new javax.swing.JComboBox<>();
        btnConnect = new javax.swing.JButton();
        pnlLayer = new javax.swing.JPanel();
        lblLayer = new javax.swing.JLabel();
        cmbLayer = new javax.swing.JComboBox<>();
        pnlAdd = new javax.swing.JPanel();
        chkInvertAxis = new javax.swing.JCheckBox();
        btnAdd = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Add WMTS layer");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));
        setResizable(false);

        pnlMain.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        pnlMain.setPreferredSize(new java.awt.Dimension(820, 118));
        pnlMain.setLayout(new java.awt.GridLayout(2, 1, 0, 6));

        pnlServer.setLayout(new java.awt.BorderLayout(6, 2));

        lblServer.setText("Server");
        pnlServer.add(lblServer, java.awt.BorderLayout.NORTH);

        cmbServer.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "https://basemap.nationalmap.gov/arcgis/rest/services/USGSImageryOnly/MapServer/WMTS/1.0.0/WMTSCapabilities.xml", "https://mapy.geoportal.gov.pl/wss/service/PZGIK/ORTO/WMTS/StandardResolution" }));
        cmbServer.setEditable(true);
        pnlServer.add(cmbServer, java.awt.BorderLayout.CENTER);

        btnConnect.setText("Connect");
        btnConnect.setPreferredSize(new java.awt.Dimension(90, 26));
        btnConnect.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConnectActionPerformed(evt);
            }
        });
        pnlServer.add(btnConnect, java.awt.BorderLayout.EAST);

        pnlMain.add(pnlServer);

        pnlLayer.setLayout(new java.awt.BorderLayout(6, 2));

        lblLayer.setText("Layer; image format; tile matrix set");
        pnlLayer.add(lblLayer, java.awt.BorderLayout.NORTH);
        pnlLayer.add(cmbLayer, java.awt.BorderLayout.CENTER);

        pnlAdd.setLayout(new java.awt.BorderLayout(6, 0));

        chkInvertAxis.setText("Invert axis");
        pnlAdd.add(chkInvertAxis, java.awt.BorderLayout.CENTER);

        btnAdd.setText("Add");
        btnAdd.setEnabled(false);
        btnAdd.setPreferredSize(new java.awt.Dimension(90, 26));
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        pnlAdd.add(btnAdd, java.awt.BorderLayout.EAST);

        pnlLayer.add(pnlAdd, java.awt.BorderLayout.EAST);

        pnlMain.add(pnlLayer);

        getContentPane().add(pnlMain, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Reads the list of layers available on the server.
     */
    private void btnConnectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConnectActionPerformed
        TGIS_LayerWMTS wmts;

        cmbLayer.removeAllItems();
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            wmts = new TGIS_LayerWMTS();
            wmts.setPath(getServer());
            for (TGIS_LayerInfo info : wmts.GetAvailableLayers())
                cmbLayer.addItem(info.Name); // layer;format;tile matrix set
        }
        catch (Exception ex) {
            showError(ex);
        }
        finally {
            setCursor(null);
        }
        btnAdd.setEnabled(cmbLayer.getItemCount() > 0);
    }//GEN-LAST:event_btnConnectActionPerformed

    /**
     * Adds the selected layer to the viewer.
     */
    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        TGIS_LayerWMTS wmts;
        TGIS_Tokenizer tkn;

        tkn = new TGIS_Tokenizer();
        tkn.ExecuteEx(cmbLayer.getSelectedItem().toString(), ';', '"');
        if (tkn.getResult().getCount() < 3)
            return; // not a name of a layer: layer;format;tile matrix set

        // the path contains all parameters of the layer
        wmts = new TGIS_LayerWMTS();
        wmts.setPath(
            "[TatukGIS Layer]\n" +
            "Storage=WMTS\n" +
            "Layer=" + tkn.getResult().getStrings(0) + "\n" +
            "Url=" + getServer() + "\n" +
            "TileMatrixSet=" + tkn.getResult().getStrings(2) + "\n" +
            "ImageFormat=" + tkn.getResult().getStrings(1) + "\n" +
            "InvertAxis=" + chkInvertAxis.isSelected() + "\n"
        );

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            viewer.Add(wmts);
            if (viewer.getItems().getCount() == 1)
                viewer.FullExtent();
            else
                viewer.InvalidateWholeMap();
        }
        catch (Exception ex) {
            showError(ex);
        }
        finally {
            setCursor(null);
        }
    }//GEN-LAST:event_btnAddActionPerformed

    private String getServer() {
        return cmbServer.getSelectedItem().toString().trim();
    }

    private void showError(Exception _ex) {
        JOptionPane.showMessageDialog(this, _ex.getMessage(), getTitle(), JOptionPane.ERROR_MESSAGE);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnConnect;
    private javax.swing.JCheckBox chkInvertAxis;
    private javax.swing.JComboBox<String> cmbLayer;
    private javax.swing.JComboBox<String> cmbServer;
    private javax.swing.JLabel lblLayer;
    private javax.swing.JLabel lblServer;
    private javax.swing.JPanel pnlAdd;
    private javax.swing.JPanel pnlLayer;
    private javax.swing.JPanel pnlMain;
    private javax.swing.JPanel pnlServer;
    // End of variables declaration//GEN-END:variables
}
