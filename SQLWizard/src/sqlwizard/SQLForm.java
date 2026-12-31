/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * SQLWizard sample - dialog which lists layers of a database.
 */
package sqlwizard;

import java.awt.Cursor;
import java.awt.Toolkit;
import java.io.File;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import tatukgis.jdk.TGIS_Layer;
import tatukgis.jdk.TGIS_LayerInfo;
import tatukgis.jdk.TGIS_LayerPixelSqlAbstract;
import tatukgis.jdk.TGIS_LayerSqlGpkgJdbc;
import tatukgis.jdk.TGIS_LayerVectorSqlAbstract;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerWnd;
import tatukgis.rtl.TStringList;

/**
 * Dialog with parameters of the connection and a list of layers.
 */
public class SQLForm extends javax.swing.JDialog {

    // item of the list of storages: check all storages
    private static final String ALL_STORAGES = "*";

    // dialect, JDBC driver, example of an address
    private static final String[][] DIALECTS = {
        {"SQLITE", "org.sqlite.JDBC", "jdbc:sqlite:"},
        {"POSTGRESQL", "org.postgresql.Driver", "jdbc:postgresql://localhost:5432/database"},
        {"MSSQL", "com.microsoft.sqlserver.jdbc.SQLServerDriver",
         "jdbc:sqlserver://localhost:1433;databaseName=database"},
        {"ORACLE", "oracle.jdbc.OracleDriver", "jdbc:oracle:thin:@localhost:1521:database"},
        {"MYSQL", "com.mysql.jdbc.Driver", "jdbc:mysql://localhost:3306/database"},
        {"DB2", "com.ibm.db2.jcc.DB2Driver", "jdbc:db2://localhost:50000/database"},
        {"INFORMIX", "com.informix.jdbc.IfxDriver",
         "jdbc:informix-sqli://localhost:9088/database:INFORMIXSERVER=server"},
        {"SYBASE", "com.sybase.jdbc4.jdbc.SybDriver", "jdbc:sybase:Tds:localhost:2638/database"},
        {"MSJET", "net.ucanaccess.jdbc.UcanaccessDriver", "jdbc:ucanaccess:"}
    };

    private final TGIS_ViewerWnd viewer;

    /**
     * Item of the tree: a layer of the database.
     */
    private static class LayerItem {

        private final StorageType storage;
        private final String      name;

        LayerItem(StorageType _storage, String _name) {
            storage = _storage;
            name = _name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public SQLForm(java.awt.Frame _parent, TGIS_ViewerWnd _viewer) {
        super(_parent, true);
        viewer = _viewer;
        initComponents();
        treLayers.setModel(null);
        treLayers.setRootVisible(false);
        treLayers.setShowsRootHandles(true);

        for (String[] dialect : DIALECTS)
            cmbDialect.addItem(dialect[0]);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        grpParams = new javax.swing.JPanel();
        pnlLabels = new javax.swing.JPanel();
        lblDialect = new javax.swing.JLabel();
        lblStorage = new javax.swing.JLabel();
        lblDriver = new javax.swing.JLabel();
        lblAddress = new javax.swing.JLabel();
        lblUser = new javax.swing.JLabel();
        lblPassword = new javax.swing.JLabel();
        pnlFields = new javax.swing.JPanel();
        cmbDialect = new javax.swing.JComboBox<>();
        cmbStorage = new javax.swing.JComboBox<>();
        edtDriver = new javax.swing.JTextField();
        pnlAddress = new javax.swing.JPanel();
        edtAddress = new javax.swing.JTextField();
        btnFile = new javax.swing.JButton();
        edtUser = new javax.swing.JTextField();
        edtPassword = new javax.swing.JPasswordField();
        btnConnect = new javax.swing.JButton();
        splLayers = new javax.swing.JSplitPane();
        scrLayers = new javax.swing.JScrollPane();
        treLayers = new javax.swing.JTree();
        scrParams = new javax.swing.JScrollPane();
        memParams = new javax.swing.JTextArea();
        pnlButtons = new javax.swing.JPanel();
        btnAdd = new javax.swing.JButton();
        btnSaveConfig = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("SQL wizard");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));
        setResizable(false);

        grpParams.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Parameters"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpParams.setLayout(new java.awt.BorderLayout(6, 6));

        pnlLabels.setLayout(new java.awt.GridLayout(0, 1, 0, 6));

        lblDialect.setText("Dialect");
        pnlLabels.add(lblDialect);

        lblStorage.setText("Storage");
        pnlLabels.add(lblStorage);

        lblDriver.setText("JDBC driver");
        pnlLabels.add(lblDriver);

        lblAddress.setText("JDBC address");
        pnlLabels.add(lblAddress);

        lblUser.setText("User");
        pnlLabels.add(lblUser);

        lblPassword.setText("Password");
        pnlLabels.add(lblPassword);

        grpParams.add(pnlLabels, java.awt.BorderLayout.WEST);

        pnlFields.setLayout(new java.awt.GridLayout(0, 1, 0, 6));

        cmbDialect.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbDialectActionPerformed(evt);
            }
        });
        pnlFields.add(cmbDialect);
        pnlFields.add(cmbStorage);

        edtDriver.setColumns(40);
        pnlFields.add(edtDriver);

        pnlAddress.setLayout(new java.awt.BorderLayout(6, 0));
        pnlAddress.add(edtAddress, java.awt.BorderLayout.CENTER);

        btnFile.setText("...");
        btnFile.setToolTipText("Select a file of the database");
        btnFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFileActionPerformed(evt);
            }
        });
        pnlAddress.add(btnFile, java.awt.BorderLayout.EAST);

        pnlFields.add(pnlAddress);
        pnlFields.add(edtUser);
        pnlFields.add(edtPassword);

        grpParams.add(pnlFields, java.awt.BorderLayout.CENTER);

        btnConnect.setText("Connect");
        btnConnect.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConnectActionPerformed(evt);
            }
        });
        grpParams.add(btnConnect, java.awt.BorderLayout.SOUTH);

        getContentPane().add(grpParams, java.awt.BorderLayout.NORTH);

        splLayers.setResizeWeight(0.5);

        scrLayers.setBorder(javax.swing.BorderFactory.createTitledBorder("Available layers"));
        scrLayers.setPreferredSize(new java.awt.Dimension(300, 240));

        treLayers.addTreeSelectionListener(new javax.swing.event.TreeSelectionListener() {
            public void valueChanged(javax.swing.event.TreeSelectionEvent evt) {
                treLayersValueChanged(evt);
            }
        });
        scrLayers.setViewportView(treLayers);

        splLayers.setLeftComponent(scrLayers);

        scrParams.setBorder(javax.swing.BorderFactory.createTitledBorder("Additional layer parameters"));
        scrParams.setPreferredSize(new java.awt.Dimension(260, 240));

        memParams.setToolTipText("Lines name=value; lines without a value are not used");
        scrParams.setViewportView(memParams);

        splLayers.setRightComponent(scrParams);

        getContentPane().add(splLayers, java.awt.BorderLayout.CENTER);

        pnlButtons.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 6, 4));

        btnAdd.setText("Add layer");
        btnAdd.setEnabled(false);
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        pnlButtons.add(btnAdd);

        btnSaveConfig.setText("Save config...");
        btnSaveConfig.setEnabled(false);
        btnSaveConfig.setToolTipText("Saves a file which opens the layer");
        btnSaveConfig.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveConfigActionPerformed(evt);
            }
        });
        pnlButtons.add(btnSaveConfig);

        btnClose.setText("Close");
        btnClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCloseActionPerformed(evt);
            }
        });
        pnlButtons.add(btnClose);

        getContentPane().add(pnlButtons, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void showError(Exception _ex) {
        JOptionPane.showMessageDialog(this, _ex.toString(), getTitle(), JOptionPane.ERROR_MESSAGE);
    }

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseActionPerformed

    // -------------------------------------------------------------------------
    // connection
    // -------------------------------------------------------------------------

    /**
     * Shows storages, the driver and an example of the address for the dialect.
     */
    private void cmbDialectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbDialectActionPerformed
        String[] dialect;

        dialect = DIALECTS[cmbDialect.getSelectedIndex()];
        edtDriver.setText(dialect[1]);
        edtAddress.setText(dialect[2]);
        btnFile.setEnabled(isFileDatabase());

        cmbStorage.removeAllItems();
        cmbStorage.addItem(ALL_STORAGES);
        for (StorageType storage : StorageType.values()) {
            if (storage.isSupported(dialect[0]))
                cmbStorage.addItem(storage.toString());
        }
        clearLayers();
    }//GEN-LAST:event_cmbDialectActionPerformed

    private boolean isFileDatabase() {
        return cmbDialect.getSelectedItem().equals("SQLITE") || cmbDialect.getSelectedItem().equals("MSJET");
    }

    /**
     * Selects a file of the database.
     */
    private void btnFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFileActionPerformed
        JFileChooser dlg;
        String       address;

        dlg = new JFileChooser(TGIS_Utils.GisSamplesDataDirDownload());
        if (dlg.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        // "//" marks a full path which has to be used without any changes
        address = DIALECTS[cmbDialect.getSelectedIndex()][2];
        edtAddress.setText(address + "//" + dlg.getSelectedFile().getPath().replace('\\', '/'));
    }//GEN-LAST:event_btnFileActionPerformed

    /**
     * Description of a layer: the content of a .ttkls or .ttkps file. The same
     * lines with the extension at the end can be used as a path of the layer.
     */
    private TStringList getDescription(StorageType _storage, String _name) {
        TStringList res;

        res = new TStringList();
        res.Add("[TatukGIS Layer]");
        res.Add("Storage=" + _storage);
        res.Add("Dialect=" + cmbDialect.getSelectedItem());
        res.Add("Layer=" + _name);
        res.Add("JDBC=" + edtAddress.getText().trim());
        res.Add("Driver=" + edtDriver.getText().trim());
        if (!edtUser.getText().isEmpty()) {
            res.Add("User_Name=" + edtUser.getText());
            res.Add("Password=" + new String(edtPassword.getPassword()));
        }

        // additional parameters which have a value
        for (String line : memParams.getText().split("\n")) {
            if (line.indexOf('=') > 0 && !line.trim().endsWith("="))
                res.Add(line.trim());
        }
        return res;
    }

    /**
     * Makes a layer of the class suitable for the storage.
     */
    private TGIS_Layer createLayer(StorageType _storage, String _name) {
        TStringList   lines;
        StringBuilder path;
        TGIS_Layer    res;

        lines = getDescription(_storage, _name);
        path = new StringBuilder();
        for (int i = 0; i < lines.getCount(); i++)
            path.append(lines.getStrings(i)).append("\\n");
        path.append(_storage.getExtension());

        if (_storage != StorageType.GEOPACKAGE)
            return TGIS_Utils.GisCreateLayer(_name, path.toString());

        // this class is not recognized by the path
        res = new TGIS_LayerSqlGpkgJdbc();
        res.setName(_name);
        res.setPath(path.toString());
        return res;
    }

    // -------------------------------------------------------------------------
    // layers
    // -------------------------------------------------------------------------

    private void clearLayers() {
        treLayers.setModel(null);
        memParams.setText("");
        btnAdd.setEnabled(false);
        btnSaveConfig.setEnabled(false);
    }

    /**
     * Lists layers of the database for the selected storage, or for all
     * storages of the dialect.
     */
    private void btnConnectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConnectActionPerformed
        DefaultMutableTreeNode root;
        DefaultMutableTreeNode node;
        String                 selected;
        String                 dialect;

        clearLayers();

        selected = cmbStorage.getSelectedItem().toString();
        dialect = cmbDialect.getSelectedItem().toString();
        root = new DefaultMutableTreeNode();

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            // without this check a wrong address is reported for each storage
            checkConnection();

            for (StorageType storage : StorageType.values()) {
                if (!storage.isSupported(dialect)) continue;
                if (!selected.equals(ALL_STORAGES) && !selected.equals(storage.toString())) continue;

                node = readLayers(storage);
                if (node.getChildCount() > 0)
                    root.add(node);
            }
        }
        catch (Exception ex) {
            showError(ex);
            return;
        }
        finally {
            setCursor(null);
        }

        if (root.getChildCount() == 0) {
            JOptionPane.showMessageDialog(this, "No layers found in the database.");
            return;
        }

        treLayers.setModel(new DefaultTreeModel(root));
        for (int i = root.getChildCount() - 1; i >= 0; i--)
            treLayers.expandRow(i);
    }//GEN-LAST:event_btnConnectActionPerformed

    /**
     * Opens and closes a connection.
     */
    private void checkConnection() throws Exception {
        Class.forName(edtDriver.getText().trim());
        java.sql.DriverManager.getConnection(
            edtAddress.getText().trim(), edtUser.getText(), new String(edtPassword.getPassword())
        ).close();
    }

    private DefaultMutableTreeNode readLayers(StorageType _storage) {
        DefaultMutableTreeNode res;
        TGIS_Layer             layer;
        List<TGIS_LayerInfo>   infos;

        res = new DefaultMutableTreeNode(_storage.toString());

        // a layer which is not open can list all layers of the database
        layer = createLayer(_storage, "test");
        if (layer == null) return res;

        try {
            infos = layer.GetAvailableLayers();
            if (infos != null) {
                for (TGIS_LayerInfo info : infos)
                    res.add(new DefaultMutableTreeNode(new LayerItem(_storage, info.Name)));
            }
        }
        catch (Exception ex) {
            // the database has no layers in this storage
        }
        finally {
            layer.Dispose();
        }
        return res;
    }

    private static LayerItem itemOf(TreePath _path) {
        Object item;

        if (_path == null) return null;

        item = ((DefaultMutableTreeNode) _path.getLastPathComponent()).getUserObject();
        return item instanceof LayerItem ? (LayerItem) item : null;
    }

    /**
     * Shows names of additional parameters of the selected layer.
     */
    private void treLayersValueChanged(javax.swing.event.TreeSelectionEvent evt) {//GEN-FIRST:event_treLayersValueChanged
        LayerItem   item;
        TGIS_Layer  layer;
        TStringList params;

        item = itemOf(treLayers.getSelectionPath());
        btnAdd.setEnabled(item != null);
        btnSaveConfig.setEnabled(item != null && item.storage != StorageType.GEOPACKAGE);
        memParams.setText("");
        if (item == null) return;

        layer = createLayer(item.storage, item.name);
        if (layer == null) return;

        params = null;
        if (layer instanceof TGIS_LayerVectorSqlAbstract)
            params = ((TGIS_LayerVectorSqlAbstract) layer).getSQLParametersEx();
        else if (layer instanceof TGIS_LayerPixelSqlAbstract)
            params = ((TGIS_LayerPixelSqlAbstract) layer).getSQLParametersEx();

        if (params != null) {
            for (int i = 0; i < params.getCount(); i++)
                memParams.append(params.getStrings(i) + "=\n");
        }
        layer.Dispose();
    }//GEN-LAST:event_treLayersValueChanged

    /**
     * Adds selected layers to the map.
     */
    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        LayerItem  item;
        TGIS_Layer layer;
        int        cnt;

        cnt = viewer.getItems().getCount();
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            for (TreePath path : treLayers.getSelectionPaths()) {
                item = itemOf(path);
                if (item == null) continue;

                layer = createLayer(item.storage, item.name);
                if (layer != null)
                    viewer.Add(layer);
            }
        }
        catch (Exception ex) {
            showError(ex);
        }
        finally {
            setCursor(null);
        }

        if (cnt == 0)
            viewer.FullExtent();
        else
            viewer.InvalidateWholeMap();
    }//GEN-LAST:event_btnAddActionPerformed

    /**
     * Saves the description of the layer to a file; the file can be open like
     * any other layer.
     */
    private void btnSaveConfigActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveConfigActionPerformed
        LayerItem    item;
        JFileChooser dlg;
        String       ext;
        String       path;

        item = itemOf(treLayers.getSelectionPath());
        if (item == null) return;

        ext = item.storage.getExtension();
        dlg = new JFileChooser();
        dlg.setFileFilter(new FileNameExtensionFilter("TatukGIS SQL Layer (*" + ext + ")", ext.substring(1)));
        dlg.setSelectedFile(new File(item.name + ext));
        if (dlg.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        path = dlg.getSelectedFile().getPath();
        if (!path.toLowerCase().endsWith(ext))
            path += ext;

        try {
            getDescription(item.storage, item.name).SaveToFile(path);
        }
        catch (Exception ex) {
            showError(ex);
        }
    }//GEN-LAST:event_btnSaveConfigActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnConnect;
    private javax.swing.JButton btnFile;
    private javax.swing.JButton btnSaveConfig;
    private javax.swing.JComboBox<String> cmbDialect;
    private javax.swing.JComboBox<String> cmbStorage;
    private javax.swing.JTextField edtAddress;
    private javax.swing.JTextField edtDriver;
    private javax.swing.JPasswordField edtPassword;
    private javax.swing.JTextField edtUser;
    private javax.swing.JPanel grpParams;
    private javax.swing.JLabel lblAddress;
    private javax.swing.JLabel lblDialect;
    private javax.swing.JLabel lblDriver;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblStorage;
    private javax.swing.JLabel lblUser;
    private javax.swing.JTextArea memParams;
    private javax.swing.JPanel pnlAddress;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlFields;
    private javax.swing.JPanel pnlLabels;
    private javax.swing.JScrollPane scrLayers;
    private javax.swing.JScrollPane scrParams;
    private javax.swing.JSplitPane splLayers;
    private javax.swing.JTree treLayers;
    // End of variables declaration//GEN-END:variables
}
