/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * UDFLayerVector sample - a vector layer with a user-defined format (Java Swing).
 *
 * TGIS_LayerVectorUDF is a layer without any format of its own. It asks the
 * application for everything by events: move to the first or the next record,
 * is it the end of data, give the geometry, give the value of a field. This way
 * an application can show any data source on the map. Here it is a text file
 * with places: UID, X, Y and name in each line.
 *
 * What the sample shows:
 *   initOwn                 open the text file
 *   createUDFLayer          create the layer and connect its events
 *   layerMoveFirst, layerMoveNext, layerEof
 *                           moving in the data source
 *   getShapeGeometry        geometry of the current record
 *   getShapeField           value of a field for a given shape
 *   getLayerExtent, getLayerStructure
 *                           extent and fields of the layer
 *   chkInMemoryActionPerformed
 *                           read all records to the memory once, or read
 *                           the file each time the map is drawn
 *
 * Key TatukGIS classes used:
 *   TGIS_LayerVectorUDF       - vector layer with a user-defined format
 *   TGIS_BufferedFileStream   - buffered access to a file
 *   TGIS_Tokenizer            - splits a line of text into values
 *   TGIS_ShapePoint           - point created for a record
 * =============================================================================
 */
package udflayervector;

import java.awt.Toolkit;
import tatukgis.jdk.TGIS_BufferedFileStream;
import tatukgis.jdk.TGIS_DimensionType;
import tatukgis.jdk.TGIS_Extent;
import tatukgis.jdk.TGIS_FieldType;
import tatukgis.jdk.TGIS_GetLayerExtentEvent;
import tatukgis.jdk.TGIS_GetLayerExtentEventArgs;
import tatukgis.jdk.TGIS_GetShapeFieldEvent;
import tatukgis.jdk.TGIS_GetShapeFieldEventArgs;
import tatukgis.jdk.TGIS_GetShapeGeometryEvent;
import tatukgis.jdk.TGIS_GetShapeGeometryEventArgs;
import tatukgis.jdk.TGIS_LayerEofEvent;
import tatukgis.jdk.TGIS_LayerEofEventArgs;
import tatukgis.jdk.TGIS_LayerGetStructureEvent;
import tatukgis.jdk.TGIS_LayerMoveFirstEvent;
import tatukgis.jdk.TGIS_LayerMoveFirstEventArgs;
import tatukgis.jdk.TGIS_LayerMoveNextEvent;
import tatukgis.jdk.TGIS_LayerMoveNextEventArgs;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_LayerVectorUDF;
import tatukgis.jdk.TGIS_Lock;
import tatukgis.jdk.TGIS_Shape;
import tatukgis.jdk.TGIS_ShapePoint;
import tatukgis.jdk.TGIS_StreamMode;
import tatukgis.jdk.TGIS_Tokenizer;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerMode;

/**
 * Main frame of the UDFLayerVector sample.
 */
public class UDFLayerVectorUI extends javax.swing.JFrame {

    // columns of the text file
    private static final int COL_UID  = 0;
    private static final int COL_X    = 1;
    private static final int COL_Y    = 2;
    private static final int COL_NAME = 3;

    // text file with the data, its current line and values of this line
    private TGIS_BufferedFileStream udfFile;
    private String                  udfLine;
    private TGIS_Tokenizer          tokenizer;
    private long                    currentUid;

    public UDFLayerVectorUI() {
        initComponents();
        initOwn();
    }

    private void initOwn() {
        udfFile = new TGIS_BufferedFileStream(
            TGIS_Utils.GisSamplesDataDirDownload() + "/Samples/UDF/places.txt",
            TGIS_StreamMode.Read
        );
        udfLine = "";
        tokenizer = new TGIS_Tokenizer();
        openLayer();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tlbMain = new javax.swing.JToolBar();
        btnFullExtent = new javax.swing.JButton();
        btnZoom = new javax.swing.JButton();
        btnDrag = new javax.swing.JButton();
        sepMode = new javax.swing.JToolBar.Separator();
        chkInMemory = new javax.swing.JCheckBox();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("UDFLayerVector - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));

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
        tlbMain.add(sepMode);

        chkInMemory.setText("In memory");
        chkInMemory.setSelected(true);
        chkInMemory.setFocusable(false);
        chkInMemory.setToolTipText("Read all records to the memory once");
        chkInMemory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkInMemoryActionPerformed(evt);
            }
        });
        tlbMain.add(chkInMemory);

        getContentPane().add(tlbMain, java.awt.BorderLayout.NORTH);

        GIS.setPreferredSize(new java.awt.Dimension(800, 570));
        GIS.setMinZoomSize(-5);
        getContentPane().add(GIS, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // -------------------------------------------------------------------------
    // user-defined layer
    // -------------------------------------------------------------------------

    private void openLayer() {
        GIS.Close();
        createUDFLayer();
        GIS.FullExtent();
    }

    /**
     * Creates the layer and connects events which provide the data.
     */
    private void createUDFLayer() {
        TGIS_LayerVectorUDF udf;

        udf = new TGIS_LayerVectorUDF();
        udf.setGetLayerStructureEvent(new TGIS_LayerGetStructureEvent() {
            @Override
            public void Invoke(Object _sender, Object _e) {
                getLayerStructure((TGIS_LayerVector) _sender);
            }
        });
        udf.setGetLayerExtentEvent(new TGIS_GetLayerExtentEvent() {
            @Override
            public void Invoke(Object _sender, TGIS_GetLayerExtentEventArgs _e) {
                _e.setExtent(getLayerExtent());
            }
        });
        udf.setLayerMoveFirstEvent(new TGIS_LayerMoveFirstEvent() {
            @Override
            public void Invoke(Object _sender, TGIS_LayerMoveFirstEventArgs _e) {
                layerMoveFirst();
            }
        });
        udf.setLayerMoveNextEvent(new TGIS_LayerMoveNextEvent() {
            @Override
            public void Invoke(Object _sender, TGIS_LayerMoveNextEventArgs _e) {
                layerMoveNext();
            }
        });
        udf.setLayerEofEvent(new TGIS_LayerEofEvent() {
            @Override
            public void Invoke(Object _sender, TGIS_LayerEofEventArgs _e) {
                _e.setEof(layerEof());
            }
        });
        udf.setGetShapeGeometryEvent(new TGIS_GetShapeGeometryEvent() {
            @Override
            public void Invoke(Object _sender, TGIS_GetShapeGeometryEventArgs _e) {
                getShapeGeometry(_e);
            }
        });
        udf.setGetShapeFieldEvent(new TGIS_GetShapeFieldEvent() {
            @Override
            public void Invoke(Object _sender, TGIS_GetShapeFieldEventArgs _e) {
                getShapeField(_e);
            }
        });

        udf.setInMemory(chkInMemory.isSelected());
        udf.getParams().getLabels().setField("NAME");

        GIS.Add(udf);
    }

    /**
     * Fields of the layer.
     */
    private void getLayerStructure(TGIS_LayerVector _layer) {
        _layer.AddField("NAME", TGIS_FieldType.String, 1, 0);
    }

    /**
     * Extent of the data. It is known in advance, so the file does not have to
     * be read to find it.
     */
    private TGIS_Extent getLayerExtent() {
        return TGIS_Utils.GisExtent(14.20182, 49.296146, 24.040955, 54.827629);
    }

    private void layerMoveFirst() {
        udfFile.setPosition(0);
        udfLine = "";
    }

    private void layerMoveNext() {
        udfLine = udfFile.ReadLine();
    }

    private boolean layerEof() {
        // the last line is still to be used when the end of the file is reached
        return udfLine.isEmpty() && udfFile.Eof();
    }

    /**
     * Splits the current line of the file into values.
     *
     * @return false if the line is empty
     */
    private boolean parseLine() {
        tokenizer.ExecuteEx(udfLine, ',', '"');
        if (tokenizer.getResult().getCount() <= COL_Y) return false;

        currentUid = Long.parseLong(tokenizer.getResult().getStrings(COL_UID).trim());
        return true;
    }

    /**
     * Geometry of the current record.
     */
    private void getShapeGeometry(TGIS_GetShapeGeometryEventArgs _e) {
        if (!parseLine()) return;

        _e.setShape(createShape());
    }

    /**
     * Value of the field. The layer can ask for a shape which is not the current
     * record, then the record has to be found first.
     */
    private void getShapeField(TGIS_GetShapeFieldEventArgs _e) {
        if (_e.getUid() != currentUid) {
            layerMoveFirst();
            while (!layerEof()) {
                layerMoveNext();
                if (!parseLine()) return;
                if (currentUid == _e.getUid()) break;
            }
        }
        // the name can be missing
        if (tokenizer.getResult().getCount() > COL_NAME)
            _e.setValue(tokenizer.getResult().getStrings(COL_NAME));
        else
            _e.setValue("");
    }

    /**
     * Creates a point from values of the current record.
     */
    private TGIS_Shape createShape() {
        TGIS_ShapePoint shp;

        shp = new TGIS_ShapePoint(null, null, false, -1, null, TGIS_DimensionType.Unknown);
        shp.Reset();
        shp.Lock(TGIS_Lock.Projection);
        shp.AddPart();
        shp.AddPoint(TGIS_Utils.GisPoint(
            Double.parseDouble(tokenizer.getResult().getStrings(COL_X)),
            Double.parseDouble(tokenizer.getResult().getStrings(COL_Y))
        ));
        shp.Unlock();
        return shp;
    }

    // -------------------------------------------------------------------------
    // buttons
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

    /**
     * The layer reads all records once to the memory, or asks for them each time
     * the map is drawn.
     */
    private void chkInMemoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkInMemoryActionPerformed
        openLayer();
    }//GEN-LAST:event_chkInMemoryActionPerformed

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
            java.util.logging.Logger.getLogger(UDFLayerVectorUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(UDFLayerVectorUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(UDFLayerVectorUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(UDFLayerVectorUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new UDFLayerVectorUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private javax.swing.JButton btnDrag;
    private javax.swing.JButton btnFullExtent;
    private javax.swing.JButton btnZoom;
    private javax.swing.JCheckBox chkInMemory;
    private javax.swing.JToolBar.Separator sepMode;
    private javax.swing.JToolBar tlbMain;
    // End of variables declaration//GEN-END:variables
}
