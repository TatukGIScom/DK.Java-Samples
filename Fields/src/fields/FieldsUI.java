/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * Fields sample - attribute fields and rendering controlled by their values
 * (Java Swing).
 *
 * What the sample shows:
 *   - Defining custom attribute fields of an in-memory vector layer
 *   - Writing field values to individual shapes
 *   - Rendering controlled by fields with the "FIELD:<name>" expression: color,
 *     size, rotation, label text and position can be different for each shape
 *   - Showing and editing the attribute table with TGIS_DataSet and a JTable;
 *     the map is refreshed after each change of a value
 *
 * Key TatukGIS classes and methods used:
 *   TGIS_LayerVector.AddField     - defines an attribute field
 *   TGIS_FieldType                - type of the field: String, Number, Float...
 *   TGIS_Shape.SetField           - sets the value of a field
 *   TGIS_DataSet                  - attribute table for a JTable
 *   setColorAsText("FIELD:color") - parameter taken from a field
 *   TGIS_Lock                     - Projection: coordinates of the layer,
 *                                   Extent: only the extent is not updated
 * =============================================================================
 */
package fields;

import java.awt.Toolkit;
import java.util.Random;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import tatukgis.jdk.TGIS_FieldType;
import tatukgis.jdk.TGIS_LabelPosition;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_Lock;
import tatukgis.jdk.TGIS_ParamsSectionVector;
import tatukgis.jdk.TGIS_Shape;
import tatukgis.jdk.TGIS_ShapeType;
import tatukgis.jdk.TGIS_Utils;

/**
 * Main frame of the Fields sample.
 */
public class FieldsUI extends javax.swing.JFrame {

    // positions used for labels of points; a position set is a bit mask
    // (1 << position), as setPosition / ConstructParamPosition expect it
    private static final int[] LABEL_POSITIONS = {
        1 << TGIS_LabelPosition.UpLeft,     1 << TGIS_LabelPosition.UpCenter,     1 << TGIS_LabelPosition.UpRight,
        1 << TGIS_LabelPosition.MiddleLeft, 1 << TGIS_LabelPosition.MiddleCenter, 1 << TGIS_LabelPosition.MiddleRight,
        1 << TGIS_LabelPosition.DownLeft,   1 << TGIS_LabelPosition.DownCenter,   1 << TGIS_LabelPosition.DownRight
    };

    private final Random random = new Random();

    public FieldsUI() {
        initComponents();
        initOwn();
    }

    /**
     * Shows the data set in the table and refreshes the map after each change
     * of a value.
     */
    private void initOwn() {
        tblFields.setModel(GIS_DataSet.getTableModel());
        tblFields.getModel().addTableModelListener(new TableModelListener() {
            @Override
            public void tableChanged(TableModelEvent _e) {
                if (_e.getType() == TableModelEvent.UPDATE)
                    GIS.InvalidateWholeMap();
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        GIS_DataSet = new tatukgis.jdk.TGIS_DataSet();
        tlbMain = new javax.swing.JToolBar();
        btnCreateLayer = new javax.swing.JButton();
        sepSymbols = new javax.swing.JToolBar.Separator();
        chkUseSymbols = new javax.swing.JCheckBox();
        splMain = new javax.swing.JSplitPane();
        splMap = new javax.swing.JSplitPane();
        GIS_Legend = new tatukgis.jdk.TGIS_ControlLegend();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();
        scrFields = new javax.swing.JScrollPane();
        tblFields = new javax.swing.JTable();
        lblStatus = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Fields - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));

        tlbMain.setRollover(true);

        btnCreateLayer.setText("Create layer");
        btnCreateLayer.setFocusable(false);
        btnCreateLayer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCreateLayerActionPerformed(evt);
            }
        });
        tlbMain.add(btnCreateLayer);
        tlbMain.add(sepSymbols);

        chkUseSymbols.setText("Use symbols");
        chkUseSymbols.setFocusable(false);
        chkUseSymbols.setToolTipText("Used when the layer is created");
        tlbMain.add(chkUseSymbols);

        getContentPane().add(tlbMain, java.awt.BorderLayout.NORTH);

        splMain.setOrientation(javax.swing.JSplitPane.VERTICAL_SPLIT);
        splMain.setResizeWeight(1.0);

        GIS_Legend.setPreferredSize(new java.awt.Dimension(180, 420));
        GIS_Legend.setGIS_Viewer(GIS);
        splMap.setLeftComponent(GIS_Legend);

        GIS.setPreferredSize(new java.awt.Dimension(660, 420));
        GIS.setMinZoomSize(-5);
        splMap.setRightComponent(GIS);

        splMain.setTopComponent(splMap);

        scrFields.setPreferredSize(new java.awt.Dimension(840, 170));

        tblFields.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        scrFields.setViewportView(tblFields);

        splMain.setBottomComponent(scrFields);

        getContentPane().add(splMain, java.awt.BorderLayout.CENTER);

        lblStatus.setText("Create the layer and open its properties in the legend, or edit values in the table");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        getContentPane().add(lblStatus, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnCreateLayerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateLayerActionPerformed
        TGIS_LayerVector lv;

        // discard the previous layer
        GIS_DataSet.Close();
        GIS.Close();

        // The layer has no path, so it is kept only in the memory. It has to
        // be open before fields and shapes are added.
        lv = new TGIS_LayerVector();
        lv.setName("fields");
        lv.Open();

        addFields(lv);
        addShapes(lv);
        setRendering(lv.getParams());

        GIS.Add(lv);
        GIS.FullExtent();
        GIS_Legend.setGIS_Layer(lv);

        // attribute table of the whole layer; rows of the previous layer have to
        // be removed first
        ((DefaultTableModel) GIS_DataSet.getTableModel()).setRowCount(0);
        GIS_DataSet.Open(lv, lv.getExtent());
    }//GEN-LAST:event_btnCreateLayerActionPerformed

    /**
     * Defines fields: name, type, width and number of decimals.
     */
    private void addFields(TGIS_LayerVector _lv) {
        _lv.AddField("rotateLabel",  TGIS_FieldType.Float,  10, 4); // rotation of the label, degrees
        _lv.AddField("rotateSymbol", TGIS_FieldType.Float,  10, 4); // rotation of the symbol, degrees
        _lv.AddField("color",        TGIS_FieldType.Number, 10, 0); // color as an RGB number
        _lv.AddField("outlinecolor", TGIS_FieldType.Number, 10, 0); // outline color as an RGB number
        _lv.AddField("size",         TGIS_FieldType.Number, 10, 0); // size of the symbol or width of the line
        _lv.AddField("label",        TGIS_FieldType.String,  1, 0); // text of the label
        _lv.AddField("position",     TGIS_FieldType.String,  1, 0); // position of the label
        _lv.AddField("scale",        TGIS_FieldType.Float,  10, 4); // scale factor
    }

    /**
     * Creates shapes at random places with random values of the fields.
     */
    private void addShapes(TGIS_LayerVector _lv) {
        TGIS_Shape shp;

        // 11 points
        for (int i = 0; i < 11; i++) {
            shp = _lv.CreateShape(TGIS_ShapeType.Point);
            shp.Lock(TGIS_Lock.Projection);
            shp.AddPart();
            shp.AddPoint(TGIS_Utils.GisPoint(random.nextInt(20), random.nextInt(20)));
            setCommonFields(shp);
            shp.SetField("label", "Point" + i);
            shp.SetField("size", random.nextInt(400));
            // text of the position, as expected by setPositionAsText
            shp.SetField("position", TGIS_Utils.ConstructParamPosition(
                LABEL_POSITIONS[random.nextInt(LABEL_POSITIONS.length)]
            ));
            shp.Unlock();
        }

        // one line with 11 vertices
        shp = _lv.CreateShape(TGIS_ShapeType.Arc);
        shp.Lock(TGIS_Lock.Extent);
        shp.AddPart();
        for (int i = 0; i < 11; i++)
            shp.AddPoint(TGIS_Utils.GisPoint(random.nextInt(20) - 10, random.nextInt(20) - 10));
        setCommonFields(shp);
        shp.SetField("label", "Line");
        shp.Unlock();

        // 11 lines in a row, each one is thicker because of the "size" field
        for (int i = 1; i < 12; i++) {
            shp = _lv.CreateShape(TGIS_ShapeType.Arc);
            shp.Lock(TGIS_Lock.Extent);
            shp.AddPart();
            shp.AddPoint(TGIS_Utils.GisPoint(20 + 2 * i, 0));
            shp.AddPoint(TGIS_Utils.GisPoint(30 + 2 * i, 10));
            setCommonFields(shp);
            shp.SetField("size", i);
            shp.Unlock();
        }

        // one polygon
        shp = _lv.CreateShape(TGIS_ShapeType.Polygon);
        shp.Lock(TGIS_Lock.Extent);
        shp.AddPart();
        for (int i = 0; i < 4; i++)
            shp.AddPoint(TGIS_Utils.GisPoint(random.nextInt(20) - 10, random.nextInt(20) - 10));
        setCommonFields(shp);
        shp.SetField("label", "Polygon");
        shp.Unlock();
    }

    /**
     * Fields used by all types of shapes.
     */
    private void setCommonFields(TGIS_Shape _shp) {
        double angle;

        angle = random.nextInt(360);
        _shp.SetField("rotateLabel",  angle);
        _shp.SetField("rotateSymbol", angle);
        _shp.SetField("color",        random.nextInt(0x1000000));
        _shp.SetField("outlinecolor", random.nextInt(0x1000000));
        _shp.SetField("scale",        Math.PI / 180);
    }

    /**
     * Connects rendering parameters with the fields. A unit after the name of the
     * field, like "1 dip" or "1 deg", tells how to understand the number.
     */
    private void setRendering(TGIS_ParamsSectionVector _params) {
        String  symbols;
        boolean useSymbols;

        symbols = TGIS_Utils.GisSamplesDataDirDownload() + "/Symbols/";
        useSymbols = chkUseSymbols.isSelected();

        // points
        _params.getMarker().setColorAsText("FIELD:color");
        _params.getMarker().setOutlineColorAsText("FIELD:outlinecolor");
        _params.getMarker().setOutlineWidth(1);
        _params.getMarker().setSize(20 * 20); // in twips; 1 point = 20 twips
        if (useSymbols) {
            _params.getMarker().setSymbol(TGIS_Utils.getSymbolList().Prepare(symbols + "2267.cgm"));
            _params.getMarker().setSizeAsText("FIELD:size:1 dip");
            _params.getMarker().setSymbolRotateAsText("FIELD:rotateSymbol:1 deg");
        }

        // labels
        _params.getLabels().setField("label");
        _params.getLabels().setAllocator(false); // draw also overlapping labels
        _params.getLabels().setColorAsText("FIELD:color");
        _params.getLabels().setOutlineColorAsText("FIELD:outlinecolor");
        _params.getLabels().setPositionAsText("FIELD:position");
        _params.getLabels().setFontColorAsText("FIELD:color");
        _params.getLabels().setRotateAsText("FIELD:rotateLabel:1 deg");

        // lines
        if (useSymbols) {
            _params.getLine().setSymbol(TGIS_Utils.getSymbolList().Prepare(symbols + "1301.cgm"));
            _params.getLine().setSymbolRotateAsText("FIELD:rotateSymbol:1 deg");
        }
        _params.getLine().setColorAsText("FIELD:color");
        _params.getLine().setOutlineColorAsText("FIELD:outlinecolor");
        _params.getLine().setWidthAsText("FIELD:size:1 dip");

        // polygons
        if (useSymbols) {
            _params.getArea().setSymbol(TGIS_Utils.getSymbolList().Prepare(symbols + "1301.cgm"));
            _params.getArea().setSymbolRotateAsText("FIELD:rotateSymbol:1 deg");
        }
        _params.getArea().setColorAsText("FIELD:color");
        _params.getArea().setOutlineColorAsText("FIELD:outlinecolor");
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
            java.util.logging.Logger.getLogger(FieldsUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FieldsUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FieldsUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FieldsUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FieldsUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private tatukgis.jdk.TGIS_DataSet GIS_DataSet;
    private tatukgis.jdk.TGIS_ControlLegend GIS_Legend;
    private javax.swing.JButton btnCreateLayer;
    private javax.swing.JCheckBox chkUseSymbols;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JScrollPane scrFields;
    private javax.swing.JToolBar.Separator sepSymbols;
    private javax.swing.JSplitPane splMain;
    private javax.swing.JSplitPane splMap;
    private javax.swing.JTable tblFields;
    private javax.swing.JToolBar tlbMain;
    // End of variables declaration//GEN-END:variables
}
