/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * View3D sample - 3D data on a map (Java Swing).
 *
 * The Java edition of DK has no 3D view, so the sample shows 3D data from above.
 * Coordinates Z, parts of multipatches and 3D settings of layers are kept, so
 * the data can be edited, saved and used by other editions.
 *
 * What the sample shows:
 *   - Opening a project with settings for 3D: buildings on a terrain model
 *   - Creating lines with 3D points
 *   - Creating a multipatch: a house made of a fan, a strip and rings
 *   - Styles of areas and outlines, which are roofs and walls of buildings in 3D
 *   - Textures of areas and outlines
 *   - Reading 3D coordinates of a selected shape
 *
 * Key TatukGIS classes and methods used:
 *   TGIS_ViewerWnd            - map
 *   TGIS_ShapeArc             - line
 *   TGIS_ShapeMultiPatch      - surface made of parts with types
 *   TGIS_Shape.AddPoint3D     - adds a 3D point
 *   TGIS_Shape.SetPartType    - type of a part, see TGIS_PartType
 *   TGIS_ParamsArea           - pattern, outline and textures
 * =============================================================================
 */
package view3d;

import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.JOptionPane;
import tatukgis.jdk.TGIS_Bitmap;
import tatukgis.jdk.TGIS_BrushStyle;
import tatukgis.jdk.TGIS_Color;
import tatukgis.jdk.TGIS_DimensionType;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_Lock;
import tatukgis.jdk.TGIS_ParamsArea;
import tatukgis.jdk.TGIS_PartType;
import tatukgis.jdk.TGIS_Point3D;
import tatukgis.jdk.TGIS_Shape;
import tatukgis.jdk.TGIS_ShapeType;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerMode;
import tatukgis.rtl.TPoint;

/**
 * Main frame of the View3D sample.
 */
public class View3DUI extends javax.swing.JFrame {

    // distance in pixels to select a shape
    private static final int SELECT_DISTANCE = 20;

    // names of types of parts, in the order of TGIS_PartType
    private static final String[] PART_TYPES = {
        "triangle strip", "triangle fan", "outer ring", "inner ring", "first ring", "ring", "triangles"
    };

    // coordinates of 3D lines: X, Y, Z
    private static final double[][] LINE_POINTS = {
        {-50, 50, 50}, {0, 0, 0}, {50, 0, 0}, {50, 50, 0}, {50, 50, 50}, {100, 50, 50}, {150, 50, 0}
    };

    // parts of the house
    private static final double[][] HOUSE_ROOF = {
        {5, 4, 10}, {0, 0, 5}, {10, 0, 5}, {10, 8, 5}, {0, 8, 5}, {0, 0, 5}
    };
    private static final double[][] HOUSE_WALLS = {
        {10, 0, 5}, {10, 0, 0}, {10, 8, 5}, {10, 8, 0}, {0, 8, 5}, {0, 8, 0}, {0, 0, 5}, {0, 0, 0}
    };
    private static final double[][] HOUSE_FRONT = {
        {0, 0, 0}, {4, 0, 0}, {4, 0, 3}, {6, 0, 3}, {6, 0, 0}, {10, 0, 0}, {10, 0, 5}, {0, 0, 5}, {0, 0, 0}
    };
    private static final double[][] HOUSE_WINDOW_1 = {{1, 0, 2}, {1, 0, 4}, {3, 0, 4}, {3, 0, 2}, {1, 0, 2}};
    private static final double[][] HOUSE_WINDOW_2 = {{7, 0, 2}, {7, 0, 4}, {9, 0, 4}, {9, 0, 2}, {7, 0, 2}};

    public View3DUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tlbMain = new javax.swing.JToolBar();
        btnFullExtent = new javax.swing.JButton();
        btnZoom = new javax.swing.JButton();
        btnDrag = new javax.swing.JButton();
        btnSelect = new javax.swing.JButton();
        pnlLeft = new javax.swing.JPanel();
        pnlLeftTop = new javax.swing.JPanel();
        grpData = new javax.swing.JPanel();
        btnBuildings = new javax.swing.JButton();
        btnLines = new javax.swing.JButton();
        btnMultiPatch = new javax.swing.JButton();
        grpBuildings = new javax.swing.JPanel();
        chkRoofs = new javax.swing.JCheckBox();
        chkWalls = new javax.swing.JCheckBox();
        chkTextures = new javax.swing.JCheckBox();
        scrInfo = new javax.swing.JScrollPane();
        memInfo = new javax.swing.JTextArea();
        splMap = new javax.swing.JSplitPane();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();
        GIS_Legend = new tatukgis.jdk.TGIS_ControlLegend();
        lblStatus = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("View3D - TatukGIS DK.Java Swing Sample");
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

        btnSelect.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/SelectLocate.png"))); // NOI18N
        btnSelect.setToolTipText("Select mode: click a shape to see its 3D coordinates");
        btnSelect.setFocusable(false);
        btnSelect.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnSelect.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnSelect.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSelectActionPerformed(evt);
            }
        });
        tlbMain.add(btnSelect);

        getContentPane().add(tlbMain, java.awt.BorderLayout.NORTH);

        pnlLeft.setPreferredSize(new java.awt.Dimension(300, 600));
        pnlLeft.setLayout(new java.awt.BorderLayout(0, 0));

        pnlLeftTop.setLayout(new javax.swing.BoxLayout(pnlLeftTop, javax.swing.BoxLayout.Y_AXIS));

        grpData.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Data"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpData.setLayout(new java.awt.GridLayout(0, 1, 0, 6));

        btnBuildings.setText("Open buildings and DTM");
        btnBuildings.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuildingsActionPerformed(evt);
            }
        });
        grpData.add(btnBuildings);

        btnLines.setText("Open 3D lines");
        btnLines.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLinesActionPerformed(evt);
            }
        });
        grpData.add(btnLines);

        btnMultiPatch.setText("Open multipatch");
        btnMultiPatch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMultiPatchActionPerformed(evt);
            }
        });
        grpData.add(btnMultiPatch);

        pnlLeftTop.add(grpData);

        grpBuildings.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Buildings"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpBuildings.setLayout(new java.awt.GridLayout(0, 1, 0, 6));

        chkRoofs.setText("Roofs");
        chkRoofs.setSelected(true);
        chkRoofs.setEnabled(false);
        chkRoofs.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buildingsActionPerformed(evt);
            }
        });
        grpBuildings.add(chkRoofs);

        chkWalls.setText("Walls");
        chkWalls.setSelected(true);
        chkWalls.setEnabled(false);
        chkWalls.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buildingsActionPerformed(evt);
            }
        });
        grpBuildings.add(chkWalls);

        chkTextures.setText("Textures");
        chkTextures.setEnabled(false);
        chkTextures.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buildingsActionPerformed(evt);
            }
        });
        grpBuildings.add(chkTextures);

        pnlLeftTop.add(grpBuildings);

        pnlLeft.add(pnlLeftTop, java.awt.BorderLayout.NORTH);

        memInfo.setEditable(false);
        memInfo.setFont(new java.awt.Font("Monospaced", 0, 12)); // NOI18N
        scrInfo.setViewportView(memInfo);

        pnlLeft.add(scrInfo, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlLeft, java.awt.BorderLayout.WEST);

        splMap.setResizeWeight(1.0);

        GIS.setPreferredSize(new java.awt.Dimension(600, 600));
        GIS.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                GISMousePressed(evt);
            }
        });
        GIS.addMouseWheelListener(new java.awt.event.MouseWheelListener() {
            public void mouseWheelMoved(java.awt.event.MouseWheelEvent evt) {
                GISMouseWheelMoved(evt);
            }
        });
        splMap.setLeftComponent(GIS);

        GIS_Legend.setPreferredSize(new java.awt.Dimension(180, 600));
        GIS_Legend.setGIS_Viewer(GIS);
        splMap.setRightComponent(GIS_Legend);

        getContentPane().add(splMap, java.awt.BorderLayout.CENTER);

        lblStatus.setText(" ");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        getContentPane().add(lblStatus, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // -------------------------------------------------------------------------
    // data
    // -------------------------------------------------------------------------

    /**
     * Closes the map and removes the information about the last data.
     */
    private void closeMap() {
        GIS.Close();
        memInfo.setText("");
        chkRoofs.setSelected(true);
        chkWalls.setSelected(true);
        chkTextures.setSelected(false);
    }

    /**
     * Enables controls for the opened data.
     */
    private void showData(String _description) {
        chkRoofs.setEnabled(buildings() != null);
        chkWalls.setEnabled(buildings() != null);
        chkTextures.setEnabled(buildings() != null);
        GIS.setMode(TGIS_ViewerMode.Select);
        lblStatus.setText(_description + ". Click a shape to see its 3D coordinates.");
    }

    private void btnBuildingsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuildingsActionPerformed
        closeMap();
        try {
            GIS.Open(TGIS_Utils.GisSamplesDataDirDownload() + "Samples/3D/Building3D.ttkproject");
        }
        catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.toString(), "View3D", JOptionPane.ERROR_MESSAGE);
        }
        showData("Buildings and a digital terrain model");
    }//GEN-LAST:event_btnBuildingsActionPerformed

    private void btnLinesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLinesActionPerformed
        TGIS_LayerVector lv;

        closeMap();
        lv = new TGIS_LayerVector();
        lv.setName("lines");
        GIS.Add(lv);
        addLine(lv, TGIS_Color.getRed(), 450, 0);
        addLine(lv, TGIS_Color.getBlue(), 350, 10);
        addLine(lv, TGIS_Color.getGreen(), 250, 20);
        addLine(lv, TGIS_Color.getYellow(), 150, 30);
        GIS.FullExtent();
        showData("Lines with 3D points");
    }//GEN-LAST:event_btnLinesActionPerformed

    /**
     * Adds a line.
     *
     * @param _width width in twips
     * @param _offset distance from the first line
     */
    private static void addLine(TGIS_LayerVector _layer, TGIS_Color _color, int _width, double _offset) {
        TGIS_Shape shp;

        shp = _layer.CreateShape(TGIS_ShapeType.Arc, TGIS_DimensionType.XYZ);
        shp.getParams().getLine().setColor(_color);
        shp.getParams().getLine().setWidth(_width);
        shp.getParams().getLine().setOutlinePattern(TGIS_BrushStyle.Clear);
        shp.Lock(TGIS_Lock.Projection);
        shp.AddPart();
        for (double[] point : LINE_POINTS)
            shp.AddPoint3D(TGIS_Utils.GisPoint3D(
                point[0] > 0 ? point[0] + _offset : point[0], point[1] - _offset, point[2]
            ));
        shp.Unlock();
    }

    private void btnMultiPatchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMultiPatchActionPerformed
        TGIS_LayerVector lv;
        TGIS_Shape       shp;

        closeMap();
        lv = new TGIS_LayerVector();
        lv.setName("multipatch");
        lv.getParams().getArea().setColor(TGIS_Color.getYellow());
        GIS.Add(lv);

        shp = lv.CreateShape(TGIS_ShapeType.MultiPatch, TGIS_DimensionType.XYZ);
        shp.Lock(TGIS_Lock.Projection);
        addPart(shp, TGIS_PartType.TriangleFan, HOUSE_ROOF);
        addPart(shp, TGIS_PartType.TriangleStrip, HOUSE_WALLS);
        addPart(shp, TGIS_PartType.OuterRing, HOUSE_FRONT);
        addPart(shp, TGIS_PartType.InnerRing, HOUSE_WINDOW_1);
        addPart(shp, TGIS_PartType.InnerRing, HOUSE_WINDOW_2);
        shp.Unlock();

        GIS.FullExtent();
        GIS.setZoom(GIS.getZoom() / 2);
        showShape(shp);
        showData("A house as a multipatch");
    }//GEN-LAST:event_btnMultiPatchActionPerformed

    private static void addPart(TGIS_Shape _shape, int _type, double[][] _points) {
        _shape.AddPart();
        _shape.SetPartType(_shape.GetNumParts() - 1, _type);
        for (double[] point : _points)
            _shape.AddPoint3D(TGIS_Utils.GisPoint3D(point[0], point[1], point[2]));
    }

    // -------------------------------------------------------------------------
    // buildings
    // -------------------------------------------------------------------------

    private TGIS_LayerVector buildings() {
        return (TGIS_LayerVector) GIS.Get("buildings");
    }

    /**
     * Sets the style of buildings: the area is a roof and the outline is a wall.
     */
    private void buildingsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buildingsActionPerformed
        TGIS_ParamsArea area;
        boolean         textures;

        // a texture is drawn also with the clear pattern
        textures = chkTextures.isSelected();
        area = buildings().getParams().getArea();
        area.setPattern(chkRoofs.isSelected() ? TGIS_BrushStyle.Solid : TGIS_BrushStyle.Clear);
        area.setOutlinePattern(chkWalls.isSelected() ? TGIS_BrushStyle.Solid : TGIS_BrushStyle.Clear);
        try {
            area.setBitmap(textures && chkRoofs.isSelected() ? loadTexture("Roof") : null);
            area.setOutlineBitmap(textures && chkWalls.isSelected() ? loadTexture("Wall") : null);
        }
        catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.toString(), "View3D", JOptionPane.ERROR_MESSAGE);
        }
        GIS.InvalidateWholeMap();
    }//GEN-LAST:event_buildingsActionPerformed

    private TGIS_Bitmap loadTexture(String _name) throws IOException {
        BufferedImage img;
        TGIS_Bitmap   res;

        img = ImageIO.read(getClass().getResource("/resources/" + _name + ".png"));
        res = new TGIS_Bitmap();
        res.LoadFromBitmap(img, "");
        return res;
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

    private void GISMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_GISMousePressed
        TGIS_Shape shp;

        if (GIS.getIsEmpty() || GIS.getMode() != TGIS_ViewerMode.Select) return;

        shp = (TGIS_Shape) GIS.Locate(new TPoint(evt.getX(), evt.getY()), SELECT_DISTANCE);
        if (shp == null) return;

        shp.getLayer().DeselectAll();
        shp.setIsSelected(true);
        showShape(shp);
    }//GEN-LAST:event_GISMousePressed

    /**
     * Shows 3D coordinates of a shape.
     */
    private void showShape(TGIS_Shape _shape) {
        StringBuilder txt;
        TGIS_Point3D  ptg;

        txt = new StringBuilder();
        txt.append("Shape ").append(_shape.getUid()).append(" of ").append(_shape.getLayer().getName()).append("\n");
        txt.append(String.format(
            Locale.US, "Z: %.2f .. %.2f%n", _shape.getExtent3D().ZMin, _shape.getExtent3D().ZMax
        ));
        for (int i = 0; i < _shape.GetNumParts(); i++) {
            txt.append("\nPart ").append(i + 1);
            if (_shape.getShapeType() == TGIS_ShapeType.MultiPatch)
                txt.append(": ").append(PART_TYPES[_shape.GetPartType(i)]);
            txt.append("\n");
            for (int k = 0; k < _shape.GetPartSize(i); k++) {
                ptg = _shape.GetPoint3D(i, k);
                txt.append(String.format(Locale.US, "  %.2f, %.2f, %.2f%n", ptg.X, ptg.Y, ptg.Z));
            }
        }
        memInfo.setText(txt.toString());
        memInfo.setCaretPosition(0);
    }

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
            java.util.logging.Logger.getLogger(View3DUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(View3DUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(View3DUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(View3DUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new View3DUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private tatukgis.jdk.TGIS_ControlLegend GIS_Legend;
    private javax.swing.JButton btnBuildings;
    private javax.swing.JButton btnDrag;
    private javax.swing.JButton btnFullExtent;
    private javax.swing.JButton btnLines;
    private javax.swing.JButton btnMultiPatch;
    private javax.swing.JButton btnSelect;
    private javax.swing.JButton btnZoom;
    private javax.swing.JCheckBox chkRoofs;
    private javax.swing.JCheckBox chkTextures;
    private javax.swing.JCheckBox chkWalls;
    private javax.swing.JPanel grpBuildings;
    private javax.swing.JPanel grpData;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JTextArea memInfo;
    private javax.swing.JPanel pnlLeft;
    private javax.swing.JPanel pnlLeftTop;
    private javax.swing.JScrollPane scrInfo;
    private javax.swing.JSplitPane splMap;
    private javax.swing.JToolBar tlbMain;
    // End of variables declaration//GEN-END:variables
}
