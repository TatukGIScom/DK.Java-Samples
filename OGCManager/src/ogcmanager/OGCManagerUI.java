/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * OGCManager sample - layers of OGC API services (Java Swing).
 *
 * OGC API is the REST and JSON successor of WFS, WMTS, WMS and WCS. Each of its
 * parts is read by its own layer class:
 *   Features  : TGIS_LayerOGCAPIFeatures, vector data, like WFS
 *   Tiles     : TGIS_LayerOGCAPITiles, tiles, like WMTS
 *   Maps      : TGIS_LayerOGCAPIMap, an image of the view, like WMS
 *   Coverages : TGIS_LayerOGCAPICoverage, raster data, like WCS
 *
 * What the sample shows:
 *   - Reading lists of layers of a service, see btnConnectActionPerformed
 *   - Parameters of each layer class, see newFeatures, newTiles, newMap and
 *     newCoverage
 *   - Reading tile matrix sets, formats and styles offered by a service, see
 *     readTilesOptions
 *   - Opening a layer by its URL, see btnOpenUrlActionPerformed
 *
 * Key TatukGIS classes and methods used:
 *   GetAvailableLayers  - lists what a layer class can read from the service
 *   Open                - reads the service; the Path of an open layer is a URL
 *                         which opens it again
 *   GisCreateLayer      - finds the layer class for a URL
 *   PaintExceptionEvent - reports layers which cannot be drawn
 * =============================================================================
 */
package ogcmanager;

import java.awt.Cursor;
import java.awt.Toolkit;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import tatukgis.jdk.TGIS_Layer;
import tatukgis.jdk.TGIS_LayerInfo;
import tatukgis.jdk.TGIS_LayerOGCAPICoverage;
import tatukgis.jdk.TGIS_LayerOGCAPIFeatures;
import tatukgis.jdk.TGIS_LayerOGCAPIMap;
import tatukgis.jdk.TGIS_LayerOGCAPITiles;
import tatukgis.jdk.TGIS_OGCAPIFormat;
import tatukgis.jdk.TGIS_OGCAPIStyle;
import tatukgis.jdk.TGIS_OGCAPITileset;
import tatukgis.jdk.TGIS_PaintExceptionEvent;
import tatukgis.jdk.TGIS_PaintExceptionEventArgs;
import tatukgis.jdk.TGIS_Shape;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerMode;
import tatukgis.rtl.TPoint;

/**
 * Main frame of the OGCManager sample.
 */
public class OGCManagerUI extends javax.swing.JFrame {

    // kinds of layers, one layer class for each
    private static final int KIND_FEATURES = 0;
    private static final int KIND_TILES    = 1;
    private static final int KIND_MAP      = 2;
    private static final int KIND_COVERAGE = 3;

    private static final String[] KIND_NAMES = {"Features", "Tiles", "Map", "Coverage"};

    // what the services from the list offer
    private static final String[] SERVICE_INFO = {
        "pygeoapi demo: Features, vector Tiles, Map and Coverage (GRIB2, needs GDAL)",
        "PDOK, Dutch addresses and buildings: Features, vector tiles and styles",
        "OS Open Zoomstack: Features, vector tiles and styles",
        "IGN Spain: Features"
    };

    // used when the service does not list its own
    private static final String[] TILE_MATRIX_SETS = {"WebMercatorQuad", "WorldCRS84Quad"};
    private static final String[] TILE_FORMATS = {
        "image/png", "image/jpeg", "application/vnd.mapbox-vector-tile"
    };

    // text of a parameter chosen by the layer, and of a parameter not used
    private static final String PARAM_AUTO = "(auto)";
    private static final String PARAM_NONE = "(none)";

    // groups up to this size are expanded in the tree
    private static final int EXPAND_LIMIT = 50;

    private String  serviceUrl = "";
    private String  paintError = "";
    private boolean updating;

    // collection whose tile matrix sets, formats and styles are in the lists
    private String tilesRead = "";

    /**
     * Item of the tree: a layer offered by the service.
     */
    private static class LayerItem {

        private final int            kind;
        private final TGIS_LayerInfo info;

        LayerItem(int _kind, TGIS_LayerInfo _info) {
            kind = _kind;
            info = _info;
        }

        @Override
        public String toString() {
            return info.Caption == null || info.Caption.isEmpty() ? info.Name : info.Caption;
        }
    }

    public OGCManagerUI() {
        initComponents();
        treLayers.setModel(null);
        treLayers.setRootVisible(false);
        treLayers.setShowsRootHandles(true);

        // a layer which cannot be drawn, e.g. the service returned an error;
        // the map can be drawn in another thread
        GIS.setPaintExceptionEvent(new TGIS_PaintExceptionEvent() {
            @Override
            public void Invoke(Object _sender, TGIS_PaintExceptionEventArgs _e) {
                final String msg;

                msg = "Cannot draw " + _e.getException().Layer + ": " + _e.getException().ExceptionMessage;
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        if (msg.equals(paintError)) return;
                        paintError = msg;
                        log("\n" + msg);
                    }
                });
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tlbMain = new javax.swing.JToolBar();
        btnFullExtent = new javax.swing.JButton();
        btnZoom = new javax.swing.JButton();
        btnDrag = new javax.swing.JButton();
        btnSelect = new javax.swing.JButton();
        sepClear = new javax.swing.JToolBar.Separator();
        btnClear = new javax.swing.JButton();
        pnlLeft = new javax.swing.JPanel();
        grpService = new javax.swing.JPanel();
        lblUrl = new javax.swing.JLabel();
        cmbUrl = new javax.swing.JComboBox<>();
        pnlConnect = new javax.swing.JPanel();
        btnConnect = new javax.swing.JButton();
        btnOpenUrl = new javax.swing.JButton();
        scrLayers = new javax.swing.JScrollPane();
        treLayers = new javax.swing.JTree();
        grpParams = new javax.swing.JPanel();
        pnlKinds = new javax.swing.JPanel();
        pnlFeatures = new javax.swing.JPanel();
        lblFeaEpsg = new javax.swing.JLabel();
        cmbFeaEpsg = new javax.swing.JComboBox<>();
        lblFeaFilter = new javax.swing.JLabel();
        edtFeaFilter = new javax.swing.JTextField();
        lblFeaPageSize = new javax.swing.JLabel();
        cmbFeaPageSize = new javax.swing.JComboBox<>();
        lblFeaMax = new javax.swing.JLabel();
        cmbFeaMax = new javax.swing.JComboBox<>();
        pnlTiles = new javax.swing.JPanel();
        lblTilTms = new javax.swing.JLabel();
        cmbTilTms = new javax.swing.JComboBox<>();
        lblTilFormat = new javax.swing.JLabel();
        cmbTilFormat = new javax.swing.JComboBox<>();
        lblTilStyle = new javax.swing.JLabel();
        cmbTilStyle = new javax.swing.JComboBox<>();
        pnlMap = new javax.swing.JPanel();
        lblMapEpsg = new javax.swing.JLabel();
        cmbMapEpsg = new javax.swing.JComboBox<>();
        lblMapFormat = new javax.swing.JLabel();
        cmbMapFormat = new javax.swing.JComboBox<>();
        lblMapStyle = new javax.swing.JLabel();
        edtMapStyle = new javax.swing.JTextField();
        pnlCoverage = new javax.swing.JPanel();
        lblCovEpsg = new javax.swing.JLabel();
        cmbCovEpsg = new javax.swing.JComboBox<>();
        lblCovFormat = new javax.swing.JLabel();
        cmbCovFormat = new javax.swing.JComboBox<>();
        lblCovProperties = new javax.swing.JLabel();
        edtCovProperties = new javax.swing.JTextField();
        lblCovSubset = new javax.swing.JLabel();
        edtCovSubset = new javax.swing.JTextField();
        lblNoLayer = new javax.swing.JLabel();
        btnAdd = new javax.swing.JButton();
        splMap = new javax.swing.JSplitPane();
        splLegend = new javax.swing.JSplitPane();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();
        GIS_Legend = new tatukgis.jdk.TGIS_ControlLegend();
        scrInfo = new javax.swing.JScrollPane();
        memInfo = new javax.swing.JTextArea();
        lblStatus = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("OGCManager - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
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

        btnSelect.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/SelectLocate.png"))); // NOI18N
        btnSelect.setToolTipText("Select mode: click a shape to see its attributes");
        btnSelect.setFocusable(false);
        btnSelect.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnSelect.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnSelect.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSelectActionPerformed(evt);
            }
        });
        tlbMain.add(btnSelect);
        tlbMain.add(sepClear);

        btnClear.setText("Clear");
        btnClear.setToolTipText("Remove all layers");
        btnClear.setFocusable(false);
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });
        tlbMain.add(btnClear);

        getContentPane().add(tlbMain, java.awt.BorderLayout.NORTH);

        pnlLeft.setPreferredSize(new java.awt.Dimension(330, 660));
        pnlLeft.setLayout(new java.awt.BorderLayout(0, 4));

        grpService.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Service"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpService.setLayout(new java.awt.GridLayout(0, 1, 0, 4));

        lblUrl.setText("URL of a service, or of a layer for Open URL:");
        grpService.add(lblUrl);

        cmbUrl.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "https://demo.pygeoapi.io/master", "https://api.pdok.nl/kadaster/bag/ogc/v2", "https://demo.ldproxy.net/zoomstack", "https://api-features.ign.es" }));
        cmbUrl.setEditable(true);
        grpService.add(cmbUrl);

        pnlConnect.setLayout(new java.awt.GridLayout(1, 2, 6, 0));

        btnConnect.setText("Connect");
        btnConnect.setToolTipText("Read lists of layers of the service");
        btnConnect.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConnectActionPerformed(evt);
            }
        });
        pnlConnect.add(btnConnect);

        btnOpenUrl.setText("Open URL");
        btnOpenUrl.setToolTipText("Add a layer by its URL");
        btnOpenUrl.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOpenUrlActionPerformed(evt);
            }
        });
        pnlConnect.add(btnOpenUrl);

        grpService.add(pnlConnect);

        pnlLeft.add(grpService, java.awt.BorderLayout.NORTH);

        treLayers.addTreeSelectionListener(new javax.swing.event.TreeSelectionListener() {
            public void valueChanged(javax.swing.event.TreeSelectionEvent evt) {
                treLayersValueChanged(evt);
            }
        });
        treLayers.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                treLayersMouseClicked(evt);
            }
        });
        scrLayers.setViewportView(treLayers);

        pnlLeft.add(scrLayers, java.awt.BorderLayout.CENTER);

        grpParams.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Parameters"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpParams.setPreferredSize(new java.awt.Dimension(300, 180));
        grpParams.setLayout(new java.awt.BorderLayout(0, 6));

        pnlKinds.setLayout(new javax.swing.BoxLayout(pnlKinds, javax.swing.BoxLayout.Y_AXIS));

        pnlFeatures.setLayout(new java.awt.GridLayout(0, 2, 6, 4));

        lblFeaEpsg.setText("EPSG code");
        pnlFeatures.add(lblFeaEpsg);

        cmbFeaEpsg.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "(auto)", "4326", "3857" }));
        cmbFeaEpsg.setEditable(true);
        pnlFeatures.add(cmbFeaEpsg);

        lblFeaFilter.setText("CQL2 filter");
        pnlFeatures.add(lblFeaFilter);

        edtFeaFilter.setToolTipText("e.g. name = 'Utrecht'");
        pnlFeatures.add(edtFeaFilter);

        lblFeaPageSize.setText("Page size");
        pnlFeatures.add(lblFeaPageSize);

        cmbFeaPageSize.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "100", "500", "1000" }));
        cmbFeaPageSize.setEditable(true);
        cmbFeaPageSize.setSelectedIndex(1);
        pnlFeatures.add(cmbFeaPageSize);

        lblFeaMax.setText("Max features");
        pnlFeatures.add(lblFeaMax);

        cmbFeaMax.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "(no limit)", "1000", "5000", "20000" }));
        cmbFeaMax.setEditable(true);
        cmbFeaMax.setSelectedIndex(1);
        pnlFeatures.add(cmbFeaMax);

        pnlKinds.add(pnlFeatures);

        pnlTiles.setLayout(new java.awt.GridLayout(0, 2, 6, 4));

        lblTilTms.setText("Tile matrix set");
        pnlTiles.add(lblTilTms);

        cmbTilTms.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTilTmsActionPerformed(evt);
            }
        });
        pnlTiles.add(cmbTilTms);

        lblTilFormat.setText("Format");
        pnlTiles.add(lblTilFormat);
        pnlTiles.add(cmbTilFormat);

        lblTilStyle.setText("Style");
        pnlTiles.add(lblTilStyle);
        pnlTiles.add(cmbTilStyle);

        pnlKinds.add(pnlTiles);

        pnlMap.setLayout(new java.awt.GridLayout(0, 2, 6, 4));

        lblMapEpsg.setText("EPSG code");
        pnlMap.add(lblMapEpsg);

        cmbMapEpsg.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "3857", "4326" }));
        cmbMapEpsg.setEditable(true);
        pnlMap.add(cmbMapEpsg);

        lblMapFormat.setText("Format");
        pnlMap.add(lblMapFormat);

        cmbMapFormat.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "image/png", "image/jpeg" }));
        cmbMapFormat.setEditable(true);
        pnlMap.add(cmbMapFormat);

        lblMapStyle.setText("Style");
        pnlMap.add(lblMapStyle);

        edtMapStyle.setToolTipText("Empty: default style of the server");
        pnlMap.add(edtMapStyle);

        pnlKinds.add(pnlMap);

        pnlCoverage.setLayout(new java.awt.GridLayout(0, 2, 6, 4));

        lblCovEpsg.setText("EPSG code");
        pnlCoverage.add(lblCovEpsg);

        cmbCovEpsg.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "(auto)", "4326", "3857" }));
        cmbCovEpsg.setEditable(true);
        pnlCoverage.add(cmbCovEpsg);

        lblCovFormat.setText("Format");
        pnlCoverage.add(lblCovFormat);

        cmbCovFormat.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "(auto)", "image/tiff", "image/png" }));
        cmbCovFormat.setEditable(true);
        pnlCoverage.add(cmbCovFormat);

        lblCovProperties.setText("Bands");
        pnlCoverage.add(lblCovProperties);

        edtCovProperties.setToolTipText("e.g. B04,B03,B02");
        pnlCoverage.add(edtCovProperties);

        lblCovSubset.setText("Subset");
        pnlCoverage.add(lblCovSubset);

        edtCovSubset.setToolTipText("e.g. Lat(50:55),Lon(10:15)");
        pnlCoverage.add(edtCovSubset);

        pnlKinds.add(pnlCoverage);

        lblNoLayer.setText("Select a layer in the list above.");
        pnlKinds.add(lblNoLayer);

        grpParams.add(pnlKinds, java.awt.BorderLayout.NORTH);

        btnAdd.setText("Add layer");
        btnAdd.setEnabled(false);
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        grpParams.add(btnAdd, java.awt.BorderLayout.SOUTH);

        pnlLeft.add(grpParams, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlLeft, java.awt.BorderLayout.WEST);

        splMap.setOrientation(javax.swing.JSplitPane.VERTICAL_SPLIT);
        splMap.setResizeWeight(1.0);

        splLegend.setResizeWeight(1.0);

        GIS.setPreferredSize(new java.awt.Dimension(560, 480));
        GIS.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                GISMousePressed(evt);
            }
        });
        splLegend.setLeftComponent(GIS);

        GIS_Legend.setPreferredSize(new java.awt.Dimension(180, 480));
        GIS_Legend.setGIS_Viewer(GIS);
        splLegend.setRightComponent(GIS_Legend);

        splMap.setTopComponent(splLegend);

        scrInfo.setPreferredSize(new java.awt.Dimension(740, 170));

        memInfo.setEditable(false);
        memInfo.setLineWrap(true);
        memInfo.setWrapStyleWord(true);
        scrInfo.setViewportView(memInfo);

        splMap.setBottomComponent(scrInfo);

        getContentPane().add(splMap, java.awt.BorderLayout.CENTER);

        lblStatus.setText(" ");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        getContentPane().add(lblStatus, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        showParams();

        log("Choose or type the URL of an OGC API service, then click Connect.");
        log("Select a layer, set its parameters and click Add layer.\n");
        for (int i = 0; i < SERVICE_INFO.length; i++)
            log(cmbUrl.getItemAt(i) + " - " + SERVICE_INFO[i]);
        log("\nOpen URL opens the URL of a single layer, like the Path shown for an added layer, e.g. "
            + cmbUrl.getItemAt(0) + "/collections/lakes/items");
    }//GEN-LAST:event_formWindowOpened

    private void log(String _text) {
        memInfo.append(_text + "\n");
        memInfo.setCaretPosition(memInfo.getDocument().getLength());
    }

    private void showBusy(boolean _busy) {
        setCursor(_busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : null);
    }

    // -------------------------------------------------------------------------
    // tool bar and map
    // -------------------------------------------------------------------------

    private void btnFullExtentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFullExtentActionPerformed
        GIS.FullExtent();
    }//GEN-LAST:event_btnFullExtentActionPerformed

    private void btnZoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnZoomActionPerformed
        GIS.setMode(TGIS_ViewerMode.Zoom);
    }//GEN-LAST:event_btnZoomActionPerformed

    private void btnDragActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDragActionPerformed
        GIS.setMode(TGIS_ViewerMode.Drag);
    }//GEN-LAST:event_btnDragActionPerformed

    private void btnSelectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSelectActionPerformed
        GIS.setMode(TGIS_ViewerMode.Select);
    }//GEN-LAST:event_btnSelectActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        GIS.Close();
        paintError = "";
    }//GEN-LAST:event_btnClearActionPerformed

    /**
     * Selects the shape under the mouse and shows its attributes.
     */
    private void GISMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_GISMousePressed
        TGIS_Shape shp;
        String     name;

        if (GIS.getIsEmpty() || GIS.getMode() != TGIS_ViewerMode.Select) return;

        shp = (TGIS_Shape) GIS.Locate(GIS.ScreenToMap(new TPoint(evt.getX(), evt.getY())), 5 / GIS.getZoom());
        if (shp == null) return;

        shp.getLayer().DeselectAll();
        shp.setIsSelected(true);
        GIS.InvalidateWholeMap();

        log("\nShape " + shp.getUid() + " of " + shp.getLayer().getCaption());
        for (int i = 0; i < shp.getLayer().getFields().getCount(); i++) {
            name = shp.getLayer().FieldInfo(i).getName();
            log("  " + name + " = " + shp.GetFieldEx(name));
        }
    }//GEN-LAST:event_GISMousePressed

    // -------------------------------------------------------------------------
    // lists of layers
    // -------------------------------------------------------------------------

    /**
     * Reads lists of layers of the service, one list for each layer class.
     */
    private void btnConnectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConnectActionPerformed
        DefaultMutableTreeNode root;
        DefaultMutableTreeNode group;
        List<TGIS_LayerInfo>   infos;
        TGIS_Layer             layer;
        int                    total;

        treLayers.setModel(null);
        tilesRead = "";
        showParams();

        serviceUrl = textOf(cmbUrl);
        if (serviceUrl.isEmpty()) return;

        memInfo.setText("");
        log("Service: " + serviceUrl);

        total = 0;
        root = new DefaultMutableTreeNode();
        showBusy(true);
        try {
            for (int kind = 0; kind < KIND_NAMES.length; kind++) {
                infos = null;
                layer = serviceLayer(kind);
                try {
                    // a layer which is not open lists what its class can read
                    infos = layer.GetAvailableLayers();
                }
                catch (Exception ex) {
                    log(KIND_NAMES[kind] + ": " + ex.getMessage());
                }
                finally {
                    layer.Dispose();
                }

                group = new DefaultMutableTreeNode();
                if (infos != null) {
                    for (TGIS_LayerInfo info : infos)
                        group.add(new DefaultMutableTreeNode(new LayerItem(kind, info)));
                }
                group.setUserObject(KIND_NAMES[kind] + " (" + group.getChildCount() + ")");
                root.add(group);
                log("  " + KIND_NAMES[kind] + ": " + group.getChildCount() + " layers");
                total += group.getChildCount();
            }
        }
        finally {
            showBusy(false);
        }

        treLayers.setModel(new DefaultTreeModel(root));
        for (int i = 0; i < root.getChildCount(); i++) {
            group = (DefaultMutableTreeNode) root.getChildAt(i);
            if (group.getChildCount() <= EXPAND_LIMIT)
                treLayers.expandPath(new TreePath(group.getPath()));
        }

        if (total == 0)
            log("No layers found. The URL must be the address of an OGC API service.");
    }//GEN-LAST:event_btnConnectActionPerformed

    /**
     * Makes a layer which knows only the service.
     */
    private TGIS_Layer serviceLayer(int _kind) {
        TGIS_LayerOGCAPIFeatures fea;
        TGIS_LayerOGCAPITiles    til;
        TGIS_LayerOGCAPIMap      map;
        TGIS_LayerOGCAPICoverage cov;

        switch (_kind) {
            case KIND_FEATURES:
                fea = new TGIS_LayerOGCAPIFeatures();
                fea.setServiceURL(serviceUrl);
                return fea;
            case KIND_TILES:
                til = new TGIS_LayerOGCAPITiles();
                til.setServiceURL(serviceUrl);
                return til;
            case KIND_MAP:
                map = new TGIS_LayerOGCAPIMap();
                map.setServiceURL(serviceUrl);
                return map;
            default:
                cov = new TGIS_LayerOGCAPICoverage();
                cov.setServiceURL(serviceUrl);
                return cov;
        }
    }

    /**
     * Layer selected in the tree or null.
     */
    private LayerItem getSelectedLayer() {
        DefaultMutableTreeNode node;

        node = (DefaultMutableTreeNode) treLayers.getLastSelectedPathComponent();
        return node != null && node.getUserObject() instanceof LayerItem ? (LayerItem) node.getUserObject() : null;
    }

    private void treLayersValueChanged(javax.swing.event.TreeSelectionEvent evt) {//GEN-FIRST:event_treLayersValueChanged
        showParams();
    }//GEN-LAST:event_treLayersValueChanged

    private void treLayersMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_treLayersMouseClicked
        if (evt.getClickCount() == 2 && getSelectedLayer() != null)
            btnAddActionPerformed(null);
    }//GEN-LAST:event_treLayersMouseClicked

    // -------------------------------------------------------------------------
    // parameters
    // -------------------------------------------------------------------------

    /**
     * Shows parameters of the selected layer; each layer class has its own.
     */
    private void showParams() {
        LayerItem item;
        int       kind;

        item = getSelectedLayer();
        kind = item == null ? -1 : item.kind;

        pnlFeatures.setVisible(kind == KIND_FEATURES);
        pnlTiles.setVisible(kind == KIND_TILES);
        pnlMap.setVisible(kind == KIND_MAP);
        pnlCoverage.setVisible(kind == KIND_COVERAGE);
        lblNoLayer.setVisible(item == null);
        btnAdd.setEnabled(item != null);

        if (item == null) {
            lblStatus.setText(" ");
            return;
        }

        // the empty name: the layer chooses the tile matrix set
        if (kind == KIND_TILES && !item.info.Name.equals(tilesRead))
            readTilesOptions(item.info.Name, "");

        lblStatus.setText(KIND_NAMES[kind] + " layer: " + item.info.Name);
    }

    /**
     * Text of a parameter, or empty for (auto) and (none).
     */
    private static String textOf(JComboBox<String> _combo) {
        String res;

        if (_combo.getSelectedItem() == null) return "";

        res = _combo.getSelectedItem().toString().trim();
        return res.equals(PARAM_AUTO) || res.equals(PARAM_NONE) ? "" : res;
    }

    /**
     * Number of a parameter, or 0 for a text like (auto).
     */
    private static int numberOf(JComboBox<String> _combo) {
        try {
            return Integer.parseInt(textOf(_combo));
        }
        catch (NumberFormatException ex) {
            return 0;
        }
    }

    /**
     * Each tile matrix set has its own tileset, with its own formats.
     */
    private void cmbTilTmsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTilTmsActionPerformed
        LayerItem item;

        if (updating) return;

        item = getSelectedLayer();
        if (item != null && item.kind == KIND_TILES)
            readTilesOptions(item.info.Name, textOf(cmbTilTms));
    }//GEN-LAST:event_cmbTilTmsActionPerformed

    /**
     * Fills the lists with tile matrix sets, formats and styles offered for
     * the collection. They are known after the layer is open.
     *
     * @param _collection id of the collection
     * @param _tms        tile matrix set, or empty to let the layer choose
     */
    private void readTilesOptions(String _collection, String _tms) {
        TGIS_LayerOGCAPITiles layer;
        String                used;
        String                style;

        tilesRead = _collection;
        used = _tms;

        // styles do not depend on the tile matrix set, so keep the selected one
        style = _tms.isEmpty() ? PARAM_NONE : (String) cmbTilStyle.getSelectedItem();

        // prevent reading again when the lists are filled
        updating = true;
        showBusy(true);
        layer = new TGIS_LayerOGCAPITiles();
        try {
            cmbTilTms.removeAllItems();
            cmbTilFormat.removeAllItems();
            cmbTilFormat.addItem(PARAM_AUTO);
            cmbTilStyle.removeAllItems();
            cmbTilStyle.addItem(PARAM_NONE);

            layer.setServiceURL(serviceUrl);
            layer.setCollectionId(_collection);
            layer.setTileMatrixSetId(_tms);
            layer.Open();

            // null for a tileset of the service, which has only its own set
            used = layer.getTileMatrixSetId();
            if (layer.getAvailableTilesets() != null) {
                for (TGIS_OGCAPITileset tileset : layer.getAvailableTilesets())
                    cmbTilTms.addItem(tileset.getTileMatrixSetId());
            }
            else
                cmbTilTms.addItem(used);

            if (layer.getAvailableFormats() != null) {
                for (TGIS_OGCAPIFormat format : layer.getAvailableFormats())
                    cmbTilFormat.addItem(format.getMimeType());
            }
            if (layer.getStyles() != null) {
                for (TGIS_OGCAPIStyle item : layer.getStyles())
                    cmbTilStyle.addItem(item.getId());
            }
        }
        catch (Exception ex) {
            // read again when the layer is selected again
            tilesRead = "";
            log("\nCannot read the tileset " + _collection + ": " + ex.getMessage());
        }
        finally {
            layer.Dispose();
            showBusy(false);
        }

        if (cmbTilTms.getItemCount() == 0) {
            for (String item : TILE_MATRIX_SETS)
                cmbTilTms.addItem(item);
        }
        if (cmbTilFormat.getItemCount() == 1) {
            for (String item : TILE_FORMATS)
                cmbTilFormat.addItem(item);
        }
        cmbTilTms.setSelectedItem(used);
        cmbTilStyle.setSelectedItem(style);
        updating = false;
    }

    // -------------------------------------------------------------------------
    // adding a layer
    // -------------------------------------------------------------------------

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        LayerItem  item;
        TGIS_Layer layer;

        item = getSelectedLayer();
        if (item == null) return;

        try {
            switch (item.kind) {
                case KIND_FEATURES:
                    layer = newFeatures(item.info.Name);
                    break;
                case KIND_TILES:
                    layer = newTiles(item.info.Name);
                    break;
                case KIND_MAP:
                    layer = newMap(item.info.Name);
                    break;
                default:
                    layer = newCoverage(item.info.Name);
                    break;
            }
        }
        catch (Exception ex) {
            log("\nCannot set up the layer: " + ex.getMessage());
            return;
        }

        // the same collection can be read by many classes
        layer.setCaption(item + " - " + KIND_NAMES[item.kind]);
        addLayer(layer);
    }//GEN-LAST:event_btnAddActionPerformed

    /**
     * Opens a URL of one layer: registered layer classes recognize the URL of
     * their resources.
     */
    private void btnOpenUrlActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOpenUrlActionPerformed
        TGIS_Layer layer;

        layer = TGIS_Utils.GisCreateLayer("", textOf(cmbUrl));
        if (layer == null) {
            log("\nNo layer class reads this URL: " + textOf(cmbUrl));
            return;
        }
        addLayer(layer);
    }//GEN-LAST:event_btnOpenUrlActionPerformed

    private TGIS_LayerOGCAPIFeatures newFeatures(String _collection) {
        TGIS_LayerOGCAPIFeatures layer;

        layer = new TGIS_LayerOGCAPIFeatures();
        layer.setServiceURL(serviceUrl);
        layer.setCollectionId(_collection);
        // 0: coordinate system in which the collection is stored
        layer.setPreferredEpsg(numberOf(cmbFeaEpsg));
        // CQL2 text, e.g. name = 'Amsterdam'
        layer.setCqlFilter(edtFeaFilter.getText().trim());
        if (numberOf(cmbFeaPageSize) > 0)
            layer.setPageSize(numberOf(cmbFeaPageSize));
        // 0: all features
        layer.setMaxFeatures(numberOf(cmbFeaMax));
        return layer;
    }

    private TGIS_LayerOGCAPITiles newTiles(String _collection) {
        TGIS_LayerOGCAPITiles layer;

        layer = new TGIS_LayerOGCAPITiles();
        layer.setServiceURL(serviceUrl);
        layer.setCollectionId(_collection);
        layer.setTileMatrixSetId(textOf(cmbTilTms));
        // empty: the best format of the tileset
        layer.setImageFormat(textOf(cmbTilFormat));
        // a style of vector tiles
        layer.setPreferredStyleId(textOf(cmbTilStyle));
        return layer;
    }

    private TGIS_LayerOGCAPIMap newMap(String _collection) {
        TGIS_LayerOGCAPIMap layer;

        layer = new TGIS_LayerOGCAPIMap();
        layer.setServiceURL(serviceUrl);
        layer.setCollectionId(_collection);
        layer.setPreferredEpsg(numberOf(cmbMapEpsg));
        layer.setImageFormat(textOf(cmbMapFormat));
        // empty: default style of the server
        layer.setStyleId(edtMapStyle.getText().trim());
        return layer;
    }

    private TGIS_LayerOGCAPICoverage newCoverage(String _collection) {
        TGIS_LayerOGCAPICoverage layer;

        layer = new TGIS_LayerOGCAPICoverage();
        layer.setServiceURL(serviceUrl);
        layer.setCollectionId(_collection);
        // 0: coordinate system of the coverage
        layer.setPreferredEpsg(numberOf(cmbCovEpsg));
        // empty: the best format of the coverage
        layer.setImageFormat(textOf(cmbCovFormat));
        // bands, e.g. B04,B03,B02
        layer.setProperties(edtCovProperties.getText().trim());
        // e.g. Lat(50:55),Lon(10:15)
        layer.setSubset(edtCovSubset.getText().trim());
        // show values of a grid, like a temperature, without a shaded relief
        layer.getParams().getPixel().setGridShadow(false);
        return layer;
    }

    /**
     * Opens the layer and adds it to the map.
     */
    private void addLayer(TGIS_Layer _layer) {
        showBusy(true);
        try {
            _layer.Open();
        }
        catch (Exception ex) {
            log("\nCannot open the layer: " + ex.getMessage());
            _layer.Dispose();
            return;
        }
        finally {
            showBusy(false);
        }

        // the same collection can be added many times
        _layer.setName(uniqueName(_layer.getName()));
        GIS.Add(_layer);
        if (GIS.getItems().getCount() == 1)
            GIS.FullExtent();
        else
            GIS.setVisibleExtent(_layer.getProjectedExtent());

        showLayerInfo(_layer);
    }

    private String uniqueName(String _name) {
        String res;
        int    i;

        res = _name;
        i = 1;
        while (GIS.Get(res) != null) {
            i++;
            res = _name + " (" + i + ")";
        }
        return res;
    }

    /**
     * Shows what the layer has chosen from the offer of the service.
     */
    private void showLayerInfo(TGIS_Layer _layer) {
        TGIS_LayerOGCAPITiles til;

        log("\n" + _layer.getCaption());
        // this URL opens the layer again, see Open URL
        log("  Path: " + _layer.getPath());
        log("  Coordinate system: " + _layer.getCS().getFriendlyName());

        if (_layer instanceof TGIS_LayerOGCAPITiles) {
            til = (TGIS_LayerOGCAPITiles) _layer;
            log("  Tile matrix set: " + til.getTileMatrixSetId());
            log("  Format: " + til.getImageFormat());
            if (til.getStylesheetUrl() != null && !til.getStylesheetUrl().isEmpty())
                log("  Stylesheet: " + til.getStylesheetUrl());
        }
        else if (_layer instanceof TGIS_LayerOGCAPIMap)
            log("  Format: " + ((TGIS_LayerOGCAPIMap) _layer).getImageFormat());
        else if (_layer instanceof TGIS_LayerOGCAPICoverage)
            log("  Format: " + ((TGIS_LayerOGCAPICoverage) _layer).getImageFormat());

        log(_layer.getFileInfo());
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
            java.util.logging.Logger.getLogger(OGCManagerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(OGCManagerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(OGCManagerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(OGCManagerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new OGCManagerUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private tatukgis.jdk.TGIS_ControlLegend GIS_Legend;
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnConnect;
    private javax.swing.JButton btnDrag;
    private javax.swing.JButton btnFullExtent;
    private javax.swing.JButton btnOpenUrl;
    private javax.swing.JButton btnSelect;
    private javax.swing.JButton btnZoom;
    private javax.swing.JComboBox<String> cmbCovEpsg;
    private javax.swing.JComboBox<String> cmbCovFormat;
    private javax.swing.JComboBox<String> cmbFeaEpsg;
    private javax.swing.JComboBox<String> cmbFeaMax;
    private javax.swing.JComboBox<String> cmbFeaPageSize;
    private javax.swing.JComboBox<String> cmbMapEpsg;
    private javax.swing.JComboBox<String> cmbMapFormat;
    private javax.swing.JComboBox<String> cmbTilFormat;
    private javax.swing.JComboBox<String> cmbTilStyle;
    private javax.swing.JComboBox<String> cmbTilTms;
    private javax.swing.JComboBox<String> cmbUrl;
    private javax.swing.JTextField edtCovProperties;
    private javax.swing.JTextField edtCovSubset;
    private javax.swing.JTextField edtFeaFilter;
    private javax.swing.JTextField edtMapStyle;
    private javax.swing.JPanel grpParams;
    private javax.swing.JPanel grpService;
    private javax.swing.JLabel lblCovEpsg;
    private javax.swing.JLabel lblCovFormat;
    private javax.swing.JLabel lblCovProperties;
    private javax.swing.JLabel lblCovSubset;
    private javax.swing.JLabel lblFeaEpsg;
    private javax.swing.JLabel lblFeaFilter;
    private javax.swing.JLabel lblFeaMax;
    private javax.swing.JLabel lblFeaPageSize;
    private javax.swing.JLabel lblMapEpsg;
    private javax.swing.JLabel lblMapFormat;
    private javax.swing.JLabel lblMapStyle;
    private javax.swing.JLabel lblNoLayer;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTilFormat;
    private javax.swing.JLabel lblTilStyle;
    private javax.swing.JLabel lblTilTms;
    private javax.swing.JLabel lblUrl;
    private javax.swing.JTextArea memInfo;
    private javax.swing.JPanel pnlConnect;
    private javax.swing.JPanel pnlCoverage;
    private javax.swing.JPanel pnlFeatures;
    private javax.swing.JPanel pnlKinds;
    private javax.swing.JPanel pnlLeft;
    private javax.swing.JPanel pnlMap;
    private javax.swing.JPanel pnlTiles;
    private javax.swing.JScrollPane scrInfo;
    private javax.swing.JScrollPane scrLayers;
    private javax.swing.JToolBar.Separator sepClear;
    private javax.swing.JSplitPane splLegend;
    private javax.swing.JSplitPane splMap;
    private javax.swing.JToolBar tlbMain;
    private javax.swing.JTree treLayers;
    // End of variables declaration//GEN-END:variables
}
