/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * PrintPdf sample - printing a map to a PDF file (Java Swing).
 *
 * What the sample shows - five ways to make a PDF file, see printPdf:
 *   GIS.PrintPdf()       the map of the viewer, the shortest way
 *   Standard print       standard page of TGIS_PrintManager
 *   Print a template     page defined in a template file (*.tpl) with the map,
 *                        legend, scale and texts
 *   Use PrintPage event  page drawn by the application, see printPage
 *   Multi-page print     each page is prepared in another way,
 *                        see beforePrintPage
 *
 * Key TatukGIS classes used:
 *   TGIS_ViewerWnd.PrintPdf   - prints the viewer to a PDF file
 *   TGIS_PrintManager         - prints pages; DrawMap and DrawControl put the
 *                               map and controls at any place of the page
 *   TGIS_TemplatePrint        - template of a page
 *   TGIS_PrinterAbstract      - size and resolution of the page, page number
 *   TGIS_RendererAbstract     - drawing on the page: Canvas... methods
 *
 * All PrintPdf methods can also write to a stream (TStream) instead of a file.
 * =============================================================================
 */
package printpdf;

import RemObjects.Elements.System.VarParameter;
import java.awt.Toolkit;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import tatukgis.jdk.TGIS_BrushStyle;
import tatukgis.jdk.TGIS_Color;
import tatukgis.jdk.TGIS_PenStyle;
import tatukgis.jdk.TGIS_PrintManager;
import tatukgis.jdk.TGIS_PrintPageEvent;
import tatukgis.jdk.TGIS_PrintPageEventArgs;
import tatukgis.jdk.TGIS_PrinterAbstract;
import tatukgis.jdk.TGIS_RendererAbstract;
import tatukgis.jdk.TGIS_TemplatePrint;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerMode;
import tatukgis.rtl.TPoint;
import tatukgis.rtl.TRect;

/**
 * Main frame of the PrintPdf sample.
 */
public class PrintPdfUI extends javax.swing.JFrame {

    // size of the A4 page in points; 1 point = 1/72 of an inch
    private static final float PAGE_WIDTH  = (float) (210 * 72 / 25.4);
    private static final float PAGE_HEIGHT = (float) (297 * 72 / 25.4);

    // the last file
    private File pdfFile;

    public PrintPdfUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bgMethod = new javax.swing.ButtonGroup();
        tlbMain = new javax.swing.JToolBar();
        btnFullExtent = new javax.swing.JButton();
        btnZoom = new javax.swing.JButton();
        btnDrag = new javax.swing.JButton();
        pnlLeft = new javax.swing.JPanel();
        grpMethod = new javax.swing.JPanel();
        rbViewer = new javax.swing.JRadioButton();
        rbStandard = new javax.swing.JRadioButton();
        rbTemplate = new javax.swing.JRadioButton();
        rbPrintPage = new javax.swing.JRadioButton();
        rbMultiPage = new javax.swing.JRadioButton();
        pnlPrint = new javax.swing.JPanel();
        btnPrint = new javax.swing.JButton();
        splMain = new javax.swing.JSplitPane();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();
        GIS_Scale = new tatukgis.jdk.TGIS_ControlScale();
        GIS_Legend = new tatukgis.jdk.TGIS_ControlLegend();
        lblStatus = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("PrintPdf - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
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

        pnlLeft.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        pnlLeft.setLayout(new java.awt.BorderLayout(0, 8));

        grpMethod.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Method"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpMethod.setLayout(new java.awt.GridLayout(5, 1, 0, 6));

        bgMethod.add(rbViewer);
        rbViewer.setText("GIS.PrintPdf()");
        rbViewer.setSelected(true);
        grpMethod.add(rbViewer);

        bgMethod.add(rbStandard);
        rbStandard.setText("Standard print");
        grpMethod.add(rbStandard);

        bgMethod.add(rbTemplate);
        rbTemplate.setText("Print a template");
        grpMethod.add(rbTemplate);

        bgMethod.add(rbPrintPage);
        rbPrintPage.setText("Use PrintPage event");
        grpMethod.add(rbPrintPage);

        bgMethod.add(rbMultiPage);
        rbMultiPage.setText("Multi-page print");
        grpMethod.add(rbMultiPage);

        pnlLeft.add(grpMethod, java.awt.BorderLayout.NORTH);

        pnlPrint.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 0));

        btnPrint.setText("Print...");
        btnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrintActionPerformed(evt);
            }
        });
        pnlPrint.add(btnPrint);

        pnlLeft.add(pnlPrint, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlLeft, java.awt.BorderLayout.WEST);

        splMain.setResizeWeight(1.0);

        GIS.setPreferredSize(new java.awt.Dimension(620, 540));

        GIS_Scale.setGIS_Viewer(GIS);
        GIS.add(GIS_Scale);
        GIS_Scale.setBounds(20, 20, 185, 40);

        splMain.setLeftComponent(GIS);

        GIS_Legend.setPreferredSize(new java.awt.Dimension(200, 540));
        GIS_Legend.setGIS_Viewer(GIS);
        splMain.setRightComponent(GIS_Legend);

        getContentPane().add(splMain, java.awt.BorderLayout.CENTER);

        lblStatus.setText(" ");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        getContentPane().add(lblStatus, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        GIS.Open(TGIS_Utils.GisSamplesDataDirDownload() + "/World/Countries/Poland/DCW/poland.ttkproject");
    }//GEN-LAST:event_formWindowOpened

    private void btnFullExtentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFullExtentActionPerformed
        GIS.FullExtent();
    }//GEN-LAST:event_btnFullExtentActionPerformed

    private void btnZoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnZoomActionPerformed
        GIS.setMode(TGIS_ViewerMode.Zoom);
    }//GEN-LAST:event_btnZoomActionPerformed

    private void btnDragActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDragActionPerformed
        GIS.setMode(TGIS_ViewerMode.Drag);
    }//GEN-LAST:event_btnDragActionPerformed

    private void btnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintActionPerformed
        JFileChooser dialog;
        String       path;

        dialog = new JFileChooser();
        dialog.setDialogTitle("Select a file");
        dialog.setFileFilter(new FileNameExtensionFilter("Pdf File (*.pdf)", "pdf"));
        if (pdfFile != null)
            dialog.setSelectedFile(pdfFile);
        if (dialog.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        path = dialog.getSelectedFile().getPath();
        if (!path.toLowerCase().endsWith(".pdf"))
            path = path + ".pdf";
        pdfFile = new File(path);

        printPdf(path);
    }//GEN-LAST:event_btnPrintActionPerformed

    /**
     * Prints the map to the file with the selected method.
     */
    private void printPdf(String _path) {
        TGIS_PrintManager pm;

        if (rbViewer.isSelected()) {
            GIS.PrintPdf(_path, PAGE_WIDTH, PAGE_HEIGHT);
        }
        else {
            pm = new TGIS_PrintManager();

            if (rbTemplate.isSelected()) {
                pm.setTemplate(createTemplate(0, "Title", "Copyright"));
            }
            else if (rbPrintPage.isSelected()) {
                // the page is drawn by the application
                pm.setPrintPageEvent(printPageEvent);
            }
            else if (rbMultiPage.isSelected()) {
                // defines the way a page will be printed
                pm.setBeforePrintPageEvent(new TGIS_PrintPageEvent() {
                    @Override
                    public void Invoke(Object _sender, TGIS_PrintPageEventArgs _e) {
                        beforePrintPage(_e);
                    }
                });
            }
            // otherwise standard print

            pm.PrintPdf(GIS, _path, PAGE_WIDTH, PAGE_HEIGHT);
        }

        lblStatus.setText(_path);
    }

    /**
     * Template with the map, scale and legend of this window.
     *
     * @param _scale scale of the map, 0 to fit the visible extent
     */
    private TGIS_TemplatePrint createTemplate(double _scale, String _title, String _text) {
        TGIS_TemplatePrint tp;

        tp = new TGIS_TemplatePrint();
        tp.setTemplatePath(TGIS_Utils.GisSamplesDataDirDownload() + "/Samples/PrintTemplate/printtemplate.tpl");
        tp.setGIS_Viewer(1, GIS);
        tp.setGIS_ViewerExtent(1, GIS.getVisibleExtent());
        tp.setGIS_ViewerScale(1, _scale);
        tp.setGIS_Scale(1, GIS_Scale);
        tp.setGIS_Legend(1, GIS_Legend);
        tp.setText(1, _title);
        tp.setText(2, _text);
        return tp;
    }

    // -------------------------------------------------------------------------
    // print events
    // -------------------------------------------------------------------------

    private final TGIS_PrintPageEvent printPageEvent = new TGIS_PrintPageEvent() {
        @Override
        public void Invoke(Object _sender, TGIS_PrintPageEventArgs _e) {
            printPage(_e);
        }
    };

    /**
     * Prepares each page of a multi-page print in another way.
     */
    private void beforePrintPage(TGIS_PrintPageEventArgs _e) {
        TGIS_PrintManager pm;
        int               page;

        pm = _e.getPrintManager();
        page = pm.getPrinter().getPageNumber();

        switch (page) {
            case 1: // page drawn by the application
                pm.setTemplate(null);
                pm.setPrintPageEvent(printPageEvent);
                break;
            case 2: // standard print
                pm.setTemplate(null);
                pm.setPrintPageEvent(null);
                break;
            case 3: // template
                pm.setTemplate(createTemplate(GIS.getScaleAsFloat(), "Page " + page, "Printed with a template"));
                pm.setPrintPageEvent(null);
                break;
        }

        _e.setLastPage(page >= 3);
    }

    /**
     * Draws the page: map with the scale on the left and the legend on the right.
     */
    private void printPage(TGIS_PrintPageEventArgs _e) {
        TGIS_PrintManager     pm;
        TGIS_PrinterAbstract  pr;
        TGIS_RendererAbstract rd;
        VarParameter<Double>  scale;
        TPoint                size;
        int                   l, t, w, h;
        int                   shadow;
        int                   mapWidth;

        pm = _e.getPrintManager();
        pr = pm.getPrinter();
        rd = pr.getRenderer();
        shadow = inch(0.1, pr);

        // right panel: legend
        w = inch(2.0, pr);
        l = pr.getPageWidth() - w;
        t = inch(0.5, pr);
        h = pr.getPageHeight() - t;
        drawPanel(pr, rd, l, t, w, h, shadow);
        pm.DrawControl(GIS_Legend, rect(l - shadow + 1, t - shadow + 1, w - 2, h - 2));

        // left panel: map
        l = shadow;
        w = pr.getPageWidth() - l - w - inch(0.2, pr);
        drawPanel(pr, rd, l, t, w, h, shadow);
        scale = new VarParameter<>();
        scale.Value = 0.0;
        pm.DrawMap(GIS, GIS.getExtent(), rect(l - shadow + 1, t - shadow + 1, w - 2, h - 2), scale);
        mapWidth = w;

        // scale
        pm.DrawControl(GIS_Scale, rect(
            l - shadow + inch(0.5, pr), t - shadow + h - inch(1.0, pr), inch(3.0, pr), inch(0.5, pr)
        ));

        // page number
        rd.getCanvasBrush().Color = TGIS_Color.getWhite();
        rd.getCanvasFont().Color = TGIS_Color.getBlack();
        rd.getCanvasFont().Size = 12;
        drawText(rd, "Page " + pr.getPageNumber(), inch(0.5, pr), t + inch(0.5, pr), false);

        // title
        pm.setTitle("Print Title");
        rd.getCanvasFont().Assign(pm.getTitleFont());
        size = drawText(rd, pm.getTitle(), l + mapWidth / 2, t + inch(0.5, pr), true);

        // subtitle
        pm.setSubtitle("Print Subtitle");
        rd.getCanvasFont().Assign(pm.getSubtitleFont());
        drawText(rd, pm.getSubtitle(), l + mapWidth / 2, t + inch(0.65, pr) + size.Y, true);

        // this method is called for each page until LastPage is set
        _e.setLastPage(pr.getPageNumber() >= 2);
    }

    /**
     * Draws a white panel with a black frame and a gray shadow.
     */
    private static void drawPanel(
        TGIS_PrinterAbstract  _pr,
        TGIS_RendererAbstract _rd,
        int                   _left,
        int                   _top,
        int                   _width,
        int                   _height,
        int                   _shadow
    ) {
        _rd.getCanvasBrush().Color = TGIS_Color.getGray();
        _rd.getCanvasBrush().Style = TGIS_BrushStyle.Solid;
        _rd.getCanvasPen().Style = TGIS_PenStyle.Clear;
        _rd.CanvasDrawRectangle(rect(_left, _top, _width, _height));

        _rd.getCanvasBrush().Color = TGIS_Color.getWhite();
        _rd.getCanvasPen().Color = TGIS_Color.getBlack();
        _rd.getCanvasPen().Style = TGIS_PenStyle.Solid;
        _rd.getCanvasPen().Width = _rd.TwipsToPoints(20);
        _rd.CanvasDrawRectangle(rect(_left - _shadow, _top - _shadow, _width, _height));
    }

    /**
     * Draws a text with the current font.
     *
     * @return size of the text
     */
    private static TPoint drawText(
        TGIS_RendererAbstract _rd,
        String                _text,
        int                   _x,
        int                   _y,
        boolean               _centered
    ) {
        TPoint size;

        size = _rd.CanvasTextExtent(_text);
        _rd.CanvasDrawText(rect(_centered ? _x - size.X / 2 : _x, _y, size.X, size.Y), _text);
        return size;
    }

    private static TRect rect(int _left, int _top, int _width, int _height) {
        TRect result;

        result = new TRect();
        result.Left   = _left;
        result.Top    = _top;
        result.Right  = _left + _width;
        result.Bottom = _top + _height;
        return result;
    }

    /**
     * Inches to pixels of the printer.
     */
    private static int inch(double _value, TGIS_PrinterAbstract _pr) {
        return (int) Math.round(_value * _pr.getPPI());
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
            java.util.logging.Logger.getLogger(PrintPdfUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PrintPdfUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PrintPdfUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PrintPdfUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PrintPdfUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private tatukgis.jdk.TGIS_ControlLegend GIS_Legend;
    private tatukgis.jdk.TGIS_ControlScale GIS_Scale;
    private javax.swing.ButtonGroup bgMethod;
    private javax.swing.JButton btnDrag;
    private javax.swing.JButton btnFullExtent;
    private javax.swing.JButton btnPrint;
    private javax.swing.JButton btnZoom;
    private javax.swing.JPanel grpMethod;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JPanel pnlLeft;
    private javax.swing.JPanel pnlPrint;
    private javax.swing.JRadioButton rbMultiPage;
    private javax.swing.JRadioButton rbPrintPage;
    private javax.swing.JRadioButton rbStandard;
    private javax.swing.JRadioButton rbTemplate;
    private javax.swing.JRadioButton rbViewer;
    private javax.swing.JSplitPane splMain;
    private javax.swing.JToolBar tlbMain;
    // End of variables declaration//GEN-END:variables
}
