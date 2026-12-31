/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * BIMViewer sample - plan of a building with its spatial structure (Java Swing).
 *
 * WexBIM is a light format of Building Information Models. The Java edition of
 * DK has no 3D view and no layer for IFC files, so the sample shows WexBIM files
 * and exported layers from above. TGIS_LayerWexBIM needs the Enterprise license.
 *
 * What the sample shows:
 *   - Opening a WexBIM file and drawing it as a plan
 *   - Structure of the building: project, site, building, storeys and elements,
 *     optionally grouped by type
 *   - Showing and hiding elements, for example hiding a roof to see rooms
 *   - Properties of an element selected in the tree or on the map
 *   - Zooming to an element by a double click in the tree
 *   - Export of the building to SHP or to a SQLite database
 *   - Colors by type, storey, material or property, see BimTools
 *   - Searching, isolating and fading elements, a quantity report
 *   - Plans of storeys, footprints and the building on a web map
 *
 * Key TatukGIS classes and methods used:
 *   TGIS_LayerWexBIM             - layer with a building; Draw2D draws the plan
 *   TGIS_LayerVector.ImportLayer - export to other formats
 *   TGIS_LayerSqlJdbc            - layer in a database
 *   TGIS_Shape.IsHidden          - visibility of a shape
 *   TGIS_JSONObject              - reading of the structure, see BimElement
 *
 * The structure is not a part of WexBIM files. It is read from a .json file with
 * the same name as the layer, or from the database. Without it, elements are
 * grouped by their types.
 * =============================================================================
 */
package bimviewer;

import java.awt.Toolkit;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import tatukgis.jdk.TGIS_BusyEvent;
import tatukgis.jdk.TGIS_BusyEventArgs;
import tatukgis.jdk.TGIS_ControlLegendOption;
import tatukgis.jdk.TGIS_Extent;
import tatukgis.jdk.TGIS_Layer;
import tatukgis.jdk.TGIS_LayerSHP;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_LayerWexBIM;
import tatukgis.jdk.TGIS_Point;
import tatukgis.jdk.TGIS_Shape;
import tatukgis.jdk.TGIS_ShapeType;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerMode;
import tatukgis.rtl.TPoint;

/**
 * Main frame of the BIMViewer sample.
 */
public class BIMViewerUI extends javax.swing.JFrame {

    private static final String BIM_SUBSET = "BIM.1";
    private static final String DEFAULT_FILE = "/Samples/BIM/SampleHouse4.wexBIM";
    private static final String OFFICE_FILE = "/Samples/BIM/SampleOffice.wexBIM";
    private static final String MAP_FILE = "/Samples/WebServices/TatukGIS OpenStreetMap Tiles.ttkwp";
    private static final String MAP_NAME = "map";
    private static final String WEXBIM_EXT = ".wexbim";

    // fields of the layer
    private static final String FIELD_ID = "ifcProductLabel";
    private static final String FIELD_TYPE = "ifcType";

    // spaces cover other elements, so they are hidden
    private static final String TYPE_SPACE = "IfcSpace";

    // elements below this level (project, site, building) can be grouped
    private static final int GROUP_LEVEL = 2;

    // distance in pixels to select an element
    private static final int SELECT_DISTANCE = 5;

    private final ElementNode.Renderer renderer = new ElementNode.Renderer();

    private final TGIS_BusyEvent busyEvent = new TGIS_BusyEvent() {
        @Override
        public void Invoke(Object _sender, TGIS_BusyEventArgs _e) {
            if (_e.getEndPos() <= 0) return;

            lblStatus.setText(100 * Math.max(0, _e.getPos()) / _e.getEndPos() + "%");
            lblStatus.paintImmediately(lblStatus.getVisibleRect());
        }
    };

    // colors, visibility, searching, report
    private final BimTools tools = new BimTools();

    // true while the lists of the tools are set by the program
    private boolean toolsLocked;

    private TGIS_LayerVector layer;
    private TGIS_LayerVector plan; // plan of a storey or null
    private BimElement       project;

    // shapes of elements; an element can have many shapes
    private final Map<Integer, List<TGIS_Shape>> shapes = new HashMap<>();

    // all shapes, the last one is drawn over others
    private final List<TGIS_Shape> drawn = new ArrayList<>();

    public BIMViewerUI() {
        initComponents();
        treElements.setCellRenderer(renderer);
        treElements.setModel(null);
        // options are numbers of bits
        GIS_Legend.setOptions(1 << TGIS_ControlLegendOption.AllowActive | 1 << TGIS_ControlLegendOption.AllowExpand);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTop = new javax.swing.JPanel();
        tlbMain = new javax.swing.JToolBar();
        btnOpen = new javax.swing.JButton();
        btnSample = new javax.swing.JButton();
        btnOffice = new javax.swing.JButton();
        sepOpen = new javax.swing.JToolBar.Separator();
        btnFullExtent = new javax.swing.JButton();
        btnZoom = new javax.swing.JButton();
        btnDrag = new javax.swing.JButton();
        btnSelect = new javax.swing.JButton();
        sepExport = new javax.swing.JToolBar.Separator();
        btnExportShp = new javax.swing.JButton();
        btnExportSqlite = new javax.swing.JButton();
        sepReport = new javax.swing.JToolBar.Separator();
        btnReport = new javax.swing.JButton();
        btnFootprints = new javax.swing.JButton();
        tlbTools = new javax.swing.JToolBar();
        lblStorey = new javax.swing.JLabel();
        cbStorey = new javax.swing.JComboBox<>();
        sepStorey = new javax.swing.JToolBar.Separator();
        lblColor = new javax.swing.JLabel();
        cbColor = new javax.swing.JComboBox<>();
        sepColor = new javax.swing.JToolBar.Separator();
        edtFind = new javax.swing.JTextField();
        btnFind = new javax.swing.JButton();
        sepFind = new javax.swing.JToolBar.Separator();
        btnIsolate = new javax.swing.JButton();
        btnHide = new javax.swing.JButton();
        btnFade = new javax.swing.JButton();
        btnShowAll = new javax.swing.JButton();
        sepPlan = new javax.swing.JToolBar.Separator();
        btnPlan = new javax.swing.JToggleButton();
        btnMap = new javax.swing.JToggleButton();
        splMain = new javax.swing.JSplitPane();
        splLeft = new javax.swing.JSplitPane();
        pnlTree = new javax.swing.JPanel();
        chkGroup = new javax.swing.JCheckBox();
        scrElements = new javax.swing.JScrollPane();
        treElements = new javax.swing.JTree();
        splInfo = new javax.swing.JSplitPane();
        scrProperties = new javax.swing.JScrollPane();
        tblProperties = new javax.swing.JTable();
        GIS_Legend = new tatukgis.jdk.TGIS_ControlLegend();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();
        lblStatus = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("BIMViewer - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));

        pnlTop.setLayout(new java.awt.BorderLayout());

        tlbMain.setRollover(true);

        btnOpen.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/Open.png"))); // NOI18N
        btnOpen.setToolTipText("Open a WexBIM, SHP or TTKLS file");
        btnOpen.setFocusable(false);
        btnOpen.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnOpen.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnOpen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOpenActionPerformed(evt);
            }
        });
        tlbMain.add(btnOpen);

        btnSample.setText("Open default");
        btnSample.setToolTipText("Open Samples/BIM/SampleHouse4.wexBIM");
        btnSample.setFocusable(false);
        btnSample.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSampleActionPerformed(evt);
            }
        });
        tlbMain.add(btnSample);

        btnOffice.setText("Open sample office");
        btnOffice.setToolTipText("Open Samples/BIM/SampleOffice.wexBIM, a building with a position on a map");
        btnOffice.setFocusable(false);
        btnOffice.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOfficeActionPerformed(evt);
            }
        });
        tlbMain.add(btnOffice);
        tlbMain.add(sepOpen);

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
        btnSelect.setToolTipText("Select mode: click an element to see its properties");
        btnSelect.setFocusable(false);
        btnSelect.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnSelect.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnSelect.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSelectActionPerformed(evt);
            }
        });
        tlbMain.add(btnSelect);
        tlbMain.add(sepExport);

        btnExportShp.setText("Export to SHP...");
        btnExportShp.setToolTipText("Export geometry to SHP and the structure to JSON");
        btnExportShp.setFocusable(false);
        btnExportShp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportShpActionPerformed(evt);
            }
        });
        tlbMain.add(btnExportShp);

        btnExportSqlite.setText("Export to SQLite...");
        btnExportSqlite.setToolTipText("Export geometry and the structure to a database");
        btnExportSqlite.setFocusable(false);
        btnExportSqlite.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportSqliteActionPerformed(evt);
            }
        });
        tlbMain.add(btnExportSqlite);
        tlbMain.add(sepReport);

        btnReport.setText("Quantity report...");
        btnReport.setToolTipText("Save quantities of visible elements to a CSV file");
        btnReport.setFocusable(false);
        btnReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReportActionPerformed(evt);
            }
        });
        tlbMain.add(btnReport);

        btnFootprints.setText("Save footprints...");
        btnFootprints.setToolTipText("Save outlines of elements as polygons");
        btnFootprints.setFocusable(false);
        btnFootprints.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFootprintsActionPerformed(evt);
            }
        });
        tlbMain.add(btnFootprints);

        pnlTop.add(tlbMain, java.awt.BorderLayout.NORTH);

        tlbTools.setRollover(true);

        lblStorey.setText(" Storey ");
        tlbTools.add(lblStorey);

        cbStorey.setToolTipText("Show one storey");
        cbStorey.setMaximumSize(new java.awt.Dimension(140, 22));
        cbStorey.setPreferredSize(new java.awt.Dimension(140, 22));
        cbStorey.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbStoreyActionPerformed(evt);
            }
        });
        tlbTools.add(cbStorey);
        tlbTools.add(sepStorey);

        lblColor.setText(" Color by ");
        tlbTools.add(lblColor);

        cbColor.setToolTipText("Color elements by a type, storey, material or property");
        cbColor.setMaximumSize(new java.awt.Dimension(230, 22));
        cbColor.setPreferredSize(new java.awt.Dimension(230, 22));
        cbColor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbColorActionPerformed(evt);
            }
        });
        tlbTools.add(cbColor);
        tlbTools.add(sepColor);

        edtFind.setToolTipText("Label, name, type, GUID or property=value");
        edtFind.setMaximumSize(new java.awt.Dimension(160, 22));
        edtFind.setPreferredSize(new java.awt.Dimension(160, 22));
        edtFind.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                edtFindActionPerformed(evt);
            }
        });
        tlbTools.add(edtFind);

        btnFind.setText("Find");
        btnFind.setToolTipText("Select elements and zoom to them");
        btnFind.setFocusable(false);
        btnFind.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFindActionPerformed(evt);
            }
        });
        tlbTools.add(btnFind);
        tlbTools.add(sepFind);

        btnIsolate.setText("Isolate");
        btnIsolate.setToolTipText("Show only selected elements");
        btnIsolate.setFocusable(false);
        btnIsolate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIsolateActionPerformed(evt);
            }
        });
        tlbTools.add(btnIsolate);

        btnHide.setText("Hide");
        btnHide.setToolTipText("Hide selected elements");
        btnHide.setFocusable(false);
        btnHide.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHideActionPerformed(evt);
            }
        });
        tlbTools.add(btnHide);

        btnFade.setText("Fade others");
        btnFade.setToolTipText("Make other elements transparent");
        btnFade.setFocusable(false);
        btnFade.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFadeActionPerformed(evt);
            }
        });
        tlbTools.add(btnFade);

        btnShowAll.setText("Show all");
        btnShowAll.setToolTipText("Show all elements");
        btnShowAll.setFocusable(false);
        btnShowAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnShowAllActionPerformed(evt);
            }
        });
        tlbTools.add(btnShowAll);
        tlbTools.add(sepPlan);

        btnPlan.setText("Storey plan");
        btnPlan.setToolTipText("Show the plan of the storey");
        btnPlan.setFocusable(false);
        btnPlan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPlanActionPerformed(evt);
            }
        });
        tlbTools.add(btnPlan);

        btnMap.setText("Show on a map");
        btnMap.setToolTipText("Add web tiles below the building");
        btnMap.setFocusable(false);
        btnMap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMapActionPerformed(evt);
            }
        });
        tlbTools.add(btnMap);

        pnlTop.add(tlbTools, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlTop, java.awt.BorderLayout.NORTH);

        splLeft.setOrientation(javax.swing.JSplitPane.VERTICAL_SPLIT);
        splLeft.setResizeWeight(0.6);

        pnlTree.setPreferredSize(new java.awt.Dimension(340, 300));
        pnlTree.setLayout(new java.awt.BorderLayout(0, 0));

        chkGroup.setText("Group elements by type");
        chkGroup.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkGroupActionPerformed(evt);
            }
        });
        pnlTree.add(chkGroup, java.awt.BorderLayout.NORTH);

        treElements.setToggleClickCount(0);
        treElements.setToolTipText("Click to select, double-click to zoom");
        treElements.addTreeSelectionListener(new javax.swing.event.TreeSelectionListener() {
            public void valueChanged(javax.swing.event.TreeSelectionEvent evt) {
                treElementsValueChanged(evt);
            }
        });
        treElements.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                treElementsMousePressed(evt);
            }
        });
        scrElements.setViewportView(treElements);

        pnlTree.add(scrElements, java.awt.BorderLayout.CENTER);

        splLeft.setLeftComponent(pnlTree);

        splInfo.setOrientation(javax.swing.JSplitPane.VERTICAL_SPLIT);
        splInfo.setResizeWeight(0.5);

        tblProperties.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Property", "Value"
            }
        ) {
            Class[] types = new Class [] {
                String.class, String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrProperties.setPreferredSize(new java.awt.Dimension(340, 160));

        scrProperties.setViewportView(tblProperties);

        splInfo.setLeftComponent(scrProperties);

        GIS_Legend.setGIS_Viewer(GIS);
        GIS_Legend.setPreferredSize(new java.awt.Dimension(340, 150));
        splInfo.setRightComponent(GIS_Legend);

        splLeft.setRightComponent(splInfo);

        splMain.setLeftComponent(splLeft);

        GIS.setPreferredSize(new java.awt.Dimension(700, 640));
        GIS.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                GISMousePressed(evt);
            }
        });
        GIS.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseMoved(java.awt.event.MouseEvent evt) {
                GISMouseMoved(evt);
            }
        });
        GIS.addMouseWheelListener(new java.awt.event.MouseWheelListener() {
            public void mouseWheelMoved(java.awt.event.MouseWheelEvent evt) {
                GISMouseWheelMoved(evt);
            }
        });
        splMain.setRightComponent(GIS);

        getContentPane().add(splMain, java.awt.BorderLayout.CENTER);

        lblStatus.setText(" ");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        getContentPane().add(lblStatus, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void showError(Exception _ex) {
        lblStatus.setText(" ");
        JOptionPane.showMessageDialog(this, _ex.toString(), "BIMViewer", JOptionPane.ERROR_MESSAGE);
    }

    // -------------------------------------------------------------------------
    // opening
    // -------------------------------------------------------------------------

    private void btnOpenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOpenActionPerformed
        JFileChooser dlg;

        dlg = new JFileChooser();
        dlg.setFileFilter(new FileNameExtensionFilter("Buildings (WexBIM, SHP, TTKLS)", "wexbim", "shp", "ttkls"));
        if (dlg.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
            open(dlg.getSelectedFile());
    }//GEN-LAST:event_btnOpenActionPerformed

    private void btnSampleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSampleActionPerformed
        openSample(DEFAULT_FILE);
    }//GEN-LAST:event_btnSampleActionPerformed

    private void btnOfficeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOfficeActionPerformed
        openSample(OFFICE_FILE);
    }//GEN-LAST:event_btnOfficeActionPerformed

    private void openSample(String _path) {
        File file;

        // BIM models come from the "BIM.1" sample data subset (downloaded on demand)
        file = new File(TGIS_Utils.GisSamplesDataDirDownload(BIM_SUBSET) + _path);
        if (file.isFile())
            open(file);
        else
            JOptionPane.showMessageDialog(this, "File not found: " + file);
    }

    private void close() {
        tools.attach(null, null, drawn);
        GIS.Close();
        layer = null;
        plan = null;
        project = null;
        shapes.clear();
        drawn.clear();
        treElements.setModel(null);
        showProperties(null);
    }

    private void open(File _file) {
        TGIS_LayerWexBIM bim;

        close();
        try {
            project = BimStorage.loadStructure(_file);

            if (_file.getName().toLowerCase().endsWith(WEXBIM_EXT)) {
                bim = new TGIS_LayerWexBIM();
                bim.setPath(_file.getPath());
                bim.setDraw2D(true);
                if (project != null && project.extent != null)
                    bim.setOffsetExtent(project.extent);
                layer = bim;
            }
            else
                layer = (TGIS_LayerVector) TGIS_Utils.GisCreateLayer(_file.getName(), _file.getPath());

            layer.setBusyEvent(busyEvent);
            GIS.Add(layer);
            if (layer.FindField(FIELD_ID) < 0)
                throw new Exception("The layer is not a building, there is no field " + FIELD_ID);

            readShapes();
            if (project == null)
                project = structureFromLayer(_file.getName());
            hideSpaces(project);
        }
        catch (Exception ex) {
            close();
            showError(ex);
            return;
        }

        buildTree();
        prepareTools();
        GIS.FullExtent();
        GIS.setMode(TGIS_ViewerMode.Select);
        lblStatus.setText(_file.getPath());
    }

    private static int elementId(TGIS_Shape _shape) {
        Object val;

        val = _shape.GetField(FIELD_ID);
        return val instanceof Number ? ((Number) val).intValue() : 0;
    }

    private void readShapes() {
        TGIS_Shape shp;
        int        id;

        shp = layer.FindFirst();
        while (shp != null) {
            id = elementId(shp);
            if (!shapes.containsKey(id))
                shapes.put(id, new ArrayList<TGIS_Shape>());
            drawn.add(shp.MakeEditable());
            shapes.get(id).add(drawn.get(drawn.size() - 1));
            shp = layer.FindNext();
        }
    }

    private List<TGIS_Shape> shapesOf(BimElement _element) {
        List<TGIS_Shape> res;

        res = _element == null ? null : shapes.get(_element.id);
        return res == null ? Collections.<TGIS_Shape>emptyList() : res;
    }

    /**
     * Makes a structure if a layer has only geometry: types and elements.
     */
    private BimElement structureFromLayer(String _name) {
        Map<String, BimElement> types;
        BimElement              res;
        String                  type;

        // negative numbers are not used by elements
        res = new BimElement(-1, "Layer", _name);
        types = new LinkedHashMap<>();
        for (Map.Entry<Integer, List<TGIS_Shape>> entry : shapes.entrySet()) {
            type = String.valueOf(entry.getValue().get(0).GetField(FIELD_TYPE));
            if (!types.containsKey(type)) {
                types.put(type, new BimElement(-2 - types.size(), "Type", type));
                res.elements.add(types.get(type));
            }
            types.get(type).elements.add(new BimElement(entry.getKey(), type, ""));
        }
        return res;
    }

    private void hideSpaces(BimElement _element) {
        if (TYPE_SPACE.equalsIgnoreCase(_element.type))
            for (TGIS_Shape shp : shapesOf(_element))
                shp.setIsHidden(true);
        for (BimElement child : _element.elements)
            hideSpaces(child);
    }

    // -------------------------------------------------------------------------
    // export
    // -------------------------------------------------------------------------

    /**
     * Asks for the name of a new file.
     *
     * @return null if canceled
     */
    private File askFile(String _description, String _extension) {
        JFileChooser dlg;
        File         file;

        if (project == null) return null;

        dlg = new JFileChooser();
        dlg.setFileFilter(new FileNameExtensionFilter(_description, _extension.substring(1)));
        if (dlg.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return null;

        file = BimStorage.withExtension(dlg.getSelectedFile(), _extension);
        if (file.exists()) {
            JOptionPane.showMessageDialog(this, "File exists, select another name: " + file);
            return null;
        }
        return file;
    }

    private void btnExportShpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportShpActionPerformed
        File file;

        file = askFile("Shapefile", ".shp");
        if (file == null) return;
        try {
            BimStorage.exportToSHP(layer, project, file, busyEvent);
            lblStatus.setText("Exported to " + file);
        }
        catch (Exception ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnExportShpActionPerformed

    private void btnExportSqliteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportSqliteActionPerformed
        File file;

        file = askFile("SQL layer", BimStorage.TTKLS_EXT);
        if (file == null) return;
        try {
            BimStorage.exportToSQLite(layer, project, file, busyEvent);
            lblStatus.setText("Exported to " + file);
        }
        catch (Exception ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnExportSqliteActionPerformed

    // -------------------------------------------------------------------------
    // tools
    // -------------------------------------------------------------------------

    /**
     * Connects the tools with the open layer and fills the lists.
     */
    private void prepareTools() {
        tools.attach(layer, project, drawn);

        // changes made here are not commands of the user
        toolsLocked = true;
        try {
            btnPlan.setSelected(false);
            btnMap.setSelected(false);

            cbStorey.removeAllItems();
            cbStorey.addItem("(all)");
            for (String storey : tools.storeys)
                cbStorey.addItem(storey);

            cbColor.removeAllItems();
            cbColor.addItem("(original colors)");
            cbColor.addItem("Type");
            cbColor.addItem("Storey");
            cbColor.addItem("Material");
            for (String name : tools.getProperties())
                cbColor.addItem(name);
        }
        finally {
            toolsLocked = false;
        }
    }

    /**
     * Sets the check boxes of the tree and redraws the map.
     */
    private void afterVisibilityChange() {
        updateNode((ElementNode) treElements.getModel().getRoot());
        treElements.repaint();
        GIS.InvalidateWholeMap();
    }

    /**
     * Sets the check box of a node and all nodes below.
     *
     * @return 1 if anything below is visible, 0 if hidden, -1 without geometry
     */
    private int updateNode(ElementNode _node) {
        int res;

        res = -1;
        for (TGIS_Shape shp : shapesOf(_node.element))
            res = Math.max(res, shp.getIsHidden() ? 0 : 1);
        for (int i = 0; i < _node.getChildCount(); i++)
            res = Math.max(res, updateNode((ElementNode) _node.getChildAt(i)));
        if (res >= 0)
            _node.checked = res == 1;
        return res;
    }

    private void cbStoreyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbStoreyActionPerformed
        if (toolsLocked || layer == null) return;

        tools.showStorey(cbStorey.getSelectedIndex() > 0 ? (String) cbStorey.getSelectedItem() : "");
        if (btnPlan.isSelected())
            updatePlan();
        afterVisibilityChange();
    }//GEN-LAST:event_cbStoreyActionPerformed

    private void cbColorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbColorActionPerformed
        if (toolsLocked || layer == null) return;

        // the legend shows the new parameter sections
        tools.colorBy(cbColor.getSelectedIndex() > 0 ? (String) cbColor.getSelectedItem() : "");
        GIS_Legend.ControlUpdate();
        GIS.InvalidateWholeMap();
    }//GEN-LAST:event_cbColorActionPerformed

    private void edtFindActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_edtFindActionPerformed
        btnFindActionPerformed(evt);
    }//GEN-LAST:event_edtFindActionPerformed

    private void btnFindActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFindActionPerformed
        int count;

        if (layer == null) return;

        // one redraw instead of one for every shape
        GIS.Lock();
        try {
            count = tools.find(edtFind.getText());
        }
        finally {
            GIS.Unlock();
        }
        if (count > 0)
            GIS.setVisibleExtent(tools.selectedExtent());
        GIS.InvalidateWholeMap();
        lblStatus.setText("Found elements: " + count);
    }//GEN-LAST:event_btnFindActionPerformed

    private void btnIsolateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIsolateActionPerformed
        if (layer == null) return;

        tools.isolateSelected();
        afterVisibilityChange();
    }//GEN-LAST:event_btnIsolateActionPerformed

    private void btnHideActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHideActionPerformed
        if (layer == null) return;

        tools.hideSelected();
        afterVisibilityChange();
    }//GEN-LAST:event_btnHideActionPerformed

    private void btnFadeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFadeActionPerformed
        if (layer == null) return;

        tools.fadeOthers();
        GIS.InvalidateWholeMap();
    }//GEN-LAST:event_btnFadeActionPerformed

    private void btnShowAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowAllActionPerformed
        if (layer == null) return;

        toolsLocked = true;
        cbStorey.setSelectedIndex(0);
        toolsLocked = false;
        tools.showAll();
        if (btnPlan.isSelected())
            updatePlan();
        afterVisibilityChange();
    }//GEN-LAST:event_btnShowAllActionPerformed

    /**
     * Creates or removes the layer with the plan of the chosen storey.
     */
    private void updatePlan() {
        if (plan != null)
            GIS.Delete(plan.getName());
        plan = null;

        if (btnPlan.isSelected()) {
            if (cbStorey.getSelectedIndex() > 0)
                plan = tools.createPlan((String) cbStorey.getSelectedItem());
            else
                // the lowest storey which has a plan
                for (int i = 0; plan == null && i < tools.storeys.size(); i++)
                    plan = tools.createPlan(tools.storeys.get(i));

            if (plan != null)
                GIS.Add(plan);
            else
                lblStatus.setText("There is no plan of this storey");
        }

        // the plan is drawn instead of the model
        layer.setActive(plan == null);
    }

    private void btnPlanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPlanActionPerformed
        if (layer == null) {
            btnPlan.setSelected(false);
            return;
        }

        updatePlan();
        GIS.InvalidateWholeMap();
    }//GEN-LAST:event_btnPlanActionPerformed

    private void btnMapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMapActionPerformed
        TGIS_Layer map;

        if (layer == null || layer.getCS().getEPSG() == 0) {
            btnMap.setSelected(false);
            if (layer != null)
                JOptionPane.showMessageDialog(this, "The position of the model on a map is not known.");
            return;
        }

        if (btnMap.isSelected()) {
            map = TGIS_Utils.GisCreateLayer(MAP_NAME, TGIS_Utils.GisSamplesDataDirDownload() + MAP_FILE);
            if (map == null) {
                btnMap.setSelected(false);
                return;
            }
            GIS.Add(map);
            // the file sets its own name
            map.setName(MAP_NAME);
            // below the model
            map.Move(999);
        }
        else
            GIS.Delete(MAP_NAME);
        GIS.InvalidateWholeMap();
    }//GEN-LAST:event_btnMapActionPerformed

    private void btnReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportActionPerformed
        File file;

        file = askFile("CSV", ".csv");
        if (file == null) return;
        try {
            lblStatus.setText("Saved rows: " + tools.saveReport(file));
        }
        catch (Exception ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnReportActionPerformed

    private void btnFootprintsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFootprintsActionPerformed
        TGIS_LayerVector footprints;
        TGIS_LayerSHP    shp;
        File             file;
        int              count;

        if (!(layer instanceof TGIS_LayerWexBIM)) return;

        file = askFile("Shapefile", ".shp");
        if (file == null) return;

        footprints = new TGIS_LayerVector();
        shp = new TGIS_LayerSHP();
        try {
            count = ((TGIS_LayerWexBIM) layer).CreateFootprints(footprints, "");
            shp.setPath(file.getPath());
            shp.ImportLayer(footprints, footprints.getExtent(), TGIS_ShapeType.Polygon, "", false);
            lblStatus.setText("Saved footprints: " + count);
        }
        catch (Exception ex) {
            showError(ex);
        }
        finally {
            shp.Dispose();
            footprints.Dispose();
        }
    }//GEN-LAST:event_btnFootprintsActionPerformed

    // -------------------------------------------------------------------------
    // tree
    // -------------------------------------------------------------------------

    private void chkGroupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkGroupActionPerformed
        if (project == null) return;

        // the tree is new, keep visibility of elements
        buildTree();
        afterVisibilityChange();
    }//GEN-LAST:event_chkGroupActionPerformed

    private void buildTree() {
        treElements.setModel(new DefaultTreeModel(addElement(null, project)));

        // rows are added while nodes are expanded
        for (int i = 0; i < treElements.getRowCount(); i++)
            if (treElements.getPathForRow(i).getPathCount() <= GROUP_LEVEL + 1)
                treElements.expandRow(i);
    }

    private ElementNode addElement(ElementNode _parent, BimElement _element) {
        Map<String, ElementNode> groups;
        ElementNode              node;
        ElementNode              parent;
        List<TGIS_Shape>         list;
        String                   text;

        text = "[" + _element.type + "]";
        if (!_element.name.isEmpty())
            text += " " + _element.name;
        if (_element.id > 0)
            text += " #" + _element.id;
        node = new ElementNode(_element, text);
        list = shapesOf(_element);
        node.checked = list.isEmpty() || !list.get(0).getIsHidden();
        if (_parent != null)
            _parent.add(node);

        groups = new HashMap<>();
        for (BimElement child : _element.elements) {
            parent = node;
            if (chkGroup.isSelected() && node.getLevel() > GROUP_LEVEL) {
                parent = groups.get(child.type);
                if (parent == null) {
                    parent = new ElementNode(null, "[" + child.type + "]");
                    groups.put(child.type, parent);
                    node.add(parent);
                }
            }
            addElement(parent, child);
        }
        return node;
    }

    private void treElementsMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_treElementsMousePressed
        ElementNode node;
        TreePath    path;

        path = treElements.getPathForLocation(evt.getX(), evt.getY());
        if (path == null) return;

        node = (ElementNode) path.getLastPathComponent();
        if (evt.getX() < treElements.getPathBounds(path).x + renderer.getBoxWidth()) {
            showElement(node, !node.checked);
            treElements.repaint();
            GIS.InvalidateWholeMap();
        }
        else if (evt.getClickCount() == 2)
            zoomTo(node);
    }//GEN-LAST:event_treElementsMousePressed

    /**
     * Shows or hides an element with all its parts.
     */
    private void showElement(ElementNode _node, boolean _visible) {
        _node.checked = _visible;
        for (TGIS_Shape shp : shapesOf(_node.element))
            shp.setIsHidden(!_visible);
        for (int i = 0; i < _node.getChildCount(); i++)
            showElement((ElementNode) _node.getChildAt(i), _visible);
    }

    private void zoomTo(ElementNode _node) {
        TGIS_Extent extent;

        extent = null;
        for (TGIS_Shape shp : shapesOf(_node.element))
            extent = extent == null ? shp.getExtent() : TGIS_Utils.GisMaxExtent(extent, shp.getExtent());
        if (extent != null)
            GIS.setVisibleExtent(extent);
    }

    private void treElementsValueChanged(javax.swing.event.TreeSelectionEvent evt) {//GEN-FIRST:event_treElementsValueChanged
        ElementNode node;

        node = (ElementNode) treElements.getLastSelectedPathComponent();
        if (node == null || layer == null) return;

        showProperties(node.element);
        GIS.Lock();
        try {
            layer.DeselectAll();
            for (TGIS_Shape shp : shapesOf(node.element))
                shp.setIsSelected(true);
        }
        finally {
            GIS.Unlock();
        }
    }//GEN-LAST:event_treElementsValueChanged

    private void showProperties(BimElement _element) {
        DefaultTableModel model;

        model = (DefaultTableModel) tblProperties.getModel();
        model.setRowCount(0);
        if (_element == null) return;

        model.addRow(new Object[]{"<html><b>General", ""});
        model.addRow(new Object[]{"Id", String.valueOf(_element.id)});
        model.addRow(new Object[]{"Name", _element.name});
        model.addRow(new Object[]{"IfcType", _element.type});
        model.addRow(new Object[]{"Guid", _element.guid});
        for (BimElement.PropertySet set : _element.propertySets) {
            model.addRow(new Object[]{"<html><b>" + set.name.replace("&", "&amp;").replace("<", "&lt;"), ""});
            for (String[] property : set.properties)
                model.addRow(property);
        }
    }

    // -------------------------------------------------------------------------
    // map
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

    /**
     * Finds the visible shape at a point. Shapes are closed surfaces, so parts
     * of the top and of the bottom overlap on a plan and each triangle has to be
     * checked. Narrow elements are found by their distance to the point.
     */
    private TGIS_Shape locate(TGIS_Point _ptg) {
        TGIS_Shape shp;

        for (int i = drawn.size() - 1; i >= 0; i--) {
            shp = drawn.get(i);
            if (shp.getIsHidden() || !TGIS_Utils.GisIsPointInsideExtent(_ptg, shp.getExtent())) continue;

            for (int k = 0; k < shp.GetNumParts(); k++)
                if (isInTriangle(shp, k, _ptg)) return shp;
        }
        return (TGIS_Shape) GIS.Locate(_ptg, SELECT_DISTANCE / GIS.getZoom());
    }

    private static boolean isInTriangle(TGIS_Shape _shape, int _part, TGIS_Point _ptg) {
        TGIS_Point p1;
        TGIS_Point p2;
        double     side;
        int        left;
        int        right;

        if (_shape.GetPartSize(_part) < 3) return false;

        left = 0;
        right = 0;
        for (int i = 0; i < 3; i++) {
            p1 = _shape.GetPoint(_part, i);
            p2 = _shape.GetPoint(_part, (i + 1) % 3);
            side = (p2.X - p1.X) * (_ptg.Y - p1.Y) - (p2.Y - p1.Y) * (_ptg.X - p1.X);
            if (side > 0)
                left++;
            else if (side < 0)
                right++;
        }
        return left == 3 || right == 3;
    }

    private void GISMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_GISMousePressed
        TGIS_Shape  shp;
        ElementNode node;
        TreePath    path;

        if (layer == null || GIS.getMode() != TGIS_ViewerMode.Select) return;

        shp = locate(GIS.ScreenToMap(new TPoint(evt.getX(), evt.getY())));
        if (shp == null) return;

        // the selection in the tree selects shapes and shows properties
        node = ((ElementNode) treElements.getModel().getRoot()).find(elementId(shp));
        if (node == null) return;
        path = new TreePath(node.getPath());
        treElements.setSelectionPath(path);
        treElements.scrollPathToVisible(path);
    }//GEN-LAST:event_GISMousePressed

    private void GISMouseMoved(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_GISMouseMoved
        TGIS_Point ptg;

        if (GIS.getIsEmpty()) return;

        ptg = GIS.ScreenToMap(new TPoint(evt.getX(), evt.getY()));
        lblStatus.setText(String.format(Locale.US, "X: %.4f  Y: %.4f", ptg.X, ptg.Y));
    }//GEN-LAST:event_GISMouseMoved

    private void GISMouseWheelMoved(java.awt.event.MouseWheelEvent evt) {//GEN-FIRST:event_GISMouseWheelMoved
        if (GIS.getIsEmpty()) return;

        if (evt.getWheelRotation() < 0)
            GIS.ZoomBy(8.0 / 9, evt.getX(), evt.getY());
        else
            GIS.ZoomBy(9.0 / 8, evt.getX(), evt.getY());
    }//GEN-LAST:event_GISMouseWheelMoved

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
            java.util.logging.Logger.getLogger(BIMViewerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(BIMViewerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(BIMViewerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(BIMViewerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new BIMViewerUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private tatukgis.jdk.TGIS_ControlLegend GIS_Legend;
    private javax.swing.JButton btnDrag;
    private javax.swing.JButton btnExportShp;
    private javax.swing.JButton btnExportSqlite;
    private javax.swing.JButton btnFade;
    private javax.swing.JButton btnFind;
    private javax.swing.JButton btnFootprints;
    private javax.swing.JButton btnFullExtent;
    private javax.swing.JButton btnHide;
    private javax.swing.JButton btnIsolate;
    private javax.swing.JToggleButton btnMap;
    private javax.swing.JButton btnOffice;
    private javax.swing.JButton btnOpen;
    private javax.swing.JToggleButton btnPlan;
    private javax.swing.JButton btnReport;
    private javax.swing.JButton btnSample;
    private javax.swing.JButton btnSelect;
    private javax.swing.JButton btnShowAll;
    private javax.swing.JButton btnZoom;
    private javax.swing.JComboBox<String> cbColor;
    private javax.swing.JComboBox<String> cbStorey;
    private javax.swing.JCheckBox chkGroup;
    private javax.swing.JTextField edtFind;
    private javax.swing.JLabel lblColor;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStorey;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JPanel pnlTree;
    private javax.swing.JScrollPane scrElements;
    private javax.swing.JScrollPane scrProperties;
    private javax.swing.JToolBar.Separator sepColor;
    private javax.swing.JToolBar.Separator sepExport;
    private javax.swing.JToolBar.Separator sepFind;
    private javax.swing.JToolBar.Separator sepOpen;
    private javax.swing.JToolBar.Separator sepPlan;
    private javax.swing.JToolBar.Separator sepReport;
    private javax.swing.JToolBar.Separator sepStorey;
    private javax.swing.JSplitPane splInfo;
    private javax.swing.JSplitPane splLeft;
    private javax.swing.JSplitPane splMain;
    private javax.swing.JTable tblProperties;
    private javax.swing.JToolBar tlbMain;
    private javax.swing.JToolBar tlbTools;
    private javax.swing.JTree treElements;
    // End of variables declaration//GEN-END:variables
}
