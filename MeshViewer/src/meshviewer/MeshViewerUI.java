/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * MeshViewer sample - meshes with results of simulations (Java Swing).
 *
 * The sample needs the native MDAL library. On Windows: copy all files of
 * GDAL_enhanced.X64 (mdal.dll and libraries used by it) to the x64 subfolder
 * of the folder in which the sample is started. MDAL is only 64-bit, so a
 * 64-bit Java is needed. The jna.jar library used to call native code is in the
 * same folder as the DK library.
 *
 * What the sample shows:
 *   - Listing meshes and datasets of a file, and opening them as a compound
 *     layer, a grid or a vector layer, see OpenForm and MeshSource
 *   - Selecting a dataset, a time step and a vertical level
 *   - Arrows and animated traces of vectors
 *   - Values at a point, a profile along a line and a time series on a chart
 *   - Computed datasets, contours, export of a grid and of a mesh
 *   - Colors from palettes of SMS, see SmsPalettes
 *   - Saving images of all time steps
 *
 * Key TatukGIS classes used:
 *   TGIS_FileMDAL         - reads meshes, values, profiles and time series
 *   TGIS_LayerMDAL        - compound layer: grid, mesh, edges and arrows
 *   TGIS_LayerMDALGrid    - values of a mesh as a pixel layer
 *   TGIS_LayerMDALVector  - elements of a mesh as a vector layer
 *   TGIS_LayerMDALFlow    - animated traces
 *   TGIS_ContourGenerator - makes contours of a grid
 * =============================================================================
 */
package meshviewer;

import RemObjects.Elements.System.VarParameter;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDropEvent;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import tatukgis.jdk.TGIS_Bitmap;
import tatukgis.jdk.TGIS_CSCoordinateSystem;
import tatukgis.jdk.TGIS_CSGeographicCoordinateSystem;
import tatukgis.jdk.TGIS_CSProjectedCoordinateSystem;
import tatukgis.jdk.TGIS_Color;
import tatukgis.jdk.TGIS_ColorMap;
import tatukgis.jdk.TGIS_ColorMapMode;
import tatukgis.jdk.TGIS_ContourGenerator;
import tatukgis.jdk.TGIS_FieldType;
import tatukgis.jdk.TGIS_FileMDAL;
import tatukgis.jdk.TGIS_GradientMap;
import tatukgis.jdk.TGIS_LabelAlignment;
import tatukgis.jdk.TGIS_Layer;
import tatukgis.jdk.TGIS_LayerEvent;
import tatukgis.jdk.TGIS_LayerEventArgs;
import tatukgis.jdk.TGIS_LayerGRD;
import tatukgis.jdk.TGIS_LayerMDAL;
import tatukgis.jdk.TGIS_LayerMDALFlow;
import tatukgis.jdk.TGIS_LayerMDALGrid;
import tatukgis.jdk.TGIS_LayerMDALRaster;
import tatukgis.jdk.TGIS_LayerMDALVector;
import tatukgis.jdk.TGIS_LayerPixel;
import tatukgis.jdk.TGIS_LayerSHP;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_MDALArrowHead;
import tatukgis.jdk.TGIS_MDALDataLocation;
import tatukgis.jdk.TGIS_MDALDatasetGroup;
import tatukgis.jdk.TGIS_MDALElement;
import tatukgis.jdk.TGIS_Point;
import tatukgis.jdk.TGIS_ShapeType;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerMode;
import tatukgis.rtl.TPoint;

/**
 * Main frame of the MeshViewer sample.
 */
public class MeshViewerUI extends javax.swing.JFrame {

    // files shown in the tree
    private static final List<String> EXTENSIONS = Arrays.asList(
        "2dm", "3dm", "slf", "ser", "geo", "res", "sww", "mesh", "tin", "ply", "xmdf", "h5", "nc", "hdf", "grb",
        "grb2", "grib", "sup", "sms"
    );

    // values of lists, in the order of their items; the arrow scale 0 is the
    // true length
    private static final double[] ARROW_SCALES = {0.5, 1, 2, 5, 10, 20, 50, 100, 0};
    private static final double[] HEAD_SIZES   = {0.1, 0.2, 0.25, 0.3, 0.4, 0.5};
    private static final double[] TRACE_SPEEDS = {0.5, 1, 2, 4, 8};
    private static final int[]    FRAME_TIMES  = {20, 40, 80, 160, 320};
    private static final int[]    TRAILS       = {80, 92, 97};

    private static final String TRACES_NAME = "traces";

    // number of points of a profile, of contour intervals and of chart colors
    private static final int PROFILE_SAMPLES = 200;
    private static final int CONTOUR_STEPS   = 12;
    private static final int CHART_COLORS    = 64;

    /**
     * File or folder in the tree.
     */
    private static final class FileNode extends DefaultMutableTreeNode {

        private final File file;

        private FileNode(File _file) {
            super(_file.getName());
            file = _file;
        }
    }

    private final File dataFolder = new File(TGIS_Utils.GisSamplesDataDirDownload("Meshes.1"), "Samples/Meshes");
    private final File outFolder  = new File(System.getProperty("java.io.tmpdir"), "MeshViewer");

    private InfoTable  info;
    private ChartPanel chart;
    private Timer      tmrPlay;

    // the open layer, and parts of it or null
    private TGIS_Layer         layer;
    private TGIS_LayerMDAL     compound;
    private TGIS_LayerMDALGrid grid;
    private TGIS_FileMDAL      mesh;
    private TGIS_LayerMDALFlow traces;

    // indexes of dataset groups, in the order of items of the lists
    private final List<Integer> scalarGroups = new ArrayList<>();
    private final List<Integer> vectorGroups = new ArrayList<>();
    private final List<Integer> secondGroups = new ArrayList<>();

    private final SmsPalettes palettes = new SmsPalettes();

    // true when controls are set by the code
    private boolean updating;

    // the first point of a profile
    private TGIS_Point profileStart;

    private int contours;

    public MeshViewerUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        grpTools = new javax.swing.ButtonGroup();
        pnlTop = new javax.swing.JPanel();
        tlbMain = new javax.swing.JToolBar();
        btnOpen = new javax.swing.JButton();
        btnAttach = new javax.swing.JButton();
        sepProject = new javax.swing.JToolBar.Separator();
        btnOpenProject = new javax.swing.JButton();
        btnSaveProject = new javax.swing.JButton();
        sepTools = new javax.swing.JToolBar.Separator();
        btnFullExtent = new javax.swing.JButton();
        btnDrag = new javax.swing.JToggleButton();
        btnZoom = new javax.swing.JToggleButton();
        btnIdentify = new javax.swing.JToggleButton();
        btnProfile = new javax.swing.JToggleButton();
        btnSeries = new javax.swing.JToggleButton();
        lblHint = new javax.swing.JLabel();
        lblLibrary = new javax.swing.JLabel();
        splLeft = new javax.swing.JSplitPane();
        scrFiles = new javax.swing.JScrollPane();
        treFiles = new javax.swing.JTree();
        scrInfo = new javax.swing.JScrollPane();
        tblInfo = new javax.swing.JTable();
        splCenter = new javax.swing.JSplitPane();
        pnlMap = new javax.swing.JPanel();
        splLegend = new javax.swing.JSplitPane();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();
        GIS_Legend = new tatukgis.jdk.TGIS_ControlLegend();
        pnlTime = new javax.swing.JPanel();
        btnPlay = new javax.swing.JButton();
        trkTime = new javax.swing.JSlider();
        lblTime = new javax.swing.JLabel();
        pnlChart = new javax.swing.JPanel();
        tabSettings = new javax.swing.JTabbedPane();
        pnlValues = new javax.swing.JPanel();
        pnlValuesTop = new javax.swing.JPanel();
        grpShown = new javax.swing.JPanel();
        lblGroup = new javax.swing.JLabel();
        cmbGroup = new javax.swing.JComboBox<>();
        lblVector = new javax.swing.JLabel();
        cmbVector = new javax.swing.JComboBox<>();
        lblRamp = new javax.swing.JLabel();
        cmbRamp = new javax.swing.JComboBox<>();
        grpLayers = new javax.swing.JPanel();
        chkGrid = new javax.swing.JCheckBox();
        chkMesh = new javax.swing.JCheckBox();
        chkArrows = new javax.swing.JCheckBox();
        chkEdges = new javax.swing.JCheckBox();
        grpValues = new javax.swing.JPanel();
        lblLevel = new javax.swing.JLabel();
        edtLevel = new javax.swing.JTextField();
        lblNoData = new javax.swing.JLabel();
        edtNoData = new javax.swing.JTextField();
        lblPalette = new javax.swing.JLabel();
        cmbPalette = new javax.swing.JComboBox<>();
        lblOpenPalette = new javax.swing.JLabel();
        btnPalette = new javax.swing.JButton();
        pnlVectors = new javax.swing.JPanel();
        pnlVectorsTop = new javax.swing.JPanel();
        grpArrows = new javax.swing.JPanel();
        lblSpacing = new javax.swing.JLabel();
        cmbSpacing = new javax.swing.JComboBox<>();
        lblArrowScale = new javax.swing.JLabel();
        cmbArrowScale = new javax.swing.JComboBox<>();
        lblArrowHead = new javax.swing.JLabel();
        cmbArrowHead = new javax.swing.JComboBox<>();
        lblHeadLength = new javax.swing.JLabel();
        cmbHeadLength = new javax.swing.JComboBox<>();
        lblHeadWidth = new javax.swing.JLabel();
        cmbHeadWidth = new javax.swing.JComboBox<>();
        lblArrowColors = new javax.swing.JLabel();
        cmbArrowColors = new javax.swing.JComboBox<>();
        grpTraces = new javax.swing.JPanel();
        chkTraces = new javax.swing.JCheckBox();
        lblTraces = new javax.swing.JLabel();
        lblTraceColors = new javax.swing.JLabel();
        cmbTraceColors = new javax.swing.JComboBox<>();
        lblTrail = new javax.swing.JLabel();
        cmbTrail = new javax.swing.JComboBox<>();
        lblTraceSpeed = new javax.swing.JLabel();
        cmbTraceSpeed = new javax.swing.JComboBox<>();
        lblFrameTime = new javax.swing.JLabel();
        cmbFrameTime = new javax.swing.JComboBox<>();
        pnlTools = new javax.swing.JPanel();
        pnlToolsTop = new javax.swing.JPanel();
        grpCompute = new javax.swing.JPanel();
        lblSecond = new javax.swing.JLabel();
        cmbSecond = new javax.swing.JComboBox<>();
        cmbOperation = new javax.swing.JComboBox<>();
        btnCompute = new javax.swing.JButton();
        grpExport = new javax.swing.JPanel();
        btnContours = new javax.swing.JButton();
        btnExportGrid = new javax.swing.JButton();
        btnExportVector = new javax.swing.JButton();
        btnFrames = new javax.swing.JButton();
        pnlStatus = new javax.swing.JPanel();
        lblMessage = new javax.swing.JLabel();
        lblCoordinates = new javax.swing.JLabel();
        lblProjection = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("MeshViewer - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });

        pnlTop.setLayout(new java.awt.BorderLayout(0, 0));

        tlbMain.setRollover(true);

        btnOpen.setText("Open...");
        btnOpen.setFocusable(false);
        btnOpen.setToolTipText("Shows meshes and datasets of a file");
        btnOpen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOpenActionPerformed(evt);
            }
        });
        tlbMain.add(btnOpen);

        btnAttach.setText("Attach datasets...");
        btnAttach.setFocusable(false);
        btnAttach.setToolTipText("Adds results made for the open mesh");
        btnAttach.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAttachActionPerformed(evt);
            }
        });
        tlbMain.add(btnAttach);
        tlbMain.add(sepProject);

        btnOpenProject.setText("Open project...");
        btnOpenProject.setFocusable(false);
        btnOpenProject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOpenProjectActionPerformed(evt);
            }
        });
        tlbMain.add(btnOpenProject);

        btnSaveProject.setText("Save project...");
        btnSaveProject.setFocusable(false);
        btnSaveProject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveProjectActionPerformed(evt);
            }
        });
        tlbMain.add(btnSaveProject);
        tlbMain.add(sepTools);

        btnFullExtent.setText("Full extent");
        btnFullExtent.setFocusable(false);
        btnFullExtent.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFullExtentActionPerformed(evt);
            }
        });
        tlbMain.add(btnFullExtent);

        btnDrag.setToolTipText("Drag the map");
        btnDrag.setText("Drag");
        grpTools.add(btnDrag);
        btnDrag.setFocusable(false);
        btnDrag.setSelected(true);
        btnDrag.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                toolActionPerformed(evt);
            }
        });
        tlbMain.add(btnDrag);

        btnZoom.setToolTipText("Zoom to a rectangle");
        btnZoom.setText("Zoom");
        grpTools.add(btnZoom);
        btnZoom.setFocusable(false);
        btnZoom.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                toolActionPerformed(evt);
            }
        });
        tlbMain.add(btnZoom);

        btnIdentify.setToolTipText("Click the map to see values of all datasets");
        btnIdentify.setText("Identify");
        grpTools.add(btnIdentify);
        btnIdentify.setFocusable(false);
        btnIdentify.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                toolActionPerformed(evt);
            }
        });
        tlbMain.add(btnIdentify);

        btnProfile.setToolTipText("Click two points to see values along a line");
        btnProfile.setText("Profile");
        grpTools.add(btnProfile);
        btnProfile.setFocusable(false);
        btnProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                toolActionPerformed(evt);
            }
        });
        tlbMain.add(btnProfile);

        btnSeries.setToolTipText("Click the map to see values in time");
        btnSeries.setText("Time series");
        grpTools.add(btnSeries);
        btnSeries.setFocusable(false);
        btnSeries.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                toolActionPerformed(evt);
            }
        });
        tlbMain.add(btnSeries);

        pnlTop.add(tlbMain, java.awt.BorderLayout.NORTH);

        lblHint.setText(" ");
        lblHint.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        pnlTop.add(lblHint, java.awt.BorderLayout.CENTER);

        lblLibrary.setText("MDAL");
        lblLibrary.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        pnlTop.add(lblLibrary, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlTop, java.awt.BorderLayout.NORTH);

        splLeft.setOrientation(javax.swing.JSplitPane.VERTICAL_SPLIT);
        splLeft.setResizeWeight(0.0);

        scrFiles.setPreferredSize(new java.awt.Dimension(280, 160));

        treFiles.setToolTipText("Double click a file to open it");
        treFiles.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                treFilesMouseClicked(evt);
            }
        });
        scrFiles.setViewportView(treFiles);

        splLeft.setTopComponent(scrFiles);

        scrInfo.setPreferredSize(new java.awt.Dimension(280, 480));
        scrInfo.setViewportView(tblInfo);

        splLeft.setBottomComponent(scrInfo);

        getContentPane().add(splLeft, java.awt.BorderLayout.WEST);

        splCenter.setOrientation(javax.swing.JSplitPane.VERTICAL_SPLIT);
        splCenter.setResizeWeight(1.0);

        pnlMap.setLayout(new java.awt.BorderLayout(0, 0));

        splLegend.setResizeWeight(1.0);

        GIS.setPreferredSize(new java.awt.Dimension(520, 400));
        GIS.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                GISMouseReleased(evt);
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
        splLegend.setLeftComponent(GIS);

        GIS_Legend.setPreferredSize(new java.awt.Dimension(170, 400));
        GIS_Legend.setGIS_Viewer(GIS);
        splLegend.setRightComponent(GIS_Legend);

        pnlMap.add(splLegend, java.awt.BorderLayout.CENTER);

        pnlTime.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 6, 3, 6));
        pnlTime.setLayout(new java.awt.BorderLayout(6, 0));

        btnPlay.setText("Play");
        btnPlay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPlayActionPerformed(evt);
            }
        });
        pnlTime.add(btnPlay, java.awt.BorderLayout.WEST);

        trkTime.setMaximum(0);
        trkTime.setValue(0);
        trkTime.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                trkTimeStateChanged(evt);
            }
        });
        pnlTime.add(trkTime, java.awt.BorderLayout.CENTER);

        lblTime.setText(" ");
        pnlTime.add(lblTime, java.awt.BorderLayout.EAST);

        pnlMap.add(pnlTime, java.awt.BorderLayout.SOUTH);

        splCenter.setTopComponent(pnlMap);

        pnlChart.setPreferredSize(new java.awt.Dimension(690, 210));
        pnlChart.setLayout(new java.awt.BorderLayout(0, 0));
        splCenter.setBottomComponent(pnlChart);

        getContentPane().add(splCenter, java.awt.BorderLayout.CENTER);

        tabSettings.setPreferredSize(new java.awt.Dimension(250, 640));

        pnlValues.setLayout(new java.awt.BorderLayout(0, 0));

        pnlValuesTop.setLayout(new javax.swing.BoxLayout(pnlValuesTop, javax.swing.BoxLayout.Y_AXIS));

        grpShown.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Datasets"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpShown.setLayout(new java.awt.GridLayout(0, 1, 0, 3));

        lblGroup.setText("Values");
        grpShown.add(lblGroup);

        cmbGroup.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbGroupActionPerformed(evt);
            }
        });
        grpShown.add(cmbGroup);

        lblVector.setText("Vectors");
        grpShown.add(lblVector);

        cmbVector.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbVectorActionPerformed(evt);
            }
        });
        grpShown.add(cmbVector);

        lblRamp.setText("Color ramp");
        grpShown.add(lblRamp);

        cmbRamp.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Plasma", "Inferno", "Magma", "Rainbow1", "BlueRed", "Ocean1", "Heat", "Greys" }));
        cmbRamp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbRampActionPerformed(evt);
            }
        });
        grpShown.add(cmbRamp);

        pnlValuesTop.add(grpShown);

        grpLayers.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Layers"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpLayers.setLayout(new java.awt.GridLayout(2, 2, 0, 0));

        chkGrid.setText("Grid");
        chkGrid.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                layerActionPerformed(evt);
            }
        });
        grpLayers.add(chkGrid);

        chkMesh.setText("Mesh lines");
        chkMesh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                layerActionPerformed(evt);
            }
        });
        grpLayers.add(chkMesh);

        chkArrows.setText("Arrows");
        chkArrows.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                layerActionPerformed(evt);
            }
        });
        grpLayers.add(chkArrows);

        chkEdges.setText("Edges");
        chkEdges.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                layerActionPerformed(evt);
            }
        });
        grpLayers.add(chkEdges);

        pnlValuesTop.add(grpLayers);

        grpValues.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Grid"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpValues.setLayout(new java.awt.GridLayout(0, 2, 6, 3));

        lblLevel.setText("Vertical level");
        grpValues.add(lblLevel);

        edtLevel.setText("0");
        edtLevel.setToolTipText("Level of datasets on volumes. Press Enter to apply");
        edtLevel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                edtLevelActionPerformed(evt);
            }
        });
        grpValues.add(edtLevel);

        lblNoData.setText("No-data value");
        grpValues.add(lblNoData);

        edtNoData.setToolTipText("Cells with this value are not drawn. Press Enter to apply");
        edtNoData.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                edtNoDataActionPerformed(evt);
            }
        });
        grpValues.add(edtNoData);

        lblPalette.setText("SMS palette");
        grpValues.add(lblPalette);

        cmbPalette.setToolTipText("Palette of the file used for the grid");
        cmbPalette.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbPaletteActionPerformed(evt);
            }
        });
        grpValues.add(cmbPalette);

        lblOpenPalette.setText("");
        grpValues.add(lblOpenPalette);

        btnPalette.setText("Open .pal...");
        btnPalette.setToolTipText("Reads palettes from a file of SMS");
        btnPalette.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPaletteActionPerformed(evt);
            }
        });
        grpValues.add(btnPalette);

        pnlValuesTop.add(grpValues);

        pnlValues.add(pnlValuesTop, java.awt.BorderLayout.NORTH);

        tabSettings.addTab("Values", pnlValues);

        pnlVectors.setLayout(new java.awt.BorderLayout(0, 0));

        pnlVectorsTop.setLayout(new javax.swing.BoxLayout(pnlVectorsTop, javax.swing.BoxLayout.Y_AXIS));

        grpArrows.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Arrows"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpArrows.setLayout(new java.awt.GridLayout(0, 2, 6, 3));

        lblSpacing.setText("Spacing");
        grpArrows.add(lblSpacing);

        cmbSpacing.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "36 pixels", "Every mesh cell", "Every 2 cells", "Every 3 cells", "Every 4 cells", "Every 5 cells", "Every 6 cells", "Every 7 cells", "Every 8 cells", "Every 9 cells", "Every 10 cells", "Every 11 cells", "Every 12 cells", "Every 13 cells", "Every 14 cells", "Every 15 cells", "Every 16 cells", "Every 17 cells", "Every 18 cells", "Every 19 cells", "Every 20 cells" }));
        cmbSpacing.setToolTipText("How densely arrows are drawn");
        cmbSpacing.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                arrowStyleActionPerformed(evt);
            }
        });
        grpArrows.add(cmbSpacing);

        lblArrowScale.setText("Length");
        grpArrows.add(lblArrowScale);

        cmbArrowScale.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "x0.5", "x1", "x2", "x5", "x10", "x20", "x50", "x100", "True length" }));
        cmbArrowScale.setSelectedIndex(1);
        cmbArrowScale.setToolTipText("At x1 the longest arrow reaches the next one");
        cmbArrowScale.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                arrowStyleActionPerformed(evt);
            }
        });
        grpArrows.add(cmbArrowScale);

        lblArrowHead.setText("Head");
        grpArrows.add(lblArrowHead);

        cmbArrowHead.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Open", "Closed" }));
        cmbArrowHead.setToolTipText("Two lines, or a filled triangle");
        cmbArrowHead.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                arrowStyleActionPerformed(evt);
            }
        });
        grpArrows.add(cmbArrowHead);

        lblHeadLength.setText("Head length");
        grpArrows.add(lblHeadLength);

        cmbHeadLength.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "10%", "20%", "25%", "30%", "40%", "50%" }));
        cmbHeadLength.setSelectedIndex(3);
        cmbHeadLength.setToolTipText("Part of the arrow length");
        cmbHeadLength.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                arrowStyleActionPerformed(evt);
            }
        });
        grpArrows.add(cmbHeadLength);

        lblHeadWidth.setText("Head width");
        grpArrows.add(lblHeadWidth);

        cmbHeadWidth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "10%", "20%", "25%", "30%", "40%", "50%" }));
        cmbHeadWidth.setSelectedIndex(2);
        cmbHeadWidth.setToolTipText("Part of the arrow length");
        cmbHeadWidth.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                arrowStyleActionPerformed(evt);
            }
        });
        grpArrows.add(cmbHeadWidth);

        lblArrowColors.setText("Colors");
        grpArrows.add(lblArrowColors);

        cmbArrowColors.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "One color", "OrangeRed", "YellowOrangeRed", "Reds", "Inferno", "Viridis", "Turbo" }));
        cmbArrowColors.setToolTipText("Color ramp by the magnitude, or one color");
        cmbArrowColors.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                arrowStyleActionPerformed(evt);
            }
        });
        grpArrows.add(cmbArrowColors);

        pnlVectorsTop.add(grpArrows);

        grpTraces.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Traces"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpTraces.setLayout(new java.awt.GridLayout(0, 2, 6, 3));

        chkTraces.setText("Show traces");
        chkTraces.setToolTipText("Particles carried by vectors leave fading trails");
        chkTraces.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkTracesActionPerformed(evt);
            }
        });
        grpTraces.add(chkTraces);

        lblTraces.setText("");
        grpTraces.add(lblTraces);

        lblTraceColors.setText("Colors");
        grpTraces.add(lblTraceColors);

        cmbTraceColors.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "White", "Dark", "Blues1", "Ice1", "Arctic", "OrangeRed", "Turbo" }));
        cmbTraceColors.setSelectedIndex(2);
        cmbTraceColors.setToolTipText("Color ramp by the speed, or one color");
        cmbTraceColors.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tracesActionPerformed(evt);
            }
        });
        grpTraces.add(cmbTraceColors);

        lblTrail.setText("Trail");
        grpTraces.add(lblTrail);

        cmbTrail.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Short", "Medium", "Long" }));
        cmbTrail.setSelectedIndex(1);
        cmbTrail.setToolTipText("Part of a trail kept from one frame to the next");
        cmbTrail.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tracesActionPerformed(evt);
            }
        });
        grpTraces.add(cmbTrail);

        lblTraceSpeed.setText("Speed");
        grpTraces.add(lblTraceSpeed);

        cmbTraceSpeed.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "0.5 px", "1 px", "2 px", "4 px", "8 px" }));
        cmbTraceSpeed.setSelectedIndex(2);
        cmbTraceSpeed.setToolTipText("Pixels which a particle of the fastest flow moves in a frame");
        cmbTraceSpeed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tracesActionPerformed(evt);
            }
        });
        grpTraces.add(cmbTraceSpeed);

        lblFrameTime.setText("Frame time");
        grpTraces.add(lblFrameTime);

        cmbFrameTime.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "20 ms", "40 ms", "80 ms", "160 ms", "320 ms" }));
        cmbFrameTime.setSelectedIndex(1);
        cmbFrameTime.setToolTipText("Interval between frames");
        cmbFrameTime.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tracesActionPerformed(evt);
            }
        });
        grpTraces.add(cmbFrameTime);

        pnlVectorsTop.add(grpTraces);

        pnlVectors.add(pnlVectorsTop, java.awt.BorderLayout.NORTH);

        tabSettings.addTab("Vectors", pnlVectors);

        pnlTools.setLayout(new java.awt.BorderLayout(0, 0));

        pnlToolsTop.setLayout(new javax.swing.BoxLayout(pnlToolsTop, javax.swing.BoxLayout.Y_AXIS));

        grpCompute.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Computed group"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpCompute.setLayout(new java.awt.GridLayout(0, 1, 0, 3));

        lblSecond.setText("Values and the second group");
        grpCompute.add(lblSecond);

        cmbSecond.setToolTipText("The second group must have values on the same elements");
        grpCompute.add(cmbSecond);

        cmbOperation.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Values minus the second group", "Values times the second group" }));
        grpCompute.add(cmbOperation);

        btnCompute.setText("Add computed group");
        btnCompute.setToolTipText("Adds the result to the list of values and shows it");
        btnCompute.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnComputeActionPerformed(evt);
            }
        });
        grpCompute.add(btnCompute);

        pnlToolsTop.add(grpCompute);

        grpExport.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Results"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpExport.setLayout(new java.awt.GridLayout(0, 1, 0, 3));

        btnContours.setText("Contours");
        btnContours.setToolTipText("Adds a layer with contours of the grid");
        btnContours.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnContoursActionPerformed(evt);
            }
        });
        grpExport.add(btnContours);

        btnExportGrid.setText("Export grid to GRD...");
        btnExportGrid.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportGridActionPerformed(evt);
            }
        });
        grpExport.add(btnExportGrid);

        btnExportVector.setText("Export mesh to SHP...");
        btnExportVector.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportVectorActionPerformed(evt);
            }
        });
        grpExport.add(btnExportVector);

        btnFrames.setText("Save images of time steps...");
        btnFrames.setToolTipText("Saves a PNG of the map for each time step");
        btnFrames.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFramesActionPerformed(evt);
            }
        });
        grpExport.add(btnFrames);

        pnlToolsTop.add(grpExport);

        pnlTools.add(pnlToolsTop, java.awt.BorderLayout.NORTH);

        tabSettings.addTab("Tools", pnlTools);

        getContentPane().add(tabSettings, java.awt.BorderLayout.EAST);

        pnlStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        pnlStatus.setLayout(new java.awt.GridLayout(1, 3, 6, 0));

        lblMessage.setText(" ");
        pnlStatus.add(lblMessage);

        lblCoordinates.setText(" ");
        pnlStatus.add(lblCoordinates);

        lblProjection.setText(" ");
        pnlStatus.add(lblProjection);

        getContentPane().add(pnlStatus, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        chart = new ChartPanel("Press Profile or Time series, then click the map");
        pnlChart.add(chart);
        info = new InfoTable(tblInfo);

        tmrPlay = new Timer(300, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent _e) {
                nextTime();
            }
        });

        GIS_Legend.setLayerActiveChangeEvent(new TGIS_LayerEvent() {
            @Override
            public void Invoke(Object _sender, TGIS_LayerEventArgs _e) {
                showLayers();
                showInfo();
            }
        });

        new DropTarget(this, new DropTargetAdapter() {
            @Override
            public void drop(DropTargetDropEvent _e) {
                dropFile(_e);
            }
        });

        fillFiles();
        updateControls();
        lblLibrary.setText(MeshLibrary.getVersion());
        btnOpen.setEnabled(MeshLibrary.isLoaded());
        treFiles.setEnabled(MeshLibrary.isLoaded());
        if (!MeshLibrary.isLoaded())
            showError(MeshLibrary.getHelp());
    }//GEN-LAST:event_formWindowOpened

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        tmrPlay.stop();
        stopTraces();
    }//GEN-LAST:event_formWindowClosing

    private void showError(String _text) {
        JOptionPane.showMessageDialog(this, _text, "MeshViewer", JOptionPane.ERROR_MESSAGE);
    }

    // -------------------------------------------------------------------------
    // files
    // -------------------------------------------------------------------------

    private void fillFiles() {
        FileNode root;

        root = new FileNode(dataFolder);
        addFiles(root);
        treFiles.setModel(new DefaultTreeModel(root));
    }

    /**
     * Adds files of a folder which can be meshes.
     */
    private static void addFiles(FileNode _node) {
        FileNode node;
        File[]   files;
        String   name;

        files = _node.file.listFiles();
        if (files == null) return;

        Arrays.sort(files);
        for (File file : files) {
            node = new FileNode(file);
            if (file.isDirectory()) {
                addFiles(node);
                if (node.getChildCount() > 0)
                    _node.add(node);
            }
            else {
                name = file.getName().toLowerCase(Locale.ROOT);
                if (EXTENSIONS.contains(name.substring(name.lastIndexOf('.') + 1)))
                    _node.add(node);
            }
        }
    }

    private void treFilesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_treFilesMouseClicked
        TreePath path;
        FileNode node;

        path = treFiles.getPathForLocation(evt.getX(), evt.getY());
        if (evt.getClickCount() != 2 || path == null || !treFiles.isEnabled()) return;

        node = (FileNode) path.getLastPathComponent();
        if (node.file.isFile())
            openFile(node.file);
    }//GEN-LAST:event_treFilesMouseClicked

    private File selectFile(File _folder, String _title, String _filter, String... _extensions) {
        JFileChooser dlg;

        dlg = new JFileChooser(_folder);
        dlg.setDialogTitle(_title);
        dlg.setFileFilter(new FileNameExtensionFilter(_filter, _extensions));
        return dlg.showOpenDialog(this) == JFileChooser.APPROVE_OPTION ? dlg.getSelectedFile() : null;
    }

    private File selectSaveFile(String _filter, String _extension) {
        JFileChooser dlg;
        File         res;

        dlg = new JFileChooser(outFolder);
        dlg.setFileFilter(new FileNameExtensionFilter(_filter, _extension));
        dlg.setSelectedFile(new File(new File(layer.getPath()).getName() + "." + _extension));
        if (dlg.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return null;

        res = dlg.getSelectedFile();
        if (!res.getName().toLowerCase(Locale.ROOT).endsWith("." + _extension))
            res = new File(res.getPath() + "." + _extension);
        if (res.exists() && JOptionPane.showConfirmDialog(
            this, "Overwrite " + res + "?", "MeshViewer", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return null;
        return res;
    }

    private void btnOpenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOpenActionPerformed
        File file;

        file = selectFile(
            dataFolder, "Open a mesh", "Meshes", EXTENSIONS.toArray(new String[EXTENSIONS.size()])
        );
        if (file != null)
            openFile(file);
    }//GEN-LAST:event_btnOpenActionPerformed

    /**
     * Shows what is in the file and opens the selected part.
     */
    private void openFile(File _file) {
        MeshSource source;

        source = new OpenForm(this, true).execute(_file);
        if (source != null)
            openSource(source);
    }

    /**
     * Opens a file dropped on the window; the dialog is shown only if there is
     * something to choose.
     */
    private void dropFile(DropTargetDropEvent _e) {
        List<?>    files;
        final File file;

        try {
            _e.acceptDrop(DnDConstants.ACTION_COPY);
            files = (List<?>) _e.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
            _e.dropComplete(true);
        }
        catch (Exception ex) {
            _e.dropComplete(false);
            return;
        }
        if (files.isEmpty() || !MeshLibrary.isLoaded()) return;

        // later, because a dialog would block the source of the file
        file = (File) files.get(0);
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MeshSource source;

                source = MeshSource.direct(file);
                if (source != null)
                    openSource(source);
                else
                    openFile(file);
            }
        });
    }

    private void openSource(MeshSource _source) {
        TGIS_Layer la;
        long       start;

        closeLayer();
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            start = System.currentTimeMillis();
            la = _source.createLayer();
            if (la == null)
                throw new IllegalArgumentException("Not recognized: " + _source.getFile());

            GIS.Add(la);
            bindLayer(la);
            if (mesh != null && _source.getGroup() >= 0) {
                if (mesh.IsGridGroup(_source.getGroup()))
                    mesh.setScalarGroup(_source.getGroup());
                if (!mesh.getGroup(_source.getGroup()).getIsScalar())
                    mesh.setVectorGroup(_source.getGroup());
            }
            GIS.FullExtent();
            lblMessage.setText(
                _source.getFile().getName() + " opened in " + (System.currentTimeMillis() - start) + " ms"
            );
        }
        catch (Exception ex) {
            closeLayer();
            showError(ex.toString());
        }
        finally {
            setCursor(Cursor.getDefaultCursor());
        }
        updateControls();
    }

    private void closeLayer() {
        stopTraces();
        setPlaying(false);
        GIS.Close();

        layer = null;
        compound = null;
        grid = null;
        mesh = null;
        profileStart = null;
        contours = 0;
        chart.clear();
    }

    /**
     * Finds parts of the layer: a grid, a mesh file.
     */
    private void bindLayer(TGIS_Layer _layer) {
        layer = _layer;
        if (_layer instanceof TGIS_LayerMDAL) {
            compound = (TGIS_LayerMDAL) _layer;
            grid = compound.getGrid();
            mesh = compound.getMeshFile();
        }
        else if (_layer instanceof TGIS_LayerMDALGrid) {
            grid = (TGIS_LayerMDALGrid) _layer;
            mesh = grid.getMeshFile();
        }
        else if (_layer instanceof TGIS_LayerMDALVector)
            mesh = ((TGIS_LayerMDALVector) _layer).getMeshFile();
    }

    /**
     * Adds results calculated for the open mesh.
     */
    private void btnAttachActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAttachActionPerformed
        File file;

        file = selectFile(
            new File(layer.getPath()).getParentFile(), "Attach results made for this mesh",
            "Results of a mesh", "dat", "xmdf", "xdmf", "xmf", "h5", "slf"
        );
        if (file == null) return;

        try {
            compound.LoadDatasets(file.getPath());
        }
        catch (Exception ex) {
            showError(ex.toString());
        }
        updateControls();
        refreshMap();
    }//GEN-LAST:event_btnAttachActionPerformed

    private void btnSaveProjectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveProjectActionPerformed
        File file;

        file = selectSaveFile("TatukGIS project", "ttkproject");
        if (file == null) return;

        // traces are only a view of vectors, not a layer of the project
        stopTraces();
        try {
            GIS.SaveProjectAs(file.getPath());
            lblMessage.setText("Saved: " + file.getName());
        }
        catch (Exception ex) {
            showError(ex.toString());
        }
        showVectors();
    }//GEN-LAST:event_btnSaveProjectActionPerformed

    private void btnOpenProjectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOpenProjectActionPerformed
        File       file;
        TGIS_Layer la;

        file = selectFile(outFolder, "Open a project", "TatukGIS project", "ttkproject");
        if (file == null) return;

        closeLayer();
        try {
            GIS.Open(file.getPath());
            // the first mesh; other layers can be contours
            for (int i = 0; i < GIS.getItems().getCount() && layer == null; i++) {
                la = (TGIS_Layer) GIS.getItems().getItems(i);
                if (la instanceof TGIS_LayerMDAL || la instanceof TGIS_LayerMDALGrid
                    || la instanceof TGIS_LayerMDALVector || la instanceof TGIS_LayerMDALRaster)
                    bindLayer(la);
            }
            lblMessage.setText(file.getName());
        }
        catch (Exception ex) {
            closeLayer();
            showError(ex.toString());
        }
        updateControls();
    }//GEN-LAST:event_btnOpenProjectActionPerformed

    // -------------------------------------------------------------------------
    // state of controls
    // -------------------------------------------------------------------------

    /**
     * Shows parameters of the open layer in all controls.
     */
    private void updateControls() {
        TGIS_MDALDatasetGroup group;
        TGIS_GradientMap      ramp;
        String                name;

        updating = true;
        try {
            scalarGroups.clear();
            vectorGroups.clear();
            secondGroups.clear();
            cmbGroup.removeAllItems();
            cmbVector.removeAllItems();
            cmbSecond.removeAllItems();
            for (int i = 0; mesh != null && i < mesh.getGroupCount(); i++) {
                group = mesh.getGroup(i);
                name = group.getName();
                if (group.getDatasetCount() > 1)
                    name += " (" + group.getDatasetCount() + " steps)";

                if (mesh.IsGridGroup(i)) {
                    scalarGroups.add(i);
                    cmbGroup.addItem(name);
                }
                if (!group.getIsScalar()) {
                    vectorGroups.add(i);
                    cmbVector.addItem(name);
                }
                if (group.getLocation() != TGIS_MDALDataLocation.Volumes) {
                    secondGroups.add(i);
                    cmbSecond.addItem(group.getName());
                }
            }

            trkTime.setMaximum(mesh != null ? Math.max(0, mesh.getTimeCount() - 1) : 0);
            if (mesh != null) {
                cmbGroup.setSelectedIndex(scalarGroups.indexOf(mesh.getScalarGroup()));
                cmbVector.setSelectedIndex(vectorGroups.indexOf(mesh.getVectorGroup()));
                trkTime.setValue(mesh.getTimeIndex());
                edtLevel.setText(String.valueOf(mesh.getVerticalLevel()));
                edtNoData.setText(String.valueOf(
                    grid != null ? grid.getParams().getPixel().getGridNoValue() : mesh.getNoDataValue()
                ));
            }
            if (grid != null) {
                ramp = grid.getParams().getPixel().getColorRamp();
                if (ramp != null)
                    cmbRamp.setSelectedItem(ramp.getName());
            }
        }
        finally {
            updating = false;
        }

        cmbGroup.setEnabled(cmbGroup.getItemCount() > 0);
        cmbVector.setEnabled(cmbVector.getItemCount() > 0);
        cmbRamp.setEnabled(grid != null);
        edtLevel.setEnabled(mesh != null && mesh.getLevelsCount() > 0);
        edtNoData.setEnabled(mesh != null);
        btnPalette.setEnabled(grid != null);
        cmbPalette.setEnabled(grid != null && palettes.getCount() > 0);
        trkTime.setEnabled(trkTime.getMaximum() > 0);
        btnPlay.setEnabled(trkTime.getMaximum() > 0);

        cmbSecond.setEnabled(compound != null);
        cmbOperation.setEnabled(compound != null);
        btnCompute.setEnabled(compound != null && cmbSecond.getItemCount() > 0);
        btnContours.setEnabled(grid != null);
        btnExportGrid.setEnabled(grid != null);
        btnExportVector.setEnabled(meshLayer() != null);
        btnFrames.setEnabled(trkTime.getMaximum() > 0);
        btnAttach.setEnabled(compound != null);
        btnSaveProject.setEnabled(layer != null);

        showLayers();
        showVectors();
        showTime();
        showInfo();
        showHint();
        lblProjection.setText(csText());
    }

    /**
     * Shows which layers of the compound are active.
     */
    private void showLayers() {
        showLayer(chkGrid, compound == null ? null : compound.getGrid());
        showLayer(chkMesh, compound == null ? null : compound.getMesh());
        showLayer(chkArrows, compound == null ? null : compound.getArrows());
        showLayer(chkEdges, compound == null ? null : compound.getEdges());
    }

    private static void showLayer(javax.swing.JCheckBox _check, TGIS_Layer _layer) {
        _check.setEnabled(_layer != null);
        _check.setSelected(_layer != null && _layer.getActive());
    }

    /**
     * Shows the style of arrows.
     */
    private void showVectors() {
        TGIS_LayerMDALVector arrows;

        arrows = arrowsLayer();
        for (JComboBox<?> combo : new JComboBox<?>[] {
            cmbSpacing, cmbArrowScale, cmbArrowHead, cmbHeadLength, cmbHeadWidth, cmbArrowColors
        })
            combo.setEnabled(arrows != null);

        updating = true;
        try {
            if (arrows != null) {
                cmbSpacing.setSelectedIndex(Math.min(arrows.getArrowSpacing(), cmbSpacing.getItemCount() - 1));
                cmbArrowScale.setSelectedIndex(nearest(ARROW_SCALES, arrows.getArrowScale()));
                cmbArrowHead.setSelectedIndex(arrows.getArrowHead() == TGIS_MDALArrowHead.Closed ? 1 : 0);
                cmbHeadLength.setSelectedIndex(nearest(HEAD_SIZES, arrows.getArrowHeadLength()));
                cmbHeadWidth.setSelectedIndex(nearest(HEAD_SIZES, arrows.getArrowHeadWidth()));
                cmbArrowColors.setSelectedIndex(0);
                cmbArrowColors.setSelectedItem(arrows.getArrowColorRamp());
            }
        }
        finally {
            updating = false;
        }

        chkTraces.setEnabled(compound != null && compound.getVectorGroup() >= 0);
        chkTraces.setSelected(traces != null);
    }

    private static int nearest(double[] _values, double _value) {
        int res;

        res = 0;
        for (int i = 1; i < _values.length; i++) {
            if (Math.abs(_values[i] - _value) < Math.abs(_values[res] - _value))
                res = i;
        }
        return res;
    }

    private static String dateText(Calendar _date) {
        SimpleDateFormat format;

        format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        format.setTimeZone(_date.getTimeZone());
        return format.format(_date.getTime());
    }

    /**
     * Date of a time step, counted from the first one: getTimeDate has only
     * full hours.
     */
    private Calendar stepDate(int _index) {
        Calendar res;

        res = (Calendar) mesh.getTimeDate(0).clone();
        res.add(Calendar.SECOND, (int) Math.round(3600 * (mesh.getTime(_index) - mesh.getTime(0))));
        return res;
    }

    private String timeText() {
        String res;
        int    index;

        if (mesh == null || mesh.getTimeCount() == 0) return " ";

        index = mesh.getTimeIndex();
        res = (index + 1) + " of " + mesh.getTimeCount() + ": ";
        if (mesh.getHasReferenceTime())
            return res + dateText(stepDate(index));
        else
            return res + String.format("%.3f h", mesh.getTime(index));
    }

    private void showTime() {
        lblTime.setText(timeText());
    }

    private String csText() {
        TGIS_CSCoordinateSystem cs;

        cs = GIS.getCS();
        return cs == null || cs.getEPSG() == 0 ? "Unknown coordinate system" : cs.getFriendlyName();
    }

    /**
     * Shows properties of the layer and its datasets.
     */
    private void showInfo() {
        TGIS_MDALDatasetGroup group;
        TGIS_LayerPixel       pixel;
        boolean               arrows;

        info.clear();
        if (layer == null) return;

        info.addSection("Layer");
        info.add("Name", layer.getCaption());
        info.add("Opened as", compound != null ? "compound" : layer instanceof TGIS_LayerPixel ? "grid" : "mesh");
        info.add("Coordinates", csText());

        if (mesh == null) {
            if (layer instanceof TGIS_LayerPixel) {
                pixel = (TGIS_LayerPixel) layer;
                info.addSection("Raster");
                info.add("Width", pixel.getBitWidth());
                info.add("Height", pixel.getBitHeight());
                info.add("Bands", pixel.getBandsCount());
                info.add("Minimum", number(pixel.getMinHeight()));
                info.add("Maximum", number(pixel.getMaxHeight()));
            }
            return;
        }

        info.addSection("Mesh");
        info.add("Driver", mesh.getMeshDriver());
        if (mesh.getMeshCount() > 1)
            info.add("Mesh " + (mesh.getMeshIndex() + 1) + " of " + mesh.getMeshCount(), mesh.getMeshName());
        info.add("Vertices", mesh.getVertexCount());
        info.add("Edges", mesh.getEdgeCount());
        info.add("Faces", mesh.getFaceCount());
        info.add("Triangles", mesh.getTriangleCount());
        info.add("Time steps", mesh.getTimeCount());
        info.add("Levels", mesh.getLevelsCount());

        // vectors are marked only if arrows are shown
        arrows = compound != null && compound.getArrows() != null && compound.getArrows().getActive();
        info.addSection("Datasets");
        for (int i = 0; i < mesh.getGroupCount(); i++) {
            group = mesh.getGroup(i);
            info.addDataset(
                group.getName(), groupText(group), i == mesh.getScalarGroup(), arrows && i == mesh.getVectorGroup()
            );
        }

        if (mesh.getMetadataCount() > 0) {
            info.addSection("Metadata");
            for (int i = 0; i < mesh.getMetadataCount(); i++)
                info.add(mesh.getMetadataKey(i), mesh.getMetadataValue(i));
        }
    }

    private static String groupText(TGIS_MDALDatasetGroup _group) {
        String res;

        res = _group.getIsScalar() ? "scalar" : "vector";
        switch (_group.getLocation()) {
            case TGIS_MDALDataLocation.Vertices:
                res += " on vertices";
                break;
            case TGIS_MDALDataLocation.Faces:
                res += " on faces";
                break;
            case TGIS_MDALDataLocation.Volumes:
                res += " on volumes";
                break;
            case TGIS_MDALDataLocation.Edges:
                res += " on edges";
                break;
        }
        if (_group.getDatasetCount() > 1)
            res += ", " + _group.getDatasetCount() + " steps";
        return res;
    }

    private static String number(double _value) {
        return String.format(Locale.US, "%.4f", _value);
    }

    /**
     * Tells what the selected tool does.
     */
    private void showHint() {
        String txt;

        if (layer == null)
            txt = "Open a file: double click it in the tree, drop it here, or press Open.";
        else if (isMeshTool() && mesh == null)
            txt = "This tool needs a mesh, and a grid of a raster has none. Use Identify.";
        else if (btnDrag.isSelected())
            txt = "Drag: hold the left mouse button and move the map.";
        else if (btnZoom.isSelected())
            txt = "Zoom: hold the left mouse button and draw a rectangle.";
        else if (btnIdentify.isSelected())
            txt = "Identify: click the map to read values at this point.";
        else if (btnSeries.isSelected())
            txt = "Time series: click the map to see values of this point in time.";
        else if (profileStart == null)
            txt = "Profile, click 1 of 2: click the start of the line.";
        else
            txt = "Profile, click 2 of 2: click the end of the line.";
        lblHint.setText(txt);
    }

    private boolean isMeshTool() {
        return btnProfile.isSelected() || btnSeries.isSelected();
    }

    private void refreshMap() {
        GIS.InvalidateWholeMap();
        // captions in the legend have names of datasets
        GIS_Legend.repaint();
    }

    // -------------------------------------------------------------------------
    // datasets, time
    // -------------------------------------------------------------------------

    private void cmbGroupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbGroupActionPerformed
        if (updating || cmbGroup.getSelectedIndex() < 0) return;

        mesh.setScalarGroup(scalarGroups.get(cmbGroup.getSelectedIndex()));
        refreshMap();
        showInfo();
    }//GEN-LAST:event_cmbGroupActionPerformed

    private void cmbVectorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbVectorActionPerformed
        if (updating || cmbVector.getSelectedIndex() < 0) return;

        mesh.setVectorGroup(vectorGroups.get(cmbVector.getSelectedIndex()));
        refreshMap();
        showInfo();
        showVectors();
    }//GEN-LAST:event_cmbVectorActionPerformed

    private void cmbRampActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbRampActionPerformed
        if (updating || grid == null) return;

        grid.getParams().getPixel().setColorRamp(
            TGIS_Utils.getGisColorRampList().ByName(cmbRamp.getSelectedItem().toString())
        );
        grid.getParams().getPixel().getAltitudeMapZones().Clear();
        chart.setColors(rampColors());
        refreshMap();
    }//GEN-LAST:event_cmbRampActionPerformed

    private void edtLevelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_edtLevelActionPerformed
        try {
            mesh.setVerticalLevel(Integer.parseInt(edtLevel.getText().trim()));
            refreshMap();
        }
        catch (NumberFormatException ex) {
            showError("Not a number: " + edtLevel.getText());
        }
    }//GEN-LAST:event_edtLevelActionPerformed

    private void edtNoDataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_edtNoDataActionPerformed
        double val;

        try {
            val = Double.parseDouble(edtNoData.getText().trim());
        }
        catch (NumberFormatException ex) {
            showError("Not a number: " + edtNoData.getText());
            return;
        }

        // parameters of the grid are saved in a project
        if (grid != null)
            grid.getParams().getPixel().setGridNoValue(val);
        mesh.setNoDataValue(val);
        refreshMap();
        showInfo();
    }//GEN-LAST:event_edtNoDataActionPerformed

    private void layerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_layerActionPerformed
        if (compound == null) return;

        if (compound.getGrid() != null)
            compound.getGrid().setActive(chkGrid.isSelected());
        if (compound.getMesh() != null)
            compound.getMesh().setActive(chkMesh.isSelected());
        if (compound.getArrows() != null)
            compound.getArrows().setActive(chkArrows.isSelected());
        if (compound.getEdges() != null)
            compound.getEdges().setActive(chkEdges.isSelected());
        refreshMap();
        showInfo();
    }//GEN-LAST:event_layerActionPerformed

    private void trkTimeStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_trkTimeStateChanged
        if (updating || mesh == null) return;

        mesh.setTimeIndex(trkTime.getValue());
        showTime();
        if (chart.isMarked())
            chart.setMarked(mesh.getTimeIndex());
        refreshMap();
    }//GEN-LAST:event_trkTimeStateChanged

    private void nextTime() {
        trkTime.setValue(trkTime.getValue() < trkTime.getMaximum() ? trkTime.getValue() + 1 : 0);
    }

    private void setPlaying(boolean _on) {
        if (_on)
            tmrPlay.start();
        else
            tmrPlay.stop();
        btnPlay.setText(_on ? "Stop" : "Play");
    }

    private void btnPlayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPlayActionPerformed
        setPlaying(!tmrPlay.isRunning());
    }//GEN-LAST:event_btnPlayActionPerformed

    private void btnPaletteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPaletteActionPerformed
        File file;

        file = selectFile(new File(layer.getPath()).getParentFile(), "Palettes of SMS", "Palettes of SMS", "pal");
        if (file == null) return;

        try {
            palettes.read(file);
        }
        catch (IOException ex) {
            showError(ex.toString());
        }

        cmbPalette.removeAllItems();
        for (int i = 0; i < palettes.getCount(); i++)
            cmbPalette.addItem(palettes.getName(i));
        cmbPalette.setEnabled(palettes.getCount() > 0);
    }//GEN-LAST:event_btnPaletteActionPerformed

    private void cmbPaletteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPaletteActionPerformed
        if (grid == null || cmbPalette.getSelectedIndex() < 0) return;

        palettes.apply(cmbPalette.getSelectedIndex(), grid);
        refreshMap();
    }//GEN-LAST:event_cmbPaletteActionPerformed

    // -------------------------------------------------------------------------
    // arrows, traces
    // -------------------------------------------------------------------------

    private TGIS_LayerMDALVector arrowsLayer() {
        if (compound != null)
            return compound.getArrows();
        if (layer instanceof TGIS_LayerMDALVector
            && ((TGIS_LayerMDALVector) layer).getElement() == TGIS_MDALElement.Arrows)
            return (TGIS_LayerMDALVector) layer;
        return null;
    }

    private void arrowStyleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_arrowStyleActionPerformed
        TGIS_LayerMDALVector arrows;

        arrows = arrowsLayer();
        if (updating || arrows == null) return;

        arrows.setArrowSpacing(cmbSpacing.getSelectedIndex());
        arrows.setArrowScale(ARROW_SCALES[cmbArrowScale.getSelectedIndex()]);
        arrows.setArrowHead(
            cmbArrowHead.getSelectedIndex() == 1 ? TGIS_MDALArrowHead.Closed : TGIS_MDALArrowHead.Open
        );
        arrows.setArrowHeadLength(HEAD_SIZES[cmbHeadLength.getSelectedIndex()]);
        arrows.setArrowHeadWidth(HEAD_SIZES[cmbHeadWidth.getSelectedIndex()]);
        // the first item is one color
        arrows.setArrowColorRamp(
            cmbArrowColors.getSelectedIndex() == 0 ? "" : cmbArrowColors.getSelectedItem().toString()
        );
        arrows.setActive(true);

        showLayers();
        showInfo();
        refreshMap();
    }//GEN-LAST:event_arrowStyleActionPerformed

    private void chkTracesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkTracesActionPerformed
        if (!chkTraces.isSelected()) {
            stopTraces();
            return;
        }

        // the layer is drawn over the map and moves by its own timer
        traces = new TGIS_LayerMDALFlow();
        traces.setName(TRACES_NAME);
        traces.setCaption("Traces");
        traces.setMesh(compound);
        applyTraces();
        GIS.Add(traces);
        GIS.InvalidateTopmost();
    }//GEN-LAST:event_chkTracesActionPerformed

    private void tracesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tracesActionPerformed
        if (traces != null)
            applyTraces();
    }//GEN-LAST:event_tracesActionPerformed

    private void applyTraces() {
        traces.setSpeed(TRACE_SPEEDS[cmbTraceSpeed.getSelectedIndex()]);
        traces.setInterval(FRAME_TIMES[cmbFrameTime.getSelectedIndex()]);
        traces.setFade(TRAILS[cmbTrail.getSelectedIndex()]);

        // the first two items are single colors
        switch (cmbTraceColors.getSelectedIndex()) {
            case 0:
                traces.setColorRamp("");
                traces.setColor(TGIS_Color.getWhite());
                break;
            case 1:
                traces.setColorRamp("");
                traces.setColor(TGIS_Color.FromRGB((byte) 20, (byte) 20, (byte) 20));
                break;
            default:
                traces.setColorRamp(cmbTraceColors.getSelectedItem().toString());
                break;
        }
    }

    private void stopTraces() {
        chkTraces.setSelected(false);
        if (traces == null) return;

        GIS.Delete(TRACES_NAME);
        traces = null;
        GIS.InvalidateWholeMap();
    }

    // -------------------------------------------------------------------------
    // results
    // -------------------------------------------------------------------------

    /**
     * Adds a dataset computed from two others.
     */
    private void btnComputeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnComputeActionPerformed
        int group;

        if (cmbGroup.getSelectedIndex() < 0 || cmbSecond.getSelectedIndex() < 0) return;

        try {
            // items of the list are in the order of TGIS_MDALOperation
            group = compound.AddComputedGroup(
                cmbOperation.getSelectedIndex(), scalarGroups.get(cmbGroup.getSelectedIndex()),
                secondGroups.get(cmbSecond.getSelectedIndex()), ""
            );
            mesh.setScalarGroup(group);
        }
        catch (Exception ex) {
            showError("Both groups must have values on the same elements.\n" + ex);
            return;
        }
        updateControls();
        refreshMap();
    }//GEN-LAST:event_btnComputeActionPerformed

    private void btnContoursActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnContoursActionPerformed
        TGIS_LayerVector      lv;
        TGIS_ContourGenerator generator;
        double                range;

        range = grid.getMaxHeight() - grid.getMinHeight();
        if (!(range > 0)) return;

        contours++;
        lv = new TGIS_LayerVector();
        lv.setName("contours " + contours);
        lv.setCS(layer.getCS());
        lv.Open();
        lv.AddField("value", TGIS_FieldType.Float, 14, 4);
        lv.getParams().getLine().setColor(TGIS_Color.getBlack());
        lv.getParams().getLabels().setField("value");
        lv.getParams().getLabels().setAlignment(TGIS_LabelAlignment.Follow);

        generator = new TGIS_ContourGenerator();
        try {
            generator.setContourInterval(ChartPanel.niceStep(range, CONTOUR_STEPS));
            generator.Generate(grid, lv, "value");
        }
        finally {
            generator.Dispose();
        }

        GIS.Add(lv);
        refreshMap();
        lblMessage.setText("Contours: " + lv.GetLastUid());
    }//GEN-LAST:event_btnContoursActionPerformed

    /**
     * Lines of the mesh which can be exported.
     */
    private TGIS_LayerVector meshLayer() {
        if (compound != null)
            return compound.getMesh() != null ? compound.getMesh() : compound.getEdges();
        return layer instanceof TGIS_LayerVector ? (TGIS_LayerVector) layer : null;
    }

    private void btnExportGridActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportGridActionPerformed
        File          file;
        TGIS_LayerGRD lg;

        file = selectSaveFile("Grid", "grd");
        if (file == null) return;

        lg = new TGIS_LayerGRD();
        try {
            lg.setPath(file.getPath());
            lg.ImportLayer(grid, grid.getExtent());
            lblMessage.setText("Saved: " + file.getName());
        }
        catch (Exception ex) {
            showError(ex.toString());
        }
        finally {
            lg.Dispose();
        }
    }//GEN-LAST:event_btnExportGridActionPerformed

    private void btnExportVectorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportVectorActionPerformed
        File          file;
        TGIS_LayerSHP shp;

        file = selectSaveFile("Shapefile", "shp");
        if (file == null) return;

        shp = new TGIS_LayerSHP();
        try {
            shp.setPath(file.getPath());
            shp.ImportLayer(meshLayer(), meshLayer().getExtent(), TGIS_ShapeType.Unknown, "", false);
            lblMessage.setText("Saved: " + file.getName());
        }
        catch (Exception ex) {
            showError(ex.toString());
        }
        finally {
            shp.Dispose();
        }
    }//GEN-LAST:event_btnExportVectorActionPerformed

    /**
     * Saves an image of the map for each time step.
     */
    private void btnFramesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFramesActionPerformed
        VarParameter<TGIS_Bitmap> bmp;
        File                      folder;

        setPlaying(false);
        folder = new File(outFolder, "frames");
        folder.mkdirs();
        try {
            for (int i = 0; i < mesh.getTimeCount(); i++) {
                trkTime.setValue(i);
                bmp = new VarParameter<>(null);
                GIS.PrintBmp(bmp);
                bmp.Value.SaveToFile(new File(folder, String.format("frame_%04d.png", i + 1)).getPath());
            }
            lblMessage.setText(mesh.getTimeCount() + " images in " + folder);
        }
        catch (Exception ex) {
            showError(ex.toString());
        }
    }//GEN-LAST:event_btnFramesActionPerformed

    // -------------------------------------------------------------------------
    // map
    // -------------------------------------------------------------------------

    private void btnFullExtentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFullExtentActionPerformed
        GIS.FullExtent();
    }//GEN-LAST:event_btnFullExtentActionPerformed

    private void toolActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_toolActionPerformed
        profileStart = null;
        if (btnDrag.isSelected())
            GIS.setMode(TGIS_ViewerMode.Drag);
        else if (btnZoom.isSelected())
            GIS.setMode(TGIS_ViewerMode.Zoom);
        else
            GIS.setMode(TGIS_ViewerMode.UserDefined);
        showHint();
        // values of a point are shown until another tool is selected
        if (!btnIdentify.isSelected())
            showInfo();
    }//GEN-LAST:event_toolActionPerformed

    private void GISMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_GISMouseReleased
        TGIS_Point ptg;

        if (layer == null || (isMeshTool() && mesh == null)) return;

        ptg = GIS.ScreenToMap(new TPoint(evt.getX(), evt.getY()));
        if (btnIdentify.isSelected())
            identify(ptg);
        else if (btnSeries.isSelected())
            showSeries(ptg);
        else if (btnProfile.isSelected()) {
            if (profileStart == null)
                profileStart = ptg;
            else {
                showProfile(profileStart, ptg);
                profileStart = null;
            }
        }
        showHint();
    }//GEN-LAST:event_GISMouseReleased

    private void GISMouseMoved(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_GISMouseMoved
        TGIS_Point ptg;

        if (GIS.getIsEmpty()) {
            lblCoordinates.setText(" ");
            return;
        }

        // degrees need more digits than meters
        ptg = GIS.ScreenToMap(new TPoint(evt.getX(), evt.getY()));
        lblCoordinates.setText(String.format(
            Locale.US, GIS.getCS() instanceof TGIS_CSGeographicCoordinateSystem ? "X %.6f  Y %.6f" : "X %.3f  Y %.3f",
            ptg.X, ptg.Y
        ));
    }//GEN-LAST:event_GISMouseMoved

    private void GISMouseWheelMoved(java.awt.event.MouseWheelEvent evt) {//GEN-FIRST:event_GISMouseWheelMoved
        if (GIS.getIsEmpty()) return;

        if (evt.getWheelRotation() < 0)
            GIS.ZoomBy(8.0 / 9, evt.getX(), evt.getY());
        else
            GIS.ZoomBy(9.0 / 8, evt.getX(), evt.getY());
    }//GEN-LAST:event_GISMouseWheelMoved

    /**
     * Shows values of all datasets at a point of the map.
     */
    private void identify(TGIS_Point _ptg) {
        TGIS_Point           ptg;
        VarParameter<Double> val;

        // coordinates of the map can be different than of the mesh
        ptg = layer.Unproject(_ptg);
        info.clear();
        info.addSection("Point");
        info.add("X", number(ptg.X));
        info.add("Y", number(ptg.Y));
        if (mesh != null)
            info.add("Time", timeText());

        info.addSection("Values");
        if (mesh == null) {
            identifyRaster(_ptg);
            return;
        }
        for (int i = 0; i < mesh.getGroupCount(); i++) {
            if (!mesh.IsGridGroup(i)) continue;

            val = new VarParameter<>(0.0);
            info.addDataset(
                mesh.getGroup(i).getName(),
                mesh.ValueAt(i, ptg.X, ptg.Y, val) ? number(val.Value) : "no value",
                i == mesh.getScalarGroup(), false
            );
        }
    }

    private void identifyRaster(TGIS_Point _ptg) {
        TGIS_LayerPixel          pixel;
        VarParameter<TGIS_Color> color;
        VarParameter<double[]>   vals;
        VarParameter<Boolean>    transparent;
        int                      band;
        String                   txt;

        if (!(layer instanceof TGIS_LayerPixel)) return;

        pixel = (TGIS_LayerPixel) layer;
        band = Math.max(pixel.getParams().getPixel().getGridBand(), 1);
        color = new VarParameter<>(TGIS_Color.getNone());
        vals = new VarParameter<>(new double[0]);
        transparent = new VarParameter<>(false);

        txt = "no value";
        if (pixel.Locate(_ptg, color, vals, transparent) && !transparent.Value && band <= vals.Value.length)
            txt = number(vals.Value[band - 1]);
        info.addDataset(layer.getCaption(), txt, true, false);
    }

    // -------------------------------------------------------------------------
    // charts
    // -------------------------------------------------------------------------

    private static String pointText(TGIS_Point _ptg) {
        return String.format(Locale.US, "%.3f, %.3f", _ptg.X, _ptg.Y);
    }

    /**
     * Name of a dataset with units from its metadata.
     */
    private static String groupAxis(TGIS_MDALDatasetGroup _group) {
        for (int i = 0; i < _group.getMetadataCount(); i++) {
            if ("units".equalsIgnoreCase(_group.getMetadataKey(i)) && !_group.getMetadataValue(i).isEmpty())
                return _group.getName() + " [" + _group.getMetadataValue(i) + "]";
        }
        return _group.getName();
    }

    private String mapUnits() {
        if (layer.getCS() instanceof TGIS_CSProjectedCoordinateSystem)
            return ((TGIS_CSProjectedCoordinateSystem) layer.getCS()).getUnits().getSymbol();
        else if (layer.getCS() instanceof TGIS_CSGeographicCoordinateSystem)
            return "degrees";
        else
            return "map units";
    }

    /**
     * Colors of the selected ramp, for the chart.
     */
    private Color[] rampColors() {
        TGIS_ColorMap[] map;
        TGIS_Color      color;
        Color[]         res;
        double          index;
        int             k;

        map = TGIS_Utils.getGisColorRampList().ByName(cmbRamp.getSelectedItem().toString())
            .RealizeColorMap(TGIS_ColorMapMode.Continuous, 0, false);
        res = new Color[CHART_COLORS];
        k = 0;
        for (int i = 0; i < CHART_COLORS; i++) {
            index = map[map.length - 1].Index * i / (CHART_COLORS - 1);
            while (k < map.length - 1 && map[k].Index < index)
                k++;
            color = map[k].RGB;
            res[i] = new Color(color.getR() & 0xFF, color.getG() & 0xFF, color.getB() & 0xFF);
        }
        return res;
    }

    /**
     * Shows values along a line.
     */
    private void showProfile(TGIS_Point _a, TGIS_Point _b) {
        TGIS_MDALDatasetGroup group;
        TGIS_Point            a;
        TGIS_Point            b;
        double[]              positions;
        double[]              values;
        double                len;

        if (mesh.getScalarGroup() < 0) return;

        a = layer.Unproject(_a);
        b = layer.Unproject(_b);
        len = Math.sqrt((b.X - a.X) * (b.X - a.X) + (b.Y - a.Y) * (b.Y - a.Y));
        group = mesh.getGroup(mesh.getScalarGroup());

        values = mesh.Profile(new double[] {a.X, b.X}, new double[] {a.Y, b.Y}, PROFILE_SAMPLES);
        if (values == null)
            values = new double[0];
        positions = new double[values.length];
        for (int i = 0; i < positions.length; i++)
            positions[i] = len * i / Math.max(positions.length - 1, 1);

        chart.setData(
            "Profile of " + group.getName(), "from " + pointText(a) + " to " + pointText(b), positions, values
        );
        chart.setAxes("Distance [" + mapUnits() + "]", groupAxis(group), null);
        chart.setColors(rampColors());
    }

    /**
     * Shows values of a point in time.
     */
    private void showSeries(TGIS_Point _ptg) {
        TGIS_MDALDatasetGroup group;
        TGIS_Point            ptg;
        double[]              positions;
        double[]              values;
        boolean               steps;
        boolean               dates;

        if (mesh.getScalarGroup() < 0) return;

        ptg = layer.Unproject(_ptg);
        group = mesh.getGroup(mesh.getScalarGroup());
        values = mesh.TimeSeries(mesh.getScalarGroup(), ptg.X, ptg.Y);
        if (values == null)
            values = new double[0];

        // the time of steps is not known if the group has other steps than the mesh
        steps = values.length != mesh.getTimeCount();
        dates = !steps && mesh.getHasReferenceTime();
        positions = new double[values.length];
        for (int i = 0; i < positions.length; i++) {
            if (steps)
                positions[i] = i + 1;
            else if (dates)
                positions[i] = stepDate(i).getTimeInMillis() / ChartPanel.DAY;
            else
                positions[i] = mesh.getTime(i);
        }

        chart.setData("Time series of " + group.getName(), "at " + pointText(ptg), positions, values);
        chart.setAxes(
            steps ? "Time step" : dates ? "Time from " + dateText(mesh.getTimeDate(0)) : "Time [h]",
            groupAxis(group), dates ? mesh.getTimeDate(0).getTimeZone() : null
        );
        chart.setColors(rampColors());
        if (!steps)
            chart.setMarked(mesh.getTimeIndex());
    }

    public static void main(String args[]) {
        // must be before any Swing code, see MeshLibrary
        MeshLibrary.load();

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
            java.util.logging.Logger.getLogger(MeshViewerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MeshViewerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MeshViewerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MeshViewerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MeshViewerUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private tatukgis.jdk.TGIS_ControlLegend GIS_Legend;
    private javax.swing.JButton btnAttach;
    private javax.swing.JButton btnCompute;
    private javax.swing.JButton btnContours;
    private javax.swing.JToggleButton btnDrag;
    private javax.swing.JButton btnExportGrid;
    private javax.swing.JButton btnExportVector;
    private javax.swing.JButton btnFrames;
    private javax.swing.JButton btnFullExtent;
    private javax.swing.JToggleButton btnIdentify;
    private javax.swing.JButton btnOpen;
    private javax.swing.JButton btnOpenProject;
    private javax.swing.JButton btnPalette;
    private javax.swing.JButton btnPlay;
    private javax.swing.JToggleButton btnProfile;
    private javax.swing.JButton btnSaveProject;
    private javax.swing.JToggleButton btnSeries;
    private javax.swing.JToggleButton btnZoom;
    private javax.swing.JCheckBox chkArrows;
    private javax.swing.JCheckBox chkEdges;
    private javax.swing.JCheckBox chkGrid;
    private javax.swing.JCheckBox chkMesh;
    private javax.swing.JCheckBox chkTraces;
    private javax.swing.JComboBox<String> cmbArrowColors;
    private javax.swing.JComboBox<String> cmbArrowHead;
    private javax.swing.JComboBox<String> cmbArrowScale;
    private javax.swing.JComboBox<String> cmbFrameTime;
    private javax.swing.JComboBox<String> cmbGroup;
    private javax.swing.JComboBox<String> cmbHeadLength;
    private javax.swing.JComboBox<String> cmbHeadWidth;
    private javax.swing.JComboBox<String> cmbOperation;
    private javax.swing.JComboBox<String> cmbPalette;
    private javax.swing.JComboBox<String> cmbRamp;
    private javax.swing.JComboBox<String> cmbSecond;
    private javax.swing.JComboBox<String> cmbSpacing;
    private javax.swing.JComboBox<String> cmbTraceColors;
    private javax.swing.JComboBox<String> cmbTraceSpeed;
    private javax.swing.JComboBox<String> cmbTrail;
    private javax.swing.JComboBox<String> cmbVector;
    private javax.swing.JTextField edtLevel;
    private javax.swing.JTextField edtNoData;
    private javax.swing.JPanel grpArrows;
    private javax.swing.JPanel grpCompute;
    private javax.swing.JPanel grpExport;
    private javax.swing.JPanel grpLayers;
    private javax.swing.JPanel grpShown;
    private javax.swing.ButtonGroup grpTools;
    private javax.swing.JPanel grpTraces;
    private javax.swing.JPanel grpValues;
    private javax.swing.JLabel lblArrowColors;
    private javax.swing.JLabel lblArrowHead;
    private javax.swing.JLabel lblArrowScale;
    private javax.swing.JLabel lblCoordinates;
    private javax.swing.JLabel lblFrameTime;
    private javax.swing.JLabel lblGroup;
    private javax.swing.JLabel lblHeadLength;
    private javax.swing.JLabel lblHeadWidth;
    private javax.swing.JLabel lblHint;
    private javax.swing.JLabel lblLevel;
    private javax.swing.JLabel lblLibrary;
    private javax.swing.JLabel lblMessage;
    private javax.swing.JLabel lblNoData;
    private javax.swing.JLabel lblOpenPalette;
    private javax.swing.JLabel lblPalette;
    private javax.swing.JLabel lblProjection;
    private javax.swing.JLabel lblRamp;
    private javax.swing.JLabel lblSecond;
    private javax.swing.JLabel lblSpacing;
    private javax.swing.JLabel lblTime;
    private javax.swing.JLabel lblTraceColors;
    private javax.swing.JLabel lblTraceSpeed;
    private javax.swing.JLabel lblTraces;
    private javax.swing.JLabel lblTrail;
    private javax.swing.JLabel lblVector;
    private javax.swing.JPanel pnlChart;
    private javax.swing.JPanel pnlMap;
    private javax.swing.JPanel pnlStatus;
    private javax.swing.JPanel pnlTime;
    private javax.swing.JPanel pnlTools;
    private javax.swing.JPanel pnlToolsTop;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JPanel pnlValues;
    private javax.swing.JPanel pnlValuesTop;
    private javax.swing.JPanel pnlVectors;
    private javax.swing.JPanel pnlVectorsTop;
    private javax.swing.JScrollPane scrFiles;
    private javax.swing.JScrollPane scrInfo;
    private javax.swing.JToolBar.Separator sepProject;
    private javax.swing.JToolBar.Separator sepTools;
    private javax.swing.JSplitPane splCenter;
    private javax.swing.JSplitPane splLeft;
    private javax.swing.JSplitPane splLegend;
    private javax.swing.JTabbedPane tabSettings;
    private javax.swing.JTable tblInfo;
    private javax.swing.JToolBar tlbMain;
    private javax.swing.JTree treFiles;
    private javax.swing.JSlider trkTime;
    // End of variables declaration//GEN-END:variables
}
