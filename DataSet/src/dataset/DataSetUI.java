package dataset;

import java.awt.Toolkit;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_Utils;

/**
 * DataSet sample — demonstrates {@code TGIS_DataSet} as a live bridge between a GIS vector layer
 * and a standard Swing JTable.
 *
 * Loads the California Counties shapefile, opens a {@code TGIS_DataSet} on the layer, and binds
 * its table model to a {@code JTable}.  A {@code ListSelectionListener} on the table's selection
 * model pans and zooms the map viewer to the county corresponding to the selected row.
 */
public class DataSetUI extends javax.swing.JFrame {

    /** Constructs the frame, initialises UI components, and loads the counties dataset. */
    public DataSetUI() {
        initComponents();
        initOwn();
    }

    /**
     * Loads the California Counties shapefile, opens the DataSet on the layer, binds the table
     * model to the JTable, and wires a selection listener to sync the map with the selected row.
     */
    private void initOwn(){
        TGIS_LayerVector ll;
        
        GIS.Open(TGIS_Utils.GisSamplesDataDirDownload() + "/World/Countries/USA/States/California/tl_2008_06_county.shp");
        ll = (TGIS_LayerVector)GIS.getItems().getItems(0);
        ll.getParams().getLabels().setField("GIS_UID");
        GIS_DataSet.Open(ll, GIS.getExtent());
        table.setModel(GIS_DataSet.getTableModel());
        ListSelectionModel selModel = table.getSelectionModel();
        selModel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        selModel.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if(table.getSelectedRow() < 0) return;
                GIS_DataSet.setCurrentUid((long) table.getModel().getValueAt(table.getSelectedRow(), table.convertColumnIndexToView(table.getColumn("GIS_UID").getModelIndex())));
                if(GIS_DataSet.getActiveShape() != null){
                    GIS.Lock();
                    GIS.setVisibleExtent(GIS_DataSet.getActiveShape().getExtent());
                    GIS.setZoom(GIS.getZoom() * 0.8);
                    GIS.Unlock();
                }
            }
        });

        // start on the first record, as the other platforms do
        if(table.getRowCount() > 0){
            table.setRowSelectionInterval(0, 0);
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        GIS_DataSet = new tatukgis.jdk.TGIS_DataSet();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("DataSet - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));
        setSize(new java.awt.Dimension(800, 600));

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        table.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        jScrollPane1.setViewportView(table);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(GIS, javax.swing.GroupLayout.PREFERRED_SIZE, 331, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 445, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(GIS, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 588, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Windows".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DataSetUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new DataSetUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private tatukgis.jdk.TGIS_DataSet GIS_DataSet;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable table;
    // End of variables declaration//GEN-END:variables
}
