/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * SQLLayerAdvanced sample - tracing SQL layers, projects and styles stored in
 * a database (Java Swing).
 *
 * The sample uses a SQLite database in the folder of temporary files. The
 * sqlite-jdbc driver is in the driver folder of the SQLLayer sample.
 *
 * What the sample shows:
 *   - Building an empty SQL layer, see btnBuildActionPerformed
 *   - Tracing executed SQL queries, see btnAttachActionPerformed
 *   - Reading the log of changes of shapes, see btnLogActionPerformed
 *   - Importing all layers of a project into one database, see
 *     btnImportActionPerformed
 *   - Keeping a project and styles of layers inside the database, and opening
 *     them, see the methods in the section "embedded projects"
 *
 * Key TatukGIS classes and methods used:
 *   TGIS_LayerSqlJdbc                    - SQL layer read by JDBC
 *   setSQLExecuteEvent, GetLogs          - executed queries, changed shapes
 *   CreateProjectTable, WriteProject,
 *   GetAvailableProjects, GetProject     - projects in the database
 *   CreateStyleTable, WriteStyle,
 *   GetAvailableStyles, ReadStyle        - styles in the database
 *   OpenEx                               - opens a project which is not a file
 * =============================================================================
 */
package sqllayeradvanced;

import java.awt.Cursor;
import java.awt.Toolkit;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JOptionPane;
import tatukgis.jdk.TGIS_Config;
import tatukgis.jdk.TGIS_ConfigFactory;
import tatukgis.jdk.TGIS_DimensionType;
import tatukgis.jdk.TGIS_Layer;
import tatukgis.jdk.TGIS_LayerSqlJdbc;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_Shape;
import tatukgis.jdk.TGIS_ShapeType;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerMode;
import tatukgis.rtl.TGetStrProc;
import tatukgis.rtl.TStringList;
import tatukgis.rtl.TStrings;

/**
 * Main frame of the SQLLayerAdvanced sample.
 */
public class SQLLayerAdvancedUI extends javax.swing.JFrame {

    private static final String LAYER_NAME   = "GISTEST";
    private static final String PROJECT_NAME = "POLAND";
    private static final String DATABASE     = "gistest.sqlite";

    // layers with the same pool id use one connection
    private static final String POOL_ID = "SQLLayerAdvanced";

    // token replaced by the folder of the database when a project is open
    private static final String TOKEN_PATH = "<#PATH#>";

    private final File folder = new File(System.getProperty("java.io.tmpdir"));

    // vector layers of the sample project, set when the project is open
    private final List<TGIS_LayerVector> projectLayers = new ArrayList<>();

    private TGIS_LayerSqlJdbc database;

    public SQLLayerAdvancedUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tlbMain = new javax.swing.JToolBar();
        btnFullExtent = new javax.swing.JButton();
        btnZoom = new javax.swing.JButton();
        btnDrag = new javax.swing.JButton();
        pnlLeft = new javax.swing.JPanel();
        pnlSteps = new javax.swing.JPanel();
        grpLayer = new javax.swing.JPanel();
        btnBuild = new javax.swing.JButton();
        btnAttach = new javax.swing.JButton();
        btnLog = new javax.swing.JButton();
        grpProjects = new javax.swing.JPanel();
        btnOpen = new javax.swing.JButton();
        btnImport = new javax.swing.JButton();
        btnWriteProject = new javax.swing.JButton();
        btnWriteStyles = new javax.swing.JButton();
        btnGetProjects = new javax.swing.JButton();
        pnlProjects = new javax.swing.JPanel();
        cmbProjects = new javax.swing.JComboBox<>();
        btnOpenProject = new javax.swing.JButton();
        btnGetStyles = new javax.swing.JButton();
        pnlStyles = new javax.swing.JPanel();
        cmbStyles = new javax.swing.JComboBox<>();
        btnApplyStyle = new javax.swing.JButton();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();
        GIS_Legend = new tatukgis.jdk.TGIS_ControlLegend();
        scrLog = new javax.swing.JScrollPane();
        memLog = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("SQLLayerAdvanced - TatukGIS DK.Java Swing Sample");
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

        pnlLeft.setPreferredSize(new java.awt.Dimension(240, 460));
        pnlLeft.setLayout(new java.awt.BorderLayout(0, 0));

        pnlSteps.setLayout(new javax.swing.BoxLayout(pnlSteps, javax.swing.BoxLayout.Y_AXIS));

        grpLayer.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Layer"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpLayer.setLayout(new java.awt.GridLayout(0, 1, 0, 6));

        btnBuild.setText("Build empty layer");
        btnBuild.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuildActionPerformed(evt);
            }
        });
        grpLayer.add(btnBuild);

        btnAttach.setText("Attach trace event");
        btnAttach.setToolTipText("Shows SQL queries when they are executed");
        btnAttach.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAttachActionPerformed(evt);
            }
        });
        grpLayer.add(btnAttach);

        btnLog.setText("Log changes");
        btnLog.setToolTipText("Adds shapes and shows the log of changes");
        btnLog.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogActionPerformed(evt);
            }
        });
        grpLayer.add(btnLog);

        pnlSteps.add(grpLayer);

        grpProjects.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Embedded projects"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpProjects.setLayout(new java.awt.GridLayout(0, 1, 0, 6));

        btnOpen.setText("1. Open sample project");
        btnOpen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOpenActionPerformed(evt);
            }
        });
        grpProjects.add(btnOpen);

        btnImport.setText("2. Import layers");
        btnImport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnImportActionPerformed(evt);
            }
        });
        grpProjects.add(btnImport);

        btnWriteProject.setText("3. Write project configuration");
        btnWriteProject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnWriteProjectActionPerformed(evt);
            }
        });
        grpProjects.add(btnWriteProject);

        btnWriteStyles.setText("4. Write styles configuration");
        btnWriteStyles.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnWriteStylesActionPerformed(evt);
            }
        });
        grpProjects.add(btnWriteStyles);

        btnGetProjects.setText("5. Get available projects");
        btnGetProjects.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGetProjectsActionPerformed(evt);
            }
        });
        grpProjects.add(btnGetProjects);

        pnlProjects.setLayout(new java.awt.BorderLayout(6, 0));
        pnlProjects.add(cmbProjects, java.awt.BorderLayout.CENTER);

        btnOpenProject.setText("Open");
        btnOpenProject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOpenProjectActionPerformed(evt);
            }
        });
        pnlProjects.add(btnOpenProject, java.awt.BorderLayout.EAST);

        grpProjects.add(pnlProjects);

        btnGetStyles.setText("6. Get available styles");
        btnGetStyles.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGetStylesActionPerformed(evt);
            }
        });
        grpProjects.add(btnGetStyles);

        pnlStyles.setLayout(new java.awt.BorderLayout(6, 0));
        pnlStyles.add(cmbStyles, java.awt.BorderLayout.CENTER);

        btnApplyStyle.setText("Apply");
        btnApplyStyle.setToolTipText("Applies the style to the layer active in the legend");
        btnApplyStyle.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnApplyStyleActionPerformed(evt);
            }
        });
        pnlStyles.add(btnApplyStyle, java.awt.BorderLayout.EAST);

        grpProjects.add(pnlStyles);

        pnlSteps.add(grpProjects);

        pnlLeft.add(pnlSteps, java.awt.BorderLayout.NORTH);

        getContentPane().add(pnlLeft, java.awt.BorderLayout.WEST);

        GIS.setPreferredSize(new java.awt.Dimension(560, 460));
        getContentPane().add(GIS, java.awt.BorderLayout.CENTER);

        GIS_Legend.setPreferredSize(new java.awt.Dimension(170, 460));
        GIS_Legend.setGIS_Viewer(GIS);
        getContentPane().add(GIS_Legend, java.awt.BorderLayout.EAST);

        memLog.setEditable(false);
        memLog.setRows(8);
        scrLog.setViewportView(memLog);

        getContentPane().add(scrLog, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        log("Database: " + new File(folder, DATABASE).getPath());

        // all functions need the test table
        if (!new File(folder, DATABASE).exists())
            btnBuildActionPerformed(null);
    }//GEN-LAST:event_formWindowOpened

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        closeDatabase();
    }//GEN-LAST:event_formWindowClosing

    private void btnFullExtentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFullExtentActionPerformed
        GIS.FullExtent();
    }//GEN-LAST:event_btnFullExtentActionPerformed

    private void btnZoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnZoomActionPerformed
        GIS.setMode(TGIS_ViewerMode.Zoom);
    }//GEN-LAST:event_btnZoomActionPerformed

    private void btnDragActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDragActionPerformed
        GIS.setMode(TGIS_ViewerMode.Drag);
    }//GEN-LAST:event_btnDragActionPerformed

    private void log(String _text) {
        memLog.append(_text + "\n");
        memLog.setCaretPosition(memLog.getDocument().getLength());
    }

    private void showError(Exception _ex) {
        JOptionPane.showMessageDialog(this, _ex.getMessage(), getTitle(), JOptionPane.ERROR_MESSAGE);
    }

    // -------------------------------------------------------------------------
    // connection
    // -------------------------------------------------------------------------

    /**
     * Address of the folder for the driver; "//" marks a full path which has
     * to be used without any changes.
     */
    private String folderUrl() {
        String res;

        res = folder.getPath().replace('\\', '/');
        return "//" + (res.endsWith("/") ? res : res + "/");
    }

    /**
     * Description of a SQL layer, used instead of the path of a .ttkls file.
     *
     * @param _table  name of the layer in the database
     * @param _folder address of the folder with the database
     * @param _params additional lines or empty
     */
    private static String connection(String _table, String _folder, String _params) {
        return "[TatukGIS Layer]\\n"
            + "Storage=Native\\n"
            + "Dialect=SQLITE\\n"
            + "Layer=" + _table + "\\n"
            + "JDBC=jdbc:sqlite:" + _folder + DATABASE + "\\n"
            + "Driver=org.sqlite.JDBC\\n"
            + _params
            + ".ttkls";
    }

    /**
     * Makes a layer for a table; the layer is not open.
     */
    private TGIS_LayerSqlJdbc newLayer(String _table, String _params) {
        TGIS_LayerSqlJdbc layer;

        layer = new TGIS_LayerSqlJdbc();
        layer.setName(_table);
        layer.setPath(connection(_table, folderUrl(), _params));
        layer.setConnectionPoolId(POOL_ID);
        return layer;
    }

    /**
     * Opens a layer used for logs, projects and styles. These functions close
     * the connection of the layer, so it is a new layer for each operation, not
     * the one shown in the viewer.
     */
    private TGIS_LayerSqlJdbc openDatabase() {
        closeDatabase();

        database = newLayer(LAYER_NAME, "Logging=True\\n");
        database.setConnectionPoolId("");
        database.Open();
        return database;
    }

    private void closeDatabase() {
        if (database != null)
            database.Dispose();
        database = null;
    }

    /**
     * Builds an empty test table; an existing table is replaced.
     */
    private TGIS_LayerSqlJdbc buildTestLayer(String _params) {
        TGIS_LayerSqlJdbc layer;

        layer = newLayer(LAYER_NAME, _params);
        layer.SetCSByEPSG(4326);
        layer.Build(
            layer.getPath(), TGIS_Utils.GisExtent(14, 49, 24, 55), TGIS_ShapeType.Point, TGIS_DimensionType.XY
        );
        GIS.Add(layer);
        return layer;
    }

    // -------------------------------------------------------------------------
    // layer
    // -------------------------------------------------------------------------

    private void btnBuildActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuildActionPerformed
        GIS.Close();
        try {
            buildTestLayer("");
            log("Empty layer " + LAYER_NAME + " is ready");
        }
        catch (Exception ex) {
            showError(ex);
        }
        GIS.FullExtent();
    }//GEN-LAST:event_btnBuildActionPerformed

    /**
     * Opens the layer with an event which receives all executed queries.
     */
    private void btnAttachActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAttachActionPerformed
        TGIS_LayerSqlJdbc layer;

        GIS.Close();
        try {
            layer = newLayer(LAYER_NAME, "");
            layer.setSQLExecuteEvent(new TGetStrProc() {
                @Override
                public void Invoke(String _query) {
                    log(_query);
                }
            });
            GIS.Add(layer);
        }
        catch (Exception ex) {
            showError(ex);
        }
        GIS.FullExtent();
    }//GEN-LAST:event_btnAttachActionPerformed

    /**
     * Adds random points to the layer with Logging=True, and shows the log of
     * changes.
     */
    private void btnLogActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogActionPerformed
        TGIS_LayerSqlJdbc layer;
        TGIS_Shape        shp;
        Random            rnd;

        GIS.Close();
        try {
            layer = buildTestLayer("Logging=True\\n");

            rnd = new Random();
            for (int i = 0; i < 10; i++) {
                shp = layer.CreateShape(TGIS_ShapeType.Point, TGIS_DimensionType.XY);
                shp.AddPart();
                shp.AddPoint(TGIS_Utils.GisPoint(14 + 10 * rnd.nextDouble(), 49 + 6 * rnd.nextDouble()));
            }
            GIS.SaveData();
            log(openDatabase().GetLogs().getText());
        }
        catch (Exception ex) {
            showError(ex);
        }
        GIS.FullExtent();
        GIS.InvalidateWholeMap();
    }//GEN-LAST:event_btnLogActionPerformed

    // -------------------------------------------------------------------------
    // embedded projects
    // -------------------------------------------------------------------------

    private void btnOpenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOpenActionPerformed
        GIS.Open(TGIS_Utils.GisSamplesDataDirDownload() + "/World/Countries/Poland/DCW/poland.ttkproject");

        projectLayers.clear();
        for (int i = 0; i < GIS.getItems().getCount(); i++) {
            if (GIS.getItems().getItems(i) instanceof TGIS_LayerVector)
                projectLayers.add((TGIS_LayerVector) GIS.getItems().getItems(i));
        }
    }//GEN-LAST:event_btnOpenActionPerformed

    /**
     * Imports all layers of the sample project into the database.
     */
    private void btnImportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnImportActionPerformed
        TGIS_LayerSqlJdbc pool;
        TGIS_LayerSqlJdbc layer;

        if (!isProjectOpen()) return;

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        pool = newLayer(LAYER_NAME, "");
        try {
            // keep one connection open for all layers; a test database does not
            // need to wait for the disk after each write
            pool.OpenConnection();
            pool.ExecuteSQL("PRAGMA synchronous=OFF");

            for (TGIS_LayerVector source : projectLayers) {
                layer = newLayer(tableName(source), "");
                try {
                    layer.setCS(source.getCS());
                    layer.ImportLayer(source, source.getExtent(), TGIS_ShapeType.Unknown, "", false);
                    log("Imported " + source.getName());
                }
                finally {
                    layer.Dispose();
                }
            }
        }
        catch (Exception ex) {
            showError(ex);
        }
        finally {
            pool.Dispose();
            setCursor(null);
        }
    }//GEN-LAST:event_btnImportActionPerformed

    /**
     * Checks if layers of the sample project are in the viewer.
     */
    private boolean isProjectOpen() {
        if (!projectLayers.isEmpty() && GIS.Get(projectLayers.get(0).getName()) == projectLayers.get(0))
            return true;

        JOptionPane.showMessageDialog(this, "Open the sample project first.");
        return false;
    }

    private static String tableName(TGIS_Layer _layer) {
        return TGIS_Utils.GisCanonicalSQLName(_layer.getName());
    }

    /**
     * Writes the project to the database. Paths of layers lead to the database
     * and have a token instead of the folder.
     */
    private void btnWriteProjectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnWriteProjectActionPerformed
        TGIS_LayerSqlJdbc layer;
        TGIS_Config       cfg;
        TStringList       lst;
        String            text;

        if (!isProjectOpen()) return;

        try {
            for (TGIS_LayerVector source : projectLayers) {
                source.setPath(
                    connection(tableName(source), TOKEN_PATH, "Style=" + tableName(source) + "\\n")
                );
            }

            // a project which is not saved to a file
            cfg = TGIS_ConfigFactory.CreateConfig(null, "test.ttkproject");
            GIS.SaveProjectAsEx(cfg, "");
            lst = new TStringList();
            cfg.GetStrings(lst);

            layer = openDatabase();
            layer.CreateProjectTable();
            text = lst.getText();
            layer.WriteProject(PROJECT_NAME, "Map of Poland", text);
            log("Project " + PROJECT_NAME + " is written");
        }
        catch (Exception ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnWriteProjectActionPerformed

    /**
     * Writes parameters of layers of the sample project to the database.
     */
    private void btnWriteStylesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnWriteStylesActionPerformed
        TGIS_LayerSqlJdbc layer;
        TStringList       lst;

        if (!isProjectOpen()) return;

        try {
            layer = openDatabase();
            layer.CreateStyleTable();

            for (TGIS_LayerVector source : projectLayers) {
                lst = new TStringList();
                source.getParamsList().SaveToStrings(lst);
                layer.WriteStyle(tableName(source), source.getCaption(), lst.getText());
                log("Style " + tableName(source) + " is written");
            }
        }
        catch (Exception ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnWriteStylesActionPerformed

    private void btnGetProjectsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGetProjectsActionPerformed
        try {
            TStrings lst = openDatabase().GetAvailableProjects();
            if (lst.getCount() == 0) {
                JOptionPane.showMessageDialog(this, "Write the project first (step 3).");
                return;
            }
            fillList(cmbProjects, lst);
        }
        catch (Exception ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnGetProjectsActionPerformed

    private void btnGetStylesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGetStylesActionPerformed
        try {
            TStrings lst = openDatabase().GetAvailableStyles();
            if (lst.getCount() == 0) {
                JOptionPane.showMessageDialog(this, "Write the styles first (step 4).");
                return;
            }
            fillList(cmbStyles, lst);
        }
        catch (Exception ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnGetStylesActionPerformed

    private static void fillList(javax.swing.JComboBox<String> _combo, TStrings _items) {
        _combo.removeAllItems();
        for (int i = 0; i < _items.getCount(); i++)
            _combo.addItem(_items.getStrings(i));
    }

    /**
     * Opens a project from the database.
     */
    private void btnOpenProjectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOpenProjectActionPerformed
        TStringList tokens;

        if (cmbProjects.getSelectedItem() == null) return;

        try {
            tokens = new TStringList();
            tokens.Add("PATH=" + TGIS_Utils.ConstructParamString(folderUrl()));
            GIS.OpenEx(
                openDatabase().GetProject(cmbProjects.getSelectedItem() + ".ttkproject", tokens), ".ttkproject"
            );
        }
        catch (Exception ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnOpenProjectActionPerformed

    /**
     * Applies a style from the database to the layer active in the legend.
     */
    private void btnApplyStyleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApplyStyleActionPerformed
        TGIS_Layer layer;

        if (cmbStyles.getSelectedItem() == null) return;

        layer = GIS_Legend.getGIS_Layer();
        if (!(layer instanceof TGIS_LayerSqlJdbc)) {
            JOptionPane.showMessageDialog(this, "Open a project from the database and select its layer in the legend.");
            return;
        }

        try {
            ((TGIS_LayerSqlJdbc) layer).ApplyStyle(openDatabase().ReadStyle(cmbStyles.getSelectedItem().toString()));
            GIS.InvalidateWholeMap();
        }
        catch (Exception ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnApplyStyleActionPerformed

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
            java.util.logging.Logger.getLogger(SQLLayerAdvancedUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(SQLLayerAdvancedUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(SQLLayerAdvancedUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(SQLLayerAdvancedUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new SQLLayerAdvancedUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private tatukgis.jdk.TGIS_ControlLegend GIS_Legend;
    private javax.swing.JButton btnApplyStyle;
    private javax.swing.JButton btnAttach;
    private javax.swing.JButton btnBuild;
    private javax.swing.JButton btnDrag;
    private javax.swing.JButton btnFullExtent;
    private javax.swing.JButton btnGetProjects;
    private javax.swing.JButton btnGetStyles;
    private javax.swing.JButton btnImport;
    private javax.swing.JButton btnLog;
    private javax.swing.JButton btnOpen;
    private javax.swing.JButton btnOpenProject;
    private javax.swing.JButton btnWriteProject;
    private javax.swing.JButton btnWriteStyles;
    private javax.swing.JButton btnZoom;
    private javax.swing.JComboBox<String> cmbProjects;
    private javax.swing.JComboBox<String> cmbStyles;
    private javax.swing.JPanel grpLayer;
    private javax.swing.JPanel grpProjects;
    private javax.swing.JTextArea memLog;
    private javax.swing.JPanel pnlLeft;
    private javax.swing.JPanel pnlProjects;
    private javax.swing.JPanel pnlSteps;
    private javax.swing.JPanel pnlStyles;
    private javax.swing.JScrollPane scrLog;
    private javax.swing.JToolBar tlbMain;
    // End of variables declaration//GEN-END:variables
}
