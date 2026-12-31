/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * Window used to connect to a WFS server and to add its layers to the viewer.
 */
package wfsmanager;

import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Toolkit;
import java.net.URI;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import tatukgis.jdk.TGIS_CSCoordinateSystem;
import tatukgis.jdk.TGIS_CSFactory;
import tatukgis.jdk.TGIS_CSUnknownCoordinateSystem;
import tatukgis.jdk.TGIS_Extent;
import tatukgis.jdk.TGIS_FileWFS;
import tatukgis.jdk.TGIS_LayerWFS;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerWnd;
import tatukgis.jdk.TGIS_WFSFeature;

public class WFSForm extends javax.swing.JDialog {

    private static final int GIS_EPSG_WGS84 = 4326;

    private final WFSManagerUI   mainForm;
    private final TGIS_ViewerWnd viewer;
    private final TGIS_FileWFS   wfs;

    /**
     * Layer of the server as an object of a tree node.
     */
    private static class LayerItem {
        private final TGIS_WFSFeature feature;

        LayerItem(TGIS_WFSFeature _feature) {
            feature = _feature;
        }

        @Override
        public String toString() {
            return feature.Name;
        }
    }

    public WFSForm(WFSManagerUI _parent, TGIS_ViewerWnd _viewer) {
        super(_parent, true);
        mainForm = _parent;
        viewer = _viewer;
        wfs = new TGIS_FileWFS(null, null);
        wfs.setTimeOut(15000);

        initComponents();
        treLayers.setModel(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        popLayer = new javax.swing.JPopupMenu();
        mnuLocate = new javax.swing.JMenuItem();
        mnuMetadata = new javax.swing.JMenuItem();
        pnlServer = new javax.swing.JPanel();
        lblUrl = new javax.swing.JLabel();
        cmbUrl = new javax.swing.JComboBox<>();
        btnGetLayers = new javax.swing.JButton();
        splLayers = new javax.swing.JSplitPane();
        scrLayers = new javax.swing.JScrollPane();
        treLayers = new javax.swing.JTree();
        scrInfo = new javax.swing.JScrollPane();
        memInfo = new javax.swing.JTextArea();
        pnlBottom = new javax.swing.JPanel();
        grpOptions = new javax.swing.JPanel();
        pnlRequest = new javax.swing.JPanel();
        pnlParameters = new javax.swing.JPanel();
        lblParameters = new javax.swing.JLabel();
        edtParameters = new javax.swing.JTextField();
        pnlVersion = new javax.swing.JPanel();
        lblVersion = new javax.swing.JLabel();
        cmbVersion = new javax.swing.JComboBox<>();
        pnlFormat = new javax.swing.JPanel();
        pnlOutputFormat = new javax.swing.JPanel();
        lblOutputFormat = new javax.swing.JLabel();
        cmbOutputFormat = new javax.swing.JComboBox<>();
        pnlCoordSys = new javax.swing.JPanel();
        lblCoordSys = new javax.swing.JLabel();
        cmbCoordSys = new javax.swing.JComboBox<>();
        grpFilter = new javax.swing.JPanel();
        pnlLimits = new javax.swing.JPanel();
        chkStartIndex = new javax.swing.JCheckBox();
        edtStartIndex = new javax.swing.JTextField();
        chkMaxFeatures = new javax.swing.JCheckBox();
        edtMaxFeatures = new javax.swing.JTextField();
        chkReverse = new javax.swing.JCheckBox();
        pnlBox = new javax.swing.JPanel();
        chkBoundingBox = new javax.swing.JCheckBox();
        chkClipByVisible = new javax.swing.JCheckBox();
        edtXMin = new javax.swing.JTextField();
        edtXMax = new javax.swing.JTextField();
        edtYMin = new javax.swing.JTextField();
        edtYMax = new javax.swing.JTextField();
        pnlButtons = new javax.swing.JPanel();
        btnOpenUrl = new javax.swing.JButton();
        btnAddLayer = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();

        mnuLocate.setText("Locate on map");
        mnuLocate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mnuLocateActionPerformed(evt);
            }
        });
        popLayer.add(mnuLocate);

        mnuMetadata.setText("Open metadata");
        mnuMetadata.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mnuMetadataActionPerformed(evt);
            }
        });
        popLayer.add(mnuMetadata);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Add WFS layer");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));
        setResizable(false);

        pnlServer.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 4, 8));
        pnlServer.setLayout(new java.awt.BorderLayout(6, 0));

        lblUrl.setText("URL");
        pnlServer.add(lblUrl, java.awt.BorderLayout.WEST);

        cmbUrl.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "https://service.pdok.nl/cbs/gebiedsindelingen/2023/wfs/v1_0?request=GetCapabilities&service=WFS", "https://demo.mapserver.org/cgi-bin/wfs?SERVICE=WFS&VERSION=1.0.0&REQUEST=GetCapabilities" }));
        cmbUrl.setEditable(true);
        pnlServer.add(cmbUrl, java.awt.BorderLayout.CENTER);

        btnGetLayers.setText("Get layers");
        btnGetLayers.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGetLayersActionPerformed(evt);
            }
        });
        pnlServer.add(btnGetLayers, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlServer, java.awt.BorderLayout.NORTH);

        splLayers.setResizeWeight(0.5);

        scrLayers.setPreferredSize(new java.awt.Dimension(340, 240));

        treLayers.setComponentPopupMenu(popLayer);
        treLayers.addTreeSelectionListener(new javax.swing.event.TreeSelectionListener() {
            public void valueChanged(javax.swing.event.TreeSelectionEvent evt) {
                treLayersValueChanged(evt);
            }
        });
        scrLayers.setViewportView(treLayers);

        splLayers.setLeftComponent(scrLayers);

        scrInfo.setPreferredSize(new java.awt.Dimension(340, 240));

        memInfo.setEditable(false);
        memInfo.setLineWrap(true);
        memInfo.setWrapStyleWord(true);
        scrInfo.setViewportView(memInfo);

        splLayers.setRightComponent(scrInfo);

        getContentPane().add(splLayers, java.awt.BorderLayout.CENTER);

        pnlBottom.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 4, 8));
        pnlBottom.setLayout(new javax.swing.BoxLayout(pnlBottom, javax.swing.BoxLayout.Y_AXIS));

        grpOptions.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Options"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpOptions.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        pnlRequest.setLayout(new java.awt.GridLayout(1, 2, 8, 0));

        pnlParameters.setLayout(new java.awt.BorderLayout(0, 2));

        lblParameters.setText("Additional parameters");
        pnlParameters.add(lblParameters, java.awt.BorderLayout.NORTH);
        pnlParameters.add(edtParameters, java.awt.BorderLayout.CENTER);

        pnlRequest.add(pnlParameters);

        pnlVersion.setLayout(new java.awt.BorderLayout(0, 2));

        lblVersion.setText("Version");
        pnlVersion.add(lblVersion, java.awt.BorderLayout.NORTH);

        cmbVersion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "1.0.0", "1.1.0", "2.0.0" }));
        pnlVersion.add(cmbVersion, java.awt.BorderLayout.CENTER);

        pnlRequest.add(pnlVersion);

        grpOptions.add(pnlRequest);

        pnlFormat.setLayout(new java.awt.GridLayout(1, 2, 8, 0));

        pnlOutputFormat.setLayout(new java.awt.BorderLayout(0, 2));

        lblOutputFormat.setText("Output format");
        pnlOutputFormat.add(lblOutputFormat, java.awt.BorderLayout.NORTH);
        pnlOutputFormat.add(cmbOutputFormat, java.awt.BorderLayout.CENTER);

        pnlFormat.add(pnlOutputFormat);

        pnlCoordSys.setLayout(new java.awt.BorderLayout(0, 2));

        lblCoordSys.setText("Coordinate system");
        pnlCoordSys.add(lblCoordSys, java.awt.BorderLayout.NORTH);

        cmbCoordSys.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbCoordSysActionPerformed(evt);
            }
        });
        pnlCoordSys.add(cmbCoordSys, java.awt.BorderLayout.CENTER);

        pnlFormat.add(pnlCoordSys);

        grpOptions.add(pnlFormat);

        pnlBottom.add(grpOptions);

        grpFilter.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Filtering"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpFilter.setLayout(new java.awt.GridLayout(1, 2, 8, 0));

        pnlLimits.setLayout(new java.awt.GridLayout(3, 2, 6, 2));

        chkStartIndex.setText("Start index");
        chkStartIndex.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkStartIndexActionPerformed(evt);
            }
        });
        pnlLimits.add(chkStartIndex);

        edtStartIndex.setEnabled(false);
        edtStartIndex.setText("1");
        pnlLimits.add(edtStartIndex);

        chkMaxFeatures.setText("Maximum features");
        chkMaxFeatures.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkMaxFeaturesActionPerformed(evt);
            }
        });
        pnlLimits.add(chkMaxFeatures);

        edtMaxFeatures.setEnabled(false);
        edtMaxFeatures.setText("100");
        pnlLimits.add(edtMaxFeatures);

        chkReverse.setText("Reverse X/Y");
        pnlLimits.add(chkReverse);

        grpFilter.add(pnlLimits);

        pnlBox.setLayout(new java.awt.GridLayout(3, 2, 6, 2));

        chkBoundingBox.setText("Bounding box");
        chkBoundingBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkBoundingBoxActionPerformed(evt);
            }
        });
        pnlBox.add(chkBoundingBox);

        chkClipByVisible.setText("Clip by visible extent");
        chkClipByVisible.setEnabled(false);
        chkClipByVisible.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkClipByVisibleActionPerformed(evt);
            }
        });
        pnlBox.add(chkClipByVisible);

        edtXMin.setEnabled(false);
        edtXMin.setToolTipText("XMin");
        pnlBox.add(edtXMin);

        edtXMax.setEnabled(false);
        edtXMax.setToolTipText("XMax");
        pnlBox.add(edtXMax);

        edtYMin.setEnabled(false);
        edtYMin.setToolTipText("YMin");
        pnlBox.add(edtYMin);

        edtYMax.setEnabled(false);
        edtYMax.setToolTipText("YMax");
        pnlBox.add(edtYMax);

        grpFilter.add(pnlBox);

        pnlBottom.add(grpFilter);

        pnlButtons.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 6, 4));

        btnOpenUrl.setText("Open URL");
        btnOpenUrl.setToolTipText("Open all layers of the server");
        btnOpenUrl.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOpenUrlActionPerformed(evt);
            }
        });
        pnlButtons.add(btnOpenUrl);

        btnAddLayer.setText("Add layer");
        btnAddLayer.setEnabled(false);
        btnAddLayer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddLayerActionPerformed(evt);
            }
        });
        pnlButtons.add(btnAddLayer);

        btnCancel.setText("Close");
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });
        pnlButtons.add(btnCancel);

        pnlBottom.add(pnlButtons);

        getContentPane().add(pnlBottom, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // -------------------------------------------------------------------------
    // server
    // -------------------------------------------------------------------------

    /**
     * Reads the list of layers available on the server.
     */
    private void btnGetLayersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGetLayersActionPerformed
        DefaultMutableTreeNode root;

        if (getUrl().isEmpty()) return;

        treLayers.setModel(null);
        memInfo.setText("");

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            wfs.Load(getUrl());
        }
        catch (Exception ex) {
            showError(ex.getMessage());
            return;
        }
        finally {
            setCursor(null);
        }

        if (wfs.getError() != null && !wfs.getError().isEmpty()) {
            showError(wfs.getError());
            return;
        }

        cmbOutputFormat.removeAllItems();
        cmbOutputFormat.addItem("");
        for (int i = 0; i < wfs.getDataFormats().getCount(); i++)
            cmbOutputFormat.addItem(wfs.getDataFormats().getStrings(i));

        root = new DefaultMutableTreeNode(wfs.getPath());
        for (int i = 0; i < wfs.getFeaturesCount(); i++)
            root.add(new DefaultMutableTreeNode(new LayerItem(wfs.getFeature(i))));
        treLayers.setModel(new DefaultTreeModel(root));
        treLayers.setSelectionRow(0);
    }//GEN-LAST:event_btnGetLayersActionPerformed

    private String getUrl() {
        return cmbUrl.getSelectedItem().toString().trim();
    }

    /**
     * Layer selected in the tree or null.
     */
    private TGIS_WFSFeature getSelectedFeature() {
        Object                 item;
        DefaultMutableTreeNode node;

        node = (DefaultMutableTreeNode) treLayers.getLastSelectedPathComponent();
        if (node == null) return null;

        item = node.getUserObject();
        return item instanceof LayerItem ? ((LayerItem) item).feature : null;
    }

    /**
     * Shows information about the selected layer, or about the server.
     */
    private void treLayersValueChanged(javax.swing.event.TreeSelectionEvent evt) {//GEN-FIRST:event_treLayersValueChanged
        TGIS_WFSFeature fea;
        StringBuilder   info;

        fea = getSelectedFeature();
        info = new StringBuilder();
        cmbCoordSys.removeAllItems();

        if (fea != null) {
            info.append("Title : ").append(fea.Title).append("\n");
            if (fea.Description != null && !fea.Description.isEmpty())
                info.append("Description : ").append(fea.Description).append("\n");
            else
                info.append("Keywords : ").append(fea.Keywords).append("\n");
            info.append("Default SRS : ").append(fea.DefaultSRS).append("\n");
            info.append("WGS84 Bounding Box :\n");
            info.append(String.format(
                Locale.US, "%.2f, %.2f, %.2f, %.2f",
                fea.WGS84BBox.XMin, fea.WGS84BBox.YMin, fea.WGS84BBox.XMax, fea.WGS84BBox.YMax
            ));

            cmbCoordSys.addItem(fea.DefaultSRS);
            for (int i = 0; i < fea.OtherSRS.getCount(); i++)
                cmbCoordSys.addItem(fea.OtherSRS.getStrings(i));
        }
        else if (evt.getNewLeadSelectionPath() != null) {
            for (int i = 0; i < wfs.getServiceInfo().getCount(); i++)
                info.append(wfs.getServiceInfo().getStrings(i)).append("\n");
        }

        memInfo.setText(info.toString());
        memInfo.setCaretPosition(0);
        btnAddLayer.setEnabled(fea != null);
        showBoundingBox();
    }//GEN-LAST:event_treLayersValueChanged

    // -------------------------------------------------------------------------
    // bounding box
    // -------------------------------------------------------------------------

    /**
     * Extent of the layer, or the visible extent of the map, in the coordinate
     * system selected for the layer.
     */
    private TGIS_Extent getBoundingBox(TGIS_WFSFeature _fea) {
        TGIS_CSCoordinateSystem lcs;
        TGIS_Extent             result;

        if (_fea == null) return TGIS_Utils.GisNoWorld();

        try {
            lcs = TGIS_CSFactory.ByWKT(getText(cmbCoordSys).isEmpty() ? _fea.DefaultSRS : getText(cmbCoordSys));
        }
        catch (Exception ex) {
            return TGIS_Utils.GisNoWorld();
        }
        if (lcs instanceof TGIS_CSUnknownCoordinateSystem) return TGIS_Utils.GisNoWorld();

        if (chkClipByVisible.isSelected() && !viewer.getIsEmpty())
            result = lcs.ExtentFromCS(viewer.getCS(), viewer.UnrotatedExtent(viewer.getVisibleExtent()));
        else
            result = lcs.ExtentFromCS(TGIS_CSFactory.ByEPSG(GIS_EPSG_WGS84), _fea.WGS84BBox);

        return lcs.getError() != 0 ? TGIS_Utils.GisNoWorld() : result;
    }

    private void showBoundingBox() {
        TGIS_Extent ext;
        boolean     known;

        ext = getBoundingBox(getSelectedFeature());
        known = !TGIS_Utils.GisIsNoWorld(ext);

        edtXMin.setText(known ? String.valueOf(ext.XMin) : "");
        edtYMin.setText(known ? String.valueOf(ext.YMin) : "");
        edtXMax.setText(known ? String.valueOf(ext.XMax) : "");
        edtYMax.setText(known ? String.valueOf(ext.YMax) : "");
    }

    private void cmbCoordSysActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbCoordSysActionPerformed
        showBoundingBox();
    }//GEN-LAST:event_cmbCoordSysActionPerformed

    private void chkStartIndexActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkStartIndexActionPerformed
        edtStartIndex.setEnabled(chkStartIndex.isSelected());
    }//GEN-LAST:event_chkStartIndexActionPerformed

    private void chkMaxFeaturesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkMaxFeaturesActionPerformed
        edtMaxFeatures.setEnabled(chkMaxFeatures.isSelected());
    }//GEN-LAST:event_chkMaxFeaturesActionPerformed

    private void chkBoundingBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkBoundingBoxActionPerformed
        edtXMin.setEnabled(chkBoundingBox.isSelected());
        edtYMin.setEnabled(chkBoundingBox.isSelected());
        edtXMax.setEnabled(chkBoundingBox.isSelected());
        edtYMax.setEnabled(chkBoundingBox.isSelected());
        chkClipByVisible.setEnabled(chkBoundingBox.isSelected());
        showBoundingBox();
    }//GEN-LAST:event_chkBoundingBoxActionPerformed

    private void chkClipByVisibleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkClipByVisibleActionPerformed
        showBoundingBox();
    }//GEN-LAST:event_chkClipByVisibleActionPerformed

    // -------------------------------------------------------------------------
    // layer
    // -------------------------------------------------------------------------

    /**
     * Builds the address of the selected layer and adds the layer to the viewer.
     */
    private void btnAddLayerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddLayerActionPerformed
        TGIS_WFSFeature fea;
        StringBuilder   path;

        fea = getSelectedFeature();
        if (fea == null) return;

        path = new StringBuilder("&SERVICE=WFS");
        if (!edtParameters.getText().isEmpty())
            path.append("&").append(edtParameters.getText());
        addParameter(path, "VERSION", getText(cmbVersion));
        addParameter(path, "TYPENAME", fea.Name);
        addParameter(path, "SRSNAME", getText(cmbCoordSys));
        addParameter(path, "OUTPUTFORMAT", getText(cmbOutputFormat));
        if (chkMaxFeatures.isSelected())
            addParameter(path, "MAXFEATURES", edtMaxFeatures.getText());
        if (chkStartIndex.isSelected())
            addParameter(path, "STARTINDEX", edtStartIndex.getText());
        if (chkBoundingBox.isSelected()) {
            if (chkReverse.isSelected())
                addParameter(path, "BBOX",
                    edtYMin.getText() + "," + edtXMin.getText() + "," +
                    edtYMax.getText() + "," + edtXMax.getText()
                );
            else
                addParameter(path, "BBOX",
                    edtXMin.getText() + "," + edtYMin.getText() + "," +
                    edtXMax.getText() + "," + edtYMax.getText()
                );
        }
        if (chkReverse.isSelected())
            addParameter(path, "AxisOrder", "NE");

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            mainForm.addCoverage(wfs.MakeUrl(path.toString(), getUrl()));
        }
        finally {
            setCursor(null);
        }
    }//GEN-LAST:event_btnAddLayerActionPerformed

    private static void addParameter(StringBuilder _path, String _name, String _value) {
        if (!_value.isEmpty())
            _path.append("&").append(_name).append("=").append(_value);
    }

    private static String getText(JComboBox<String> _combo) {
        Object item;

        item = _combo.getSelectedItem();
        return item == null ? "" : item.toString();
    }

    /**
     * Opens the server with all its layers as one layer.
     */
    private void btnOpenUrlActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOpenUrlActionPerformed
        TGIS_LayerWFS lwfs;

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            lwfs = new TGIS_LayerWFS();
            lwfs.setPath(getUrl());
            viewer.Add(lwfs);
            viewer.FullExtent();
        }
        catch (Exception ex) {
            showError(ex.getMessage());
        }
        finally {
            setCursor(null);
        }
    }//GEN-LAST:event_btnOpenUrlActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void mnuLocateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mnuLocateActionPerformed
        TGIS_WFSFeature fea;

        fea = getSelectedFeature();
        if (fea == null || viewer.getIsEmpty()) return;

        viewer.setVisibleExtent(
            viewer.getCS().ExtentFromCS(TGIS_CSFactory.ByEPSG(GIS_EPSG_WGS84), fea.WGS84BBox)
        );
    }//GEN-LAST:event_mnuLocateActionPerformed

    private void mnuMetadataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mnuMetadataActionPerformed
        TGIS_WFSFeature fea;

        fea = getSelectedFeature();
        if (fea == null || fea.MetadataUrl == null || fea.MetadataUrl.isEmpty()) return;

        try {
            Desktop.getDesktop().browse(new URI(fea.MetadataUrl));
        }
        catch (Exception ex) {
            showError(ex.getMessage());
        }
    }//GEN-LAST:event_mnuMetadataActionPerformed

    private void showError(String _message) {
        JOptionPane.showMessageDialog(this, _message, getTitle(), JOptionPane.ERROR_MESSAGE);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddLayer;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnGetLayers;
    private javax.swing.JButton btnOpenUrl;
    private javax.swing.JCheckBox chkBoundingBox;
    private javax.swing.JCheckBox chkClipByVisible;
    private javax.swing.JCheckBox chkMaxFeatures;
    private javax.swing.JCheckBox chkReverse;
    private javax.swing.JCheckBox chkStartIndex;
    private javax.swing.JComboBox<String> cmbCoordSys;
    private javax.swing.JComboBox<String> cmbOutputFormat;
    private javax.swing.JComboBox<String> cmbUrl;
    private javax.swing.JComboBox<String> cmbVersion;
    private javax.swing.JTextField edtMaxFeatures;
    private javax.swing.JTextField edtParameters;
    private javax.swing.JTextField edtStartIndex;
    private javax.swing.JTextField edtXMax;
    private javax.swing.JTextField edtXMin;
    private javax.swing.JTextField edtYMax;
    private javax.swing.JTextField edtYMin;
    private javax.swing.JPanel grpFilter;
    private javax.swing.JPanel grpOptions;
    private javax.swing.JLabel lblCoordSys;
    private javax.swing.JLabel lblOutputFormat;
    private javax.swing.JLabel lblParameters;
    private javax.swing.JLabel lblUrl;
    private javax.swing.JLabel lblVersion;
    private javax.swing.JTextArea memInfo;
    private javax.swing.JMenuItem mnuLocate;
    private javax.swing.JMenuItem mnuMetadata;
    private javax.swing.JPanel pnlBottom;
    private javax.swing.JPanel pnlBox;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlCoordSys;
    private javax.swing.JPanel pnlFormat;
    private javax.swing.JPanel pnlLimits;
    private javax.swing.JPanel pnlOutputFormat;
    private javax.swing.JPanel pnlParameters;
    private javax.swing.JPanel pnlRequest;
    private javax.swing.JPanel pnlServer;
    private javax.swing.JPanel pnlVersion;
    private javax.swing.JPopupMenu popLayer;
    private javax.swing.JScrollPane scrInfo;
    private javax.swing.JScrollPane scrLayers;
    private javax.swing.JSplitPane splLayers;
    private javax.swing.JTree treLayers;
    // End of variables declaration//GEN-END:variables
}
