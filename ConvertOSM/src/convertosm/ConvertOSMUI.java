/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * ConvertOSM sample - converts OpenStreetMap data to layers of other formats
 * (Java Swing).
 *
 * What the sample shows:
 *   - Reading an OpenStreetMap file (*.osm) with TGIS_OSMImporter
 *   - Exporting points, lines and polygons to separate layers
 *   - Selecting the format of layers: SHP or SQL layers in a SQLite database,
 *     one database for each OpenStreetMap file
 *   - Saving the style of the map next to each layer
 *   - Showing the progress and messages of the importer; the conversion works
 *     in a background thread, see ConvertTask
 *
 * Key TatukGIS classes used:
 *   TGIS_OSMImporter      - reads OpenStreetMap data and exports it to layers
 *   TGIS_ViewerBmp        - off-screen viewer needed by the importer
 *   TGIS_LayerSHP         - shapefile
 *   TGIS_LayerSqlJdbc     - layer in a database available with a JDBC driver
 *   TGIS_BusyEvent        - progress of the conversion
 *
 * The importer keeps its temporary data in a SQLite database, therefore the
 * SQLite JDBC driver (see the SQLLayer sample) is needed also for SHP layers.
 * =============================================================================
 */
package convertosm;

import java.awt.Toolkit;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import tatukgis.jdk.TGIS_BusyEvent;
import tatukgis.jdk.TGIS_BusyEventArgs;
import tatukgis.jdk.TGIS_LayerSHP;
import tatukgis.jdk.TGIS_LayerSqlJdbc;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_OSMImporter;
import tatukgis.jdk.TGIS_ViewerBmp;
import tatukgis.rtl.TGetStrProc;
import tatukgis.rtl.TStringList;

/**
 * Main frame of the ConvertOSM sample.
 */
public class ConvertOSMUI extends javax.swing.JFrame {

    public ConvertOSMUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bgFormat = new javax.swing.ButtonGroup();
        pnlOptions = new javax.swing.JPanel();
        grpPath = new javax.swing.JPanel();
        edtOsmPath = new javax.swing.JTextField();
        btnOsmPath = new javax.swing.JButton();
        grpFolder = new javax.swing.JPanel();
        edtFolder = new javax.swing.JTextField();
        btnFolder = new javax.swing.JButton();
        grpExport = new javax.swing.JPanel();
        pnlGeometry = new javax.swing.JPanel();
        chkPoints = new javax.swing.JCheckBox();
        chkLines = new javax.swing.JCheckBox();
        chkPolygons = new javax.swing.JCheckBox();
        grpFormat = new javax.swing.JPanel();
        rbShp = new javax.swing.JRadioButton();
        rbSqlite = new javax.swing.JRadioButton();
        pnlConvert = new javax.swing.JPanel();
        btnConvert = new javax.swing.JButton();
        pnlLog = new javax.swing.JPanel();
        scrLog = new javax.swing.JScrollPane();
        memLog = new javax.swing.JTextArea();
        lblStatus = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ConvertOSM - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));

        pnlOptions.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 0, 8));
        pnlOptions.setLayout(new javax.swing.BoxLayout(pnlOptions, javax.swing.BoxLayout.Y_AXIS));

        grpPath.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("OSM file path"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpPath.setLayout(new java.awt.BorderLayout(6, 0));

        edtOsmPath.setEditable(false);
        edtOsmPath.setColumns(36);
        grpPath.add(edtOsmPath, java.awt.BorderLayout.CENTER);

        btnOsmPath.setText("...");
        btnOsmPath.setToolTipText("Select the file");
        btnOsmPath.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOsmPathActionPerformed(evt);
            }
        });
        grpPath.add(btnOsmPath, java.awt.BorderLayout.EAST);

        pnlOptions.add(grpPath);

        grpFolder.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Export directory"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpFolder.setLayout(new java.awt.BorderLayout(6, 0));

        edtFolder.setEditable(false);
        grpFolder.add(edtFolder, java.awt.BorderLayout.CENTER);

        btnFolder.setText("...");
        btnFolder.setToolTipText("Select the folder");
        btnFolder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFolderActionPerformed(evt);
            }
        });
        grpFolder.add(btnFolder, java.awt.BorderLayout.EAST);

        pnlOptions.add(grpFolder);

        grpExport.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Export options"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpExport.setLayout(new java.awt.GridLayout(1, 2, 8, 0));

        pnlGeometry.setLayout(new java.awt.GridLayout(3, 1, 0, 2));

        chkPoints.setText("Export points");
        chkPoints.setSelected(true);
        pnlGeometry.add(chkPoints);

        chkLines.setText("Export lines");
        chkLines.setSelected(true);
        pnlGeometry.add(chkLines);

        chkPolygons.setText("Export polygons");
        chkPolygons.setSelected(true);
        pnlGeometry.add(chkPolygons);

        grpExport.add(pnlGeometry);

        grpFormat.setBorder(javax.swing.BorderFactory.createTitledBorder("Layer format"));
        grpFormat.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        bgFormat.add(rbShp);
        rbShp.setText("SHP");
        rbShp.setSelected(true);
        grpFormat.add(rbShp);

        bgFormat.add(rbSqlite);
        rbSqlite.setText("SQL Native (Sqlite)");
        grpFormat.add(rbSqlite);

        grpExport.add(grpFormat);

        pnlOptions.add(grpExport);

        pnlConvert.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 5, 5));

        btnConvert.setText("Convert");
        btnConvert.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConvertActionPerformed(evt);
            }
        });
        pnlConvert.add(btnConvert);

        pnlOptions.add(pnlConvert);

        getContentPane().add(pnlOptions, java.awt.BorderLayout.NORTH);

        pnlLog.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));
        pnlLog.setLayout(new java.awt.BorderLayout(0, 0));

        memLog.setEditable(false);
        memLog.setColumns(40);
        memLog.setRows(10);
        scrLog.setViewportView(memLog);

        pnlLog.add(scrLog, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlLog, java.awt.BorderLayout.CENTER);

        lblStatus.setText(" ");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        getContentPane().add(lblStatus, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnOsmPathActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOsmPathActionPerformed
        JFileChooser dialog;

        dialog = new JFileChooser(edtOsmPath.getText());
        dialog.setFileFilter(new FileNameExtensionFilter("OpenStreetMap files (*.osm;*.pbf)", "osm", "pbf"));
        if (dialog.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
            edtOsmPath.setText(dialog.getSelectedFile().getPath());
    }//GEN-LAST:event_btnOsmPathActionPerformed

    private void btnFolderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFolderActionPerformed
        JFileChooser dialog;

        dialog = new JFileChooser(edtFolder.getText());
        dialog.setDialogTitle("Select export directory");
        dialog.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (dialog.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
            edtFolder.setText(dialog.getSelectedFile().getPath());
    }//GEN-LAST:event_btnFolderActionPerformed

    private void btnConvertActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConvertActionPerformed
        if (edtOsmPath.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select osm file first");
            return;
        }
        if (edtFolder.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select export directory first");
            return;
        }

        memLog.setText("");
        btnConvert.setEnabled(false);
        new ConvertTask().execute();
    }//GEN-LAST:event_btnConvertActionPerformed

    /**
     * Conversion in a background thread, so that the window can show the
     * progress and messages.
     */
    private class ConvertTask extends SwingWorker<Void, String> {

        // values of the controls, read before the thread is started
        private final File    osmFile  = new File(edtOsmPath.getText());
        private final File    folder   = new File(edtFolder.getText());
        private final boolean sqlite   = rbSqlite.isSelected();
        private final boolean points   = chkPoints.isSelected();
        private final boolean lines    = chkLines.isSelected();
        private final boolean polygons = chkPolygons.isSelected();

        @Override
        protected Void doInBackground() throws Exception {
            final TGIS_ViewerBmp vwr;
            TGIS_OSMImporter     importer;
            TGIS_LayerVector     layer;

            vwr = new TGIS_ViewerBmp();
            try {
                vwr.setBusyEvent(new TGIS_BusyEvent() {
                    @Override
                    public void Invoke(Object _sender, TGIS_BusyEventArgs _e) {
                        showProgress(vwr.getBusyText(), _e.getPos(), _e.getEndPos());
                    }
                });

                importer = new TGIS_OSMImporter(vwr);
                try {
                    importer.setImportLogEvent(new TGetStrProc() {
                        @Override
                        public void Invoke(String _text) {
                            publish(_text);
                        }
                    });
                    importer.ImportOSMFile(osmFile.getPath());

                    if (points) {
                        layer = createLayer("_pt");
                        importer.ExportOsmPoints(layer);
                        saveStyle(layer);
                    }
                    if (lines) {
                        layer = createLayer("_l");
                        importer.ExportOsmLines(layer);
                        saveStyle(layer);
                    }
                    if (polygons) {
                        layer = createLayer("_p");
                        importer.ExportOsmPolygons(layer);
                        saveStyle(layer);
                    }
                }
                finally {
                    importer.Dispose();
                }
            }
            finally {
                vwr.Dispose();
            }
            return null;
        }

        /**
         * Creates an empty layer of the selected format.
         */
        private TGIS_LayerVector createLayer(String _suffix) throws IOException {
            TGIS_LayerVector result;
            String           name;
            String           path;

            name = osmFile.getName() + _suffix;

            if (sqlite) {
                path = new File(folder, name + ".ttkls").getPath();
                saveSqlConnection(path, "osm" + _suffix);
                result = new TGIS_LayerSqlJdbc();
            }
            else {
                path = new File(folder, name + ".shp").getPath();
                result = new TGIS_LayerSHP();
            }

            result.setPath(path);
            result.setConfigName(path);
            result.setUseConfig(true);
            return result;
        }

        /**
         * Writes a .ttkls file with the description of a SQL layer. The path of
         * the database is relative to the folder of this file. Such path works only
         * for an existing file, so an empty database is created if necessary.
         */
        private void saveSqlConnection(String _path, String _table) throws IOException {
            TStringList lst;
            String      database;

            database = osmFile.getName() + ".sqlite";
            new File(folder, database).createNewFile();

            lst = new TStringList();
            lst.Add("[TatukGIS Layer]");
            lst.Add("Storage=Native");
            lst.Add("Dialect=SQLITE");
            lst.Add("Layer=" + _table);
            lst.Add("JDBC=jdbc:sqlite:" + database);
            lst.Add("Driver=org.sqlite.JDBC");
            // one transaction for all shapes, much faster
            lst.Add("ENGINEOPTIONS=16");
            lst.SaveToFile(_path);
        }

        /**
         * Saves the style given by the importer next to the layer.
         */
        private void saveStyle(TGIS_LayerVector _layer) {
            _layer.getParamsList().SaveToFile(_layer.getConfigName());
            _layer.Dispose();
        }

        private void showProgress(String _text, long _pos, long _end) {
            final String text;

            text = _end <= 0 ? " " : _text + " " + _pos * 100 / _end + "%";
            java.awt.EventQueue.invokeLater(new Runnable() {
                @Override
                public void run() {
                    lblStatus.setText(text);
                }
            });
        }

        /**
         * Messages of the importer, called in the thread of the window.
         */
        @Override
        protected void process(List<String> _lines) {
            for (String line : _lines)
                memLog.append(line + "\n");
        }

        @Override
        protected void done() {
            String message;

            btnConvert.setEnabled(true);
            lblStatus.setText(" ");
            try {
                get();
                message = "Done";
            }
            catch (InterruptedException ex) {
                message = "Interrupted";
            }
            catch (ExecutionException ex) {
                message = ex.getCause().toString();
            }
            JOptionPane.showMessageDialog(ConvertOSMUI.this, message);
        }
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
            java.util.logging.Logger.getLogger(ConvertOSMUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ConvertOSMUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ConvertOSMUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ConvertOSMUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ConvertOSMUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup bgFormat;
    private javax.swing.JButton btnConvert;
    private javax.swing.JButton btnFolder;
    private javax.swing.JButton btnOsmPath;
    private javax.swing.JCheckBox chkLines;
    private javax.swing.JCheckBox chkPoints;
    private javax.swing.JCheckBox chkPolygons;
    private javax.swing.JTextField edtFolder;
    private javax.swing.JTextField edtOsmPath;
    private javax.swing.JPanel grpExport;
    private javax.swing.JPanel grpFolder;
    private javax.swing.JPanel grpFormat;
    private javax.swing.JPanel grpPath;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JTextArea memLog;
    private javax.swing.JPanel pnlConvert;
    private javax.swing.JPanel pnlGeometry;
    private javax.swing.JPanel pnlLog;
    private javax.swing.JPanel pnlOptions;
    private javax.swing.JRadioButton rbShp;
    private javax.swing.JRadioButton rbSqlite;
    private javax.swing.JScrollPane scrLog;
    // End of variables declaration//GEN-END:variables
}
