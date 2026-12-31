/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * MeshViewer sample - dialog with meshes and datasets of a file.
 */
package meshviewer;

import java.awt.Toolkit;
import java.io.File;
import java.util.List;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import tatukgis.jdk.TGIS_MDALLayerInfo;

/**
 * Dialog which selects what to open from a file.
 */
public class OpenForm extends javax.swing.JDialog {

    // preferred widths of columns
    private static final int[] WIDTHS = {230, 90, 60, 280, 70, 80};

    private File                     file;
    private List<TGIS_MDALLayerInfo> infos;
    private MeshSource               source;

    public OpenForm(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setLocationRelativeTo(parent);

        tblItems.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        for (int i = 0; i < WIDTHS.length; i++)
            tblItems.getColumnModel().getColumn(i).setPreferredWidth(WIDTHS[i]);
        getRootPane().setDefaultButton(btnOpen);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        grpOpenAs = new javax.swing.ButtonGroup();
        pnlFile = new javax.swing.JPanel();
        lblFile = new javax.swing.JLabel();
        lblState = new javax.swing.JLabel();
        scrItems = new javax.swing.JScrollPane();
        tblItems = new javax.swing.JTable();
        pnlBottom = new javax.swing.JPanel();
        pnlOpenAs = new javax.swing.JPanel();
        lblOpenAs = new javax.swing.JLabel();
        rbtCompound = new javax.swing.JRadioButton();
        rbtGrid = new javax.swing.JRadioButton();
        rbtMesh = new javax.swing.JRadioButton();
        pnlButtons = new javax.swing.JPanel();
        btnOpen = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Datasets of a file");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));

        pnlFile.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 8, 6, 8));
        pnlFile.setLayout(new java.awt.GridLayout(0, 1, 0, 3));

        lblFile.setText("File");
        pnlFile.add(lblFile);

        lblState.setText(" ");
        pnlFile.add(lblState);

        getContentPane().add(pnlFile, java.awt.BorderLayout.NORTH);

        scrItems.setPreferredSize(new java.awt.Dimension(820, 360));

        tblItems.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mesh", "Driver", "Kind", "Dataset", "Values", "Steps"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblItems.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblItemsMouseClicked(evt);
            }
        });
        scrItems.setViewportView(tblItems);

        getContentPane().add(scrItems, java.awt.BorderLayout.CENTER);

        pnlBottom.setLayout(new java.awt.BorderLayout(6, 0));

        pnlOpenAs.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 5));

        lblOpenAs.setText("Open as:");
        pnlOpenAs.add(lblOpenAs);

        grpOpenAs.add(rbtCompound);
        rbtCompound.setText("Compound: grid, mesh, arrows");
        rbtCompound.setSelected(true);
        pnlOpenAs.add(rbtCompound);

        grpOpenAs.add(rbtGrid);
        rbtGrid.setText("Grid only (pixel layer)");
        pnlOpenAs.add(rbtGrid);

        grpOpenAs.add(rbtMesh);
        rbtMesh.setText("Mesh only (vector layer)");
        pnlOpenAs.add(rbtMesh);

        pnlBottom.add(pnlOpenAs, java.awt.BorderLayout.WEST);

        pnlButtons.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 5, 5));

        btnOpen.setText("Open");
        btnOpen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOpenActionPerformed(evt);
            }
        });
        pnlButtons.add(btnOpen);

        btnCancel.setText("Cancel");
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });
        pnlButtons.add(btnCancel);

        pnlBottom.add(pnlButtons, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlBottom, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Shows the dialog.
     *
     * @return what to open, or null if canceled
     */
    MeshSource execute(File _file) {
        file = _file;
        loadFile();
        setVisible(true);
        return source;
    }

    /**
     * Lists meshes and datasets of the file.
     */
    private void loadFile() {
        DefaultTableModel model;
        int               meshes;

        lblFile.setText(file.getPath());
        infos = MeshSource.list(file);
        btnOpen.setEnabled(!infos.isEmpty());
        if (infos.isEmpty()) {
            lblState.setText("MDAL cannot read this file.");
            return;
        }

        model = (DefaultTableModel) tblItems.getModel();
        meshes = 0;
        for (TGIS_MDALLayerInfo info : infos) {
            if (MeshSource.isMesh(info))
                meshes++;
            model.addRow(new Object[] {
                info.MeshName, info.DriverName, info.IsRaster ? "raster" : "mesh",
                info.DatasetName, getValues(info), getSteps(info)
            });
        }
        tblItems.setRowSelectionInterval(0, 0);

        lblState.setText(
            "Meshes: " + meshes + ", datasets: " + (infos.size() - meshes) + ". Select one and how to open it."
            + (infos.get(0).IsRaster ? " A question mark is a guess from names." : "")
        );

        // a mesh made from a raster can need a lot of memory, a grid does not, but
        // a grid needs GDAL, which also lists datasets of the raster
        if (infos.get(0).IsRaster && infos.size() > 1)
            rbtGrid.setSelected(true);
    }

    private static String getValues(TGIS_MDALLayerInfo _info) {
        if (MeshSource.isMesh(_info)) return "";

        return (_info.IsVector ? "vector" : "scalar") + (_info.IsRaster ? "?" : "");
    }

    private static String getSteps(TGIS_MDALLayerInfo _info) {
        if (MeshSource.isMesh(_info)) return "";

        return _info.IsRaster ? _info.BandCount + " band(s)" : _info.TimeSteps + " step(s)";
    }

    private String getDriver() {
        if (rbtGrid.isSelected())
            return MeshSource.DRIVER_GRID;
        else if (rbtMesh.isSelected())
            return MeshSource.DRIVER_VECTOR;
        else
            return MeshSource.DRIVER_COMPOUND;
    }

    private void tblItemsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblItemsMouseClicked
        if (evt.getClickCount() == 2)
            btnOpenActionPerformed(null);
    }//GEN-LAST:event_tblItemsMouseClicked

    private void btnOpenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOpenActionPerformed
        if (tblItems.getSelectedRow() < 0) return;

        source = new MeshSource(file, infos.get(tblItems.getSelectedRow()), getDriver());
        dispose();
    }//GEN-LAST:event_btnOpenActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnOpen;
    private javax.swing.ButtonGroup grpOpenAs;
    private javax.swing.JLabel lblFile;
    private javax.swing.JLabel lblOpenAs;
    private javax.swing.JLabel lblState;
    private javax.swing.JPanel pnlBottom;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlFile;
    private javax.swing.JPanel pnlOpenAs;
    private javax.swing.JRadioButton rbtCompound;
    private javax.swing.JRadioButton rbtGrid;
    private javax.swing.JRadioButton rbtMesh;
    private javax.swing.JScrollPane scrItems;
    private javax.swing.JTable tblItems;
    // End of variables declaration//GEN-END:variables
}
