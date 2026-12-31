/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * PointCloudProcessing sample - point clouds and PDAL (Java Swing).
 *
 * The sample needs the native PDAL library. On Windows: copy all files of
 * GDAL_enhanced.X64 (pdalc.dll and libraries used by it, and the proj folder)
 * to the x64 subfolder of the folder in which the sample is started. The
 * jna.jar library used to call native code is in the same folder as the DK
 * library. See PDALLoader for versions of Java which can load PDAL.
 *
 * What the sample shows:
 *   - Exercises of the PDAL workshop (https://pdal.io/workshop) made with
 *     TGIS_PDALPipelineBuilder, see PDALExercises
 *   - Running pipelines saved in files
 *   - Opening a point cloud as a layer, with filters used when the file is
 *     read, see openLayer
 *   - Loading the library before Swing, see PDALLoader
 *   - Running pipelines in a background thread: PDAL does not report the
 *     progress and cannot be stopped, see runJob
 *   - Colors of points by height and of rasters, see LayerStyle
 *
 * Key TatukGIS classes used:
 *   TGIS_FilePDAL             - reads points; loads the library
 *   TGIS_PDALPipeline         - runs a pipeline
 *   TGIS_PDALPipelineBuilder  - makes JSON of a pipeline
 *   TGIS_LayerPDAL            - layer of a point cloud
 * =============================================================================
 */
package pointcloudprocessing;

import java.awt.Color;
import java.awt.Toolkit;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.DefaultListModel;
import javax.swing.JFileChooser;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;
import tatukgis.jdk.TGIS_CSCoordinateSystem;
import tatukgis.jdk.TGIS_FilePDAL;
import tatukgis.jdk.TGIS_Layer;
import tatukgis.jdk.TGIS_LayerPDAL;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerMode;

/**
 * Main frame of the PointCloudProcessing sample.
 */
public class PointCloudProcessingUI extends javax.swing.JFrame {

    // folders of the data and of files made by the sample
    private final File dataFolder = new File(TGIS_Utils.GisSamplesDataDirDownload("PDAL.1"), "Samples/PDAL");
    private final File outFolder  = new File(System.getProperty("java.io.tmpdir"), "PointCloudProcessing");

    private PDALExercises exercises;

    // state of the running job
    private boolean busy;
    private String  busyTitle;
    private long    busyStart;
    private Timer   tmrBusy;

    /**
     * Work done in the background thread.
     */
    private interface Job {

        /**
         * @param _layers opened layers to add to the map
         * @return result with a log, or null
         */
        PDALResult run(List<TGIS_Layer> _layers) throws Exception;
    }

    public PointCloudProcessingUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tlbMain = new javax.swing.JToolBar();
        btnFullExtent = new javax.swing.JButton();
        btnZoom = new javax.swing.JButton();
        btnDrag = new javax.swing.JButton();
        sepLibrary = new javax.swing.JToolBar.Separator();
        lblLibrary = new javax.swing.JLabel();
        pnlLeft = new javax.swing.JPanel();
        grpExercises = new javax.swing.JPanel();
        scrExercises = new javax.swing.JScrollPane();
        lstExercises = new javax.swing.JList<>();
        pnlRun = new javax.swing.JPanel();
        memDescription = new javax.swing.JTextArea();
        btnRun = new javax.swing.JButton();
        pnlFiles = new javax.swing.JPanel();
        grpPipelines = new javax.swing.JPanel();
        cmbPipelines = new javax.swing.JComboBox<>();
        pnlPipelines = new javax.swing.JPanel();
        btnPipeline = new javax.swing.JButton();
        btnBrowse = new javax.swing.JButton();
        grpCloud = new javax.swing.JPanel();
        cmbFilters = new javax.swing.JComboBox<>();
        btnCloud = new javax.swing.JButton();
        splMap = new javax.swing.JSplitPane();
        splLegend = new javax.swing.JSplitPane();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();
        GIS_Legend = new tatukgis.jdk.TGIS_ControlLegend();
        scrLog = new javax.swing.JScrollPane();
        memLog = new javax.swing.JTextArea();
        pnlStatus = new javax.swing.JPanel();
        lblBusy = new javax.swing.JLabel();
        pbBusy = new javax.swing.JProgressBar();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("PointCloudProcessing - TatukGIS DK.Java Swing Sample");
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
        tlbMain.add(sepLibrary);

        lblLibrary.setText("PDAL");
        tlbMain.add(lblLibrary);

        getContentPane().add(tlbMain, java.awt.BorderLayout.NORTH);

        pnlLeft.setPreferredSize(new java.awt.Dimension(320, 660));
        pnlLeft.setLayout(new java.awt.BorderLayout(0, 4));

        grpExercises.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Workshop exercises"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpExercises.setLayout(new java.awt.BorderLayout(0, 6));

        lstExercises.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        lstExercises.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent evt) {
                lstExercisesValueChanged(evt);
            }
        });
        scrExercises.setViewportView(lstExercises);

        grpExercises.add(scrExercises, java.awt.BorderLayout.CENTER);

        pnlRun.setLayout(new java.awt.BorderLayout(0, 6));

        memDescription.setEditable(false);
        memDescription.setLineWrap(true);
        memDescription.setWrapStyleWord(true);
        memDescription.setRows(3);
        memDescription.setOpaque(false);
        memDescription.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        pnlRun.add(memDescription, java.awt.BorderLayout.CENTER);

        btnRun.setText("Run exercise");
        btnRun.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRunActionPerformed(evt);
            }
        });
        pnlRun.add(btnRun, java.awt.BorderLayout.SOUTH);

        grpExercises.add(pnlRun, java.awt.BorderLayout.SOUTH);

        pnlLeft.add(grpExercises, java.awt.BorderLayout.CENTER);

        pnlFiles.setLayout(new javax.swing.BoxLayout(pnlFiles, javax.swing.BoxLayout.Y_AXIS));

        grpPipelines.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Pipeline files"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpPipelines.setLayout(new java.awt.GridLayout(0, 1, 0, 6));

        cmbPipelines.setToolTipText("Files of Samples/PDAL/pipelines");
        grpPipelines.add(cmbPipelines);

        pnlPipelines.setLayout(new java.awt.GridLayout(1, 2, 6, 0));

        btnPipeline.setText("Run pipeline");
        btnPipeline.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPipelineActionPerformed(evt);
            }
        });
        pnlPipelines.add(btnPipeline);

        btnBrowse.setText("Other file...");
        btnBrowse.setToolTipText("Run any file with a PDAL pipeline");
        btnBrowse.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBrowseActionPerformed(evt);
            }
        });
        pnlPipelines.add(btnBrowse);

        grpPipelines.add(pnlPipelines);

        pnlFiles.add(grpPipelines);

        grpCloud.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Point cloud read by PDAL, with filters"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpCloud.setLayout(new java.awt.GridLayout(0, 1, 0, 6));

        cmbFilters.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "[{\"type\":\"filters.range\",\"limits\":\"Classification[2:2]\"}]", "[{\"type\":\"filters.range\",\"limits\":\"Classification![7:7]\"}]", "[{\"type\":\"filters.decimation\",\"step\":10}]", "[{\"type\":\"filters.voxelcenternearestneighbor\",\"cell\":2}]", "[{\"type\":\"filters.outlier\"},{\"type\":\"filters.range\",\"limits\":\"Classification![7:7]\"}]", "[{\"type\":\"filters.reprojection\",\"out_srs\":\"EPSG:3857\"}]" }));
        cmbFilters.setEditable(true);
        cmbFilters.setPreferredSize(new java.awt.Dimension(200, 25));
        cmbFilters.setToolTipText("Filters used when the file is read: a JSON array of PDAL filters, or empty");
        grpCloud.add(cmbFilters);

        btnCloud.setText("Open point cloud...");
        btnCloud.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCloudActionPerformed(evt);
            }
        });
        grpCloud.add(btnCloud);

        pnlFiles.add(grpCloud);

        pnlLeft.add(pnlFiles, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlLeft, java.awt.BorderLayout.WEST);

        splMap.setOrientation(javax.swing.JSplitPane.VERTICAL_SPLIT);
        splMap.setResizeWeight(1.0);

        splLegend.setResizeWeight(1.0);

        GIS.setPreferredSize(new java.awt.Dimension(560, 460));
        GIS.addMouseWheelListener(new java.awt.event.MouseWheelListener() {
            public void mouseWheelMoved(java.awt.event.MouseWheelEvent evt) {
                GISMouseWheelMoved(evt);
            }
        });
        splLegend.setLeftComponent(GIS);

        GIS_Legend.setPreferredSize(new java.awt.Dimension(180, 460));
        GIS_Legend.setGIS_Viewer(GIS);
        splLegend.setRightComponent(GIS_Legend);

        splMap.setTopComponent(splLegend);

        scrLog.setPreferredSize(new java.awt.Dimension(740, 200));

        memLog.setEditable(false);
        memLog.setFont(new java.awt.Font("Monospaced", 0, 12)); // NOI18N
        scrLog.setViewportView(memLog);

        splMap.setBottomComponent(scrLog);

        getContentPane().add(splMap, java.awt.BorderLayout.CENTER);

        pnlStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        pnlStatus.setLayout(new java.awt.BorderLayout(8, 0));

        lblBusy.setText("Ready");
        pnlStatus.add(lblBusy, java.awt.BorderLayout.CENTER);

        pbBusy.setPreferredSize(new java.awt.Dimension(200, 16));
        pnlStatus.add(pbBusy, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlStatus, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        DefaultListModel<String> model;

        exercises = new PDALExercises(dataFolder, outFolder);
        tmrBusy = new Timer(500, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent _e) {
                lblBusy.setText(busyTitle + "... " + (System.currentTimeMillis() - busyStart) / 1000 + " s");
            }
        });

        model = new DefaultListModel<>();
        for (int i = 0; i < PDALExercises.getCount(); i++)
            model.addElement((i + 1) + ". " + PDALExercises.getTitle(i));
        lstExercises.setModel(model);
        for (File file : exercises.listPipelines())
            cmbPipelines.addItem(file.getName());

        checkLibrary();
    }//GEN-LAST:event_formWindowOpened

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        tmrBusy.stop();
    }//GEN-LAST:event_formWindowClosing

    /**
     * Shows if the library was loaded.
     */
    private void checkLibrary() {
        if (PDALLoader.isLoaded()) {
            lblLibrary.setForeground(new Color(0, 128, 0));
            lblLibrary.setText("PDAL " + TGIS_FilePDAL.PDALLibraryVersion());
        }
        else {
            lblLibrary.setForeground(Color.RED);
            lblLibrary.setText("PDAL cannot be loaded");
            log(PDALLoader.getHelp());
        }

        if (!dataFolder.isDirectory())
            log("Sample data not found: " + dataFolder);
        enableControls();
    }

    private void enableControls() {
        lstExercises.setEnabled(!busy);
        btnRun.setEnabled(PDALLoader.isLoaded() && !busy);
        btnPipeline.setEnabled(PDALLoader.isLoaded() && !busy);
        btnBrowse.setEnabled(PDALLoader.isLoaded() && !busy);
        btnCloud.setEnabled(PDALLoader.isLoaded() && !busy);
    }

    private void log(String _text) {
        memLog.append(_text + "\n");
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

    private void GISMouseWheelMoved(java.awt.event.MouseWheelEvent evt) {//GEN-FIRST:event_GISMouseWheelMoved
        if (GIS.getIsEmpty()) return;

        if (evt.getWheelRotation() < 0)
            GIS.ZoomBy(8.0 / 9, evt.getX(), evt.getY());
        else
            GIS.ZoomBy(9.0 / 8, evt.getX(), evt.getY());
    }//GEN-LAST:event_GISMouseWheelMoved

    // -------------------------------------------------------------------------
    // jobs
    // -------------------------------------------------------------------------

    /**
     * Runs a job in a background thread and adds its layers to the map. PDAL
     * can do only one thing at a time, so until the end of the job controls are
     * disabled and the map is not drawn.
     */
    private void runJob(String _title, boolean _clear, final Job _job) {
        if (busy) return;

        if (_clear)
            GIS.Close();
        memLog.setText("");

        busy = true;
        busyTitle = _title;
        busyStart = System.currentTimeMillis();
        enableControls();
        GIS.Lock();
        lblBusy.setText(_title + "...");
        pbBusy.setIndeterminate(true);
        tmrBusy.start();

        new SwingWorker<PDALResult, Void>() {

            private final List<TGIS_Layer> layers = new ArrayList<>();

            @Override
            protected PDALResult doInBackground() throws Exception {
                return _job.run(layers);
            }

            @Override
            protected void done() {
                try {
                    if (get() != null) {
                        for (String line : get().log)
                            log(line);
                    }
                    for (TGIS_Layer layer : layers)
                        GIS.Add(layer);
                }
                catch (InterruptedException ex) {
                    log("Interrupted");
                }
                catch (ExecutionException ex) {
                    log("Error: " + ex.getCause());
                    for (TGIS_Layer layer : layers)
                        layer.Dispose();
                }
                finally {
                    finishJob();
                }
            }
        }.execute();
    }

    private void finishJob() {
        busy = false;
        tmrBusy.stop();
        pbBusy.setIndeterminate(false);
        lblBusy.setText(String.format("%s: %.1f s", busyTitle, (System.currentTimeMillis() - busyStart) / 1000.0));
        enableControls();
        GIS.Unlock();
        if (!GIS.getIsEmpty())
            GIS.FullExtent();
        memLog.setCaretPosition(0);
    }

    /**
     * Opens a raster, or a point cloud read by PDAL.
     *
     * @param _filters JSON array of PDAL filters or empty
     */
    private static TGIS_Layer openLayer(File _file, String _filters) {
        TGIS_Layer res;

        if (PDALExercises.hasExtension(_file, ".tif", ".tiff"))
            res = TGIS_Utils.GisCreateLayer(PDALExercises.getNameNoExt(_file), _file.getPath());
        else
            // the driver after "?" is needed, because LAS files are read by
            // TGIS_LayerLAS by default
            res = TGIS_Utils.GisCreateLayer(PDALExercises.getNameNoExt(_file), _file.getPath() + "?DK-PDAL");
        if (res == null)
            throw new IllegalArgumentException("Cannot open " + _file);

        if (res instanceof TGIS_LayerPDAL)
            ((TGIS_LayerPDAL) res).setFilters(_filters);
        res.Open();
        LayerStyle.apply(res);
        return res;
    }

    /**
     * Opens layers with the result: point clouds, rasters, a mesh, a polygon.
     */
    private static void openResult(PDALResult _result, List<TGIS_Layer> _layers) {
        TGIS_Layer       layer;
        TGIS_LayerVector polygon;

        for (File file : _result.outputs) {
            if (!PDALExercises.hasExtension(file, ".las", ".laz", ".tif")) continue;

            layer = openLayer(file, "");
            // files of other places, like those of a batch, cannot share a map
            if (!_layers.isEmpty() && !isSameCS(layer.getCS(), _layers.get(0).getCS())) {
                _result.log.add("Not shown, because of another coordinate system: " + layer.getName());
                layer.Dispose();
                continue;
            }
            _layers.add(layer);
        }

        if (!_result.meshJson.isEmpty()) {
            layer = PDALExercises.meshLayer(_result.meshJson);
            _layers.add(layer);
            LayerStyle.apply(layer);
        }

        if (!_result.polygonWkt.isEmpty()) {
            polygon = PDALExercises.polygonLayer(_result.polygonWkt);
            polygon.setTransparency(40);
            _layers.add(polygon);
        }
    }

    private static boolean isSameCS(TGIS_CSCoordinateSystem _a, TGIS_CSCoordinateSystem _b) {
        if (_a.getEPSG() == 0 || _b.getEPSG() == 0) return true;

        return _a.getEPSG() == _b.getEPSG();
    }

    // -------------------------------------------------------------------------
    // commands
    // -------------------------------------------------------------------------

    /**
     * Shows the pipeline of the selected exercise.
     */
    private void lstExercisesValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_lstExercisesValueChanged
        int index;

        index = lstExercises.getSelectedIndex();
        if (index < 0 || evt.getValueIsAdjusting()) return;

        memDescription.setText(PDALExercises.getDescription(index));
        if (!PDALLoader.isLoaded()) return;

        memLog.setText("");
        try {
            log(exercises.getJson(index));
        }
        catch (Exception ex) {
            log("Error: " + ex);
        }
    }//GEN-LAST:event_lstExercisesValueChanged

    private void btnRunActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRunActionPerformed
        final int index;

        index = lstExercises.getSelectedIndex();
        if (index < 0) return;

        runJob(PDALExercises.getTitle(index), true, new Job() {
            @Override
            public PDALResult run(List<TGIS_Layer> _layers) throws Exception {
                PDALResult res;

                res = exercises.run(index);
                openResult(res, _layers);
                return res;
            }
        });
    }//GEN-LAST:event_btnRunActionPerformed

    private void runFile(final File _file) {
        runJob(_file.getName(), true, new Job() {
            @Override
            public PDALResult run(List<TGIS_Layer> _layers) throws Exception {
                PDALResult res;

                res = exercises.runFile(_file);
                openResult(res, _layers);
                return res;
            }
        });
    }

    private void btnPipelineActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPipelineActionPerformed
        if (cmbPipelines.getSelectedItem() == null) return;

        runFile(new File(
            new File(dataFolder, PDALExercises.PIPELINES_FOLDER), cmbPipelines.getSelectedItem().toString()
        ));
    }//GEN-LAST:event_btnPipelineActionPerformed

    private void btnBrowseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBrowseActionPerformed
        JFileChooser dlg;

        dlg = new JFileChooser(dataFolder);
        dlg.setFileFilter(new FileNameExtensionFilter("PDAL pipeline (*.json)", "json"));
        if (dlg.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
            runFile(dlg.getSelectedFile());
    }//GEN-LAST:event_btnBrowseActionPerformed

    private void btnCloudActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloudActionPerformed
        JFileChooser dlg;
        final File   file;
        final String filters;

        dlg = new JFileChooser(dataFolder);
        dlg.setFileFilter(new FileNameExtensionFilter("Point clouds", "las", "laz", "ply", "bpf", "pcd", "pts"));
        if (dlg.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        file = dlg.getSelectedFile();
        filters = cmbFilters.getSelectedItem().toString().trim();
        runJob("Opening " + file.getName(), false, new Job() {
            @Override
            public PDALResult run(List<TGIS_Layer> _layers) {
                PDALResult    res;
                TGIS_Layer    layer;
                TGIS_FilePDAL cloud;

                layer = openLayer(file, filters);
                _layers.add(layer);

                res = new PDALResult();
                res.log.add(file.getPath());
                res.log.add("Coordinate system: " + layer.getCS().getWKT());
                if (layer instanceof TGIS_LayerPDAL) {
                    cloud = ((TGIS_LayerPDAL) layer).getPointCloud();
                    res.log.add("Points: " + cloud.getPointCount());
                    for (int i = 0; i < cloud.getDimensionCount(); i++)
                        res.log.add("  " + cloud.getDimension(i).getName() + ": " + cloud.getDimension(i).getTypeName());
                }
                return res;
            }
        });
    }//GEN-LAST:event_btnCloudActionPerformed

    public static void main(String args[]) {
        // must be before any Swing code, see PDALLoader
        PDALLoader.load();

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
            java.util.logging.Logger.getLogger(PointCloudProcessingUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PointCloudProcessingUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PointCloudProcessingUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PointCloudProcessingUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PointCloudProcessingUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private tatukgis.jdk.TGIS_ControlLegend GIS_Legend;
    private javax.swing.JButton btnBrowse;
    private javax.swing.JButton btnCloud;
    private javax.swing.JButton btnDrag;
    private javax.swing.JButton btnFullExtent;
    private javax.swing.JButton btnPipeline;
    private javax.swing.JButton btnRun;
    private javax.swing.JButton btnZoom;
    private javax.swing.JComboBox<String> cmbFilters;
    private javax.swing.JComboBox<String> cmbPipelines;
    private javax.swing.JPanel grpCloud;
    private javax.swing.JPanel grpExercises;
    private javax.swing.JPanel grpPipelines;
    private javax.swing.JLabel lblBusy;
    private javax.swing.JLabel lblLibrary;
    private javax.swing.JList<String> lstExercises;
    private javax.swing.JTextArea memDescription;
    private javax.swing.JTextArea memLog;
    private javax.swing.JProgressBar pbBusy;
    private javax.swing.JPanel pnlFiles;
    private javax.swing.JPanel pnlLeft;
    private javax.swing.JPanel pnlPipelines;
    private javax.swing.JPanel pnlRun;
    private javax.swing.JPanel pnlStatus;
    private javax.swing.JScrollPane scrExercises;
    private javax.swing.JScrollPane scrLog;
    private javax.swing.JToolBar.Separator sepLibrary;
    private javax.swing.JSplitPane splLegend;
    private javax.swing.JSplitPane splMap;
    private javax.swing.JToolBar tlbMain;
    // End of variables declaration//GEN-END:variables
}
