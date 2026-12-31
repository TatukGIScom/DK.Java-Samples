/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * GPSTracker sample - tracking of a GPS receiver (Java Swing).
 *
 * The Java edition of DK has no component for GPS receivers, so NMEA 0183
 * sentences are read by classes of the sample. Without a receiver, use the
 * track delivered with the sample or any file with NMEA sentences.
 *
 * What the sample shows:
 *   - Reading a serial port in a background thread, see NmeaReader
 *   - Parsing GGA and RMC sentences, see GpsPosition
 *   - Recording a route as a line, only if the receiver moved more than the
 *     precision of the position
 *   - Adding points with names and labels made of two fields
 *   - Saving routes and points to KML files
 *   - Converting coordinates between WGS 84 and the map
 *
 * Key TatukGIS classes and methods used:
 *   TGIS_ViewerWnd            - map
 *   TGIS_LayerVector          - layers with routes and points
 *   TGIS_CSCoordinateSystem   - FromWGS and ToWGS convert coordinates
 *   TGIS_CSEllipsoid.Distance - distance of two positions in meters
 *   TGIS_ViewerWnd.SaveAll    - saves changes of all layers
 * =============================================================================
 */
package gpstracker;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import tatukgis.jdk.TGIS_CSEllipsoid;
import tatukgis.jdk.TGIS_Color;
import tatukgis.jdk.TGIS_FieldType;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_Lock;
import tatukgis.jdk.TGIS_Point;
import tatukgis.jdk.TGIS_Shape;
import tatukgis.jdk.TGIS_ShapeType;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerMode;
import tatukgis.rtl.TPoint;

/**
 * Main frame of the GPSTracker sample.
 */
public class GPSTrackerUI extends javax.swing.JFrame implements NmeaReader.Listener {

    // the first item of the list of ports
    private static final int SAMPLE_TRACK = 0;

    // milliseconds between positions of a file
    private static final int FILE_DELAY = 50;

    // zoom to the first position, as a part of the whole map
    private static final double FIRST_ZOOM = 30;

    // number of lines of the log
    private static final int LOG_LINES = 200;

    private final File outFolder = new File(System.getProperty("java.io.tmpdir"), "GPSTracker");

    private NmeaReader reader;

    private TGIS_LayerVector routes;
    private TGIS_LayerVector points;

    // the last recorded position in WGS 84, the last position on the map
    private TGIS_Point lastRecorded;
    private TGIS_Point lastPosition;

    // the route which is recorded
    private TGIS_Shape route;

    public GPSTrackerUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tlbMain = new javax.swing.JToolBar();
        btnFullExtent = new javax.swing.JButton();
        btnZoom = new javax.swing.JButton();
        btnDrag = new javax.swing.JButton();
        sepSave = new javax.swing.JToolBar.Separator();
        btnSave = new javax.swing.JButton();
        btnRecord = new javax.swing.JToggleButton();
        pnlLeft = new javax.swing.JPanel();
        pnlLeftTop = new javax.swing.JPanel();
        grpSource = new javax.swing.JPanel();
        lblPort = new javax.swing.JLabel();
        cmbPort = new javax.swing.JComboBox<>();
        lblBaud = new javax.swing.JLabel();
        cmbBaud = new javax.swing.JComboBox<>();
        btnFile = new javax.swing.JButton();
        btnConnect = new javax.swing.JButton();
        grpPosition = new javax.swing.JPanel();
        lblLatitudeName = new javax.swing.JLabel();
        lblLatitude = new javax.swing.JLabel();
        lblLongitudeName = new javax.swing.JLabel();
        lblLongitude = new javax.swing.JLabel();
        lblAltitudeName = new javax.swing.JLabel();
        lblAltitude = new javax.swing.JLabel();
        lblSpeedName = new javax.swing.JLabel();
        lblSpeed = new javax.swing.JLabel();
        lblCourseName = new javax.swing.JLabel();
        lblCourse = new javax.swing.JLabel();
        lblTimeName = new javax.swing.JLabel();
        lblTime = new javax.swing.JLabel();
        lblSatellitesName = new javax.swing.JLabel();
        lblSatellites = new javax.swing.JLabel();
        lblPrecisionName = new javax.swing.JLabel();
        lblPrecision = new javax.swing.JLabel();
        grpPoint = new javax.swing.JPanel();
        edtPoint = new javax.swing.JTextField();
        btnAdd = new javax.swing.JButton();
        scrLog = new javax.swing.JScrollPane();
        memLog = new javax.swing.JTextArea();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();
        lblStatus = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("GPSTracker - TatukGIS DK.Java Swing Sample");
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
        tlbMain.add(sepSave);

        btnSave.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/Save.png"))); // NOI18N
        btnSave.setToolTipText("Save routes and points");
        btnSave.setFocusable(false);
        btnSave.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnSave.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });
        tlbMain.add(btnSave);

        btnRecord.setText("Record route");
        btnRecord.setToolTipText("Turn on/off recording of the route");
        btnRecord.setFocusable(false);
        btnRecord.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRecordActionPerformed(evt);
            }
        });
        tlbMain.add(btnRecord);

        getContentPane().add(tlbMain, java.awt.BorderLayout.NORTH);

        pnlLeft.setPreferredSize(new java.awt.Dimension(280, 600));
        pnlLeft.setLayout(new java.awt.BorderLayout(0, 0));

        pnlLeftTop.setLayout(new javax.swing.BoxLayout(pnlLeftTop, javax.swing.BoxLayout.Y_AXIS));

        grpSource.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Receiver"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpSource.setLayout(new java.awt.GridLayout(0, 2, 6, 6));

        lblPort.setText("Port");
        grpSource.add(lblPort);

        cmbPort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Sample track", "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9", "COM10" }));
        cmbPort.setEditable(true);
        cmbPort.setToolTipText("The track of the sample, a port, or a file with NMEA sentences");
        grpSource.add(cmbPort);

        lblBaud.setText("Baud rate");
        grpSource.add(lblBaud);

        cmbBaud.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1200", "2400", "4800", "9600", "19200" }));
        cmbBaud.setSelectedIndex(2);
        cmbBaud.setToolTipText("Speed of a serial port");
        grpSource.add(cmbBaud);

        btnFile.setText("NMEA file...");
        btnFile.setToolTipText("Select a file with NMEA sentences");
        btnFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFileActionPerformed(evt);
            }
        });
        grpSource.add(btnFile);

        btnConnect.setText("Connect");
        btnConnect.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConnectActionPerformed(evt);
            }
        });
        grpSource.add(btnConnect);

        pnlLeftTop.add(grpSource);

        grpPosition.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Position"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpPosition.setLayout(new java.awt.GridLayout(0, 2, 6, 6));

        lblLatitudeName.setText("Latitude");
        grpPosition.add(lblLatitudeName);

        lblLatitude.setText("-");
        grpPosition.add(lblLatitude);

        lblLongitudeName.setText("Longitude");
        grpPosition.add(lblLongitudeName);

        lblLongitude.setText("-");
        grpPosition.add(lblLongitude);

        lblAltitudeName.setText("Altitude");
        grpPosition.add(lblAltitudeName);

        lblAltitude.setText("-");
        grpPosition.add(lblAltitude);

        lblSpeedName.setText("Speed");
        grpPosition.add(lblSpeedName);

        lblSpeed.setText("-");
        grpPosition.add(lblSpeed);

        lblCourseName.setText("Course");
        grpPosition.add(lblCourseName);

        lblCourse.setText("-");
        grpPosition.add(lblCourse);

        lblTimeName.setText("Time (UTC)");
        grpPosition.add(lblTimeName);

        lblTime.setText("-");
        grpPosition.add(lblTime);

        lblSatellitesName.setText("Satellites");
        grpPosition.add(lblSatellitesName);

        lblSatellites.setText("-");
        grpPosition.add(lblSatellites);

        lblPrecisionName.setText("Precision");
        grpPosition.add(lblPrecisionName);

        lblPrecision.setText("-");
        grpPosition.add(lblPrecision);

        pnlLeftTop.add(grpPosition);

        grpPoint.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Point at the last position"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpPoint.setLayout(new java.awt.GridLayout(0, 1, 0, 6));

        edtPoint.setText("Point 1");
        edtPoint.setToolTipText("Type point name here and press Add");
        edtPoint.setEnabled(false);
        grpPoint.add(edtPoint);

        btnAdd.setText("Add point");
        btnAdd.setEnabled(false);
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        grpPoint.add(btnAdd);

        pnlLeftTop.add(grpPoint);

        pnlLeft.add(pnlLeftTop, java.awt.BorderLayout.NORTH);

        memLog.setEditable(false);
        memLog.setFont(new java.awt.Font("Monospaced", 0, 11)); // NOI18N
        scrLog.setViewportView(memLog);

        pnlLeft.add(scrLog, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlLeft, java.awt.BorderLayout.WEST);

        GIS.setPreferredSize(new java.awt.Dimension(740, 600));
        GIS.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseMoved(java.awt.event.MouseEvent evt) {
                GISMouseMoved(evt);
            }
        });
        GIS.addMouseWheelListener(new java.awt.event.MouseWheelListener() {
            public void mouseWheelMoved(java.awt.event.MouseWheelEvent evt) {
                GISMouseWheelMoved(evt);
            }
        });
        getContentPane().add(GIS, java.awt.BorderLayout.CENTER);

        lblStatus.setText(" ");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        getContentPane().add(lblStatus, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        outFolder.mkdirs();

        GIS.Lock();
        try {
            GIS.Open(TGIS_Utils.GisSamplesDataDirDownload() + "World/WorldDCW/world.shp");

            // new files are made on save; styles saved in files are not used
            routes = createLayer("routes");
            GIS.Add(routes);
            routes.setIgnoreShapeParams(true);
            routes.getParams().getLine().setColor(TGIS_Color.getRed());
            routes.getParams().getLine().setWidth(30);
            addField(routes, "Date");

            points = createLayer("points");
            GIS.Add(points);
            points.setIgnoreShapeParams(true);
            points.getParams().getMarker().setColor(TGIS_Color.getRed());
            points.getParams().getLabels().setValue("{Name}<br><i>{Date}</i>");
            addField(points, "Name");
            addField(points, "Date");
        }
        catch (Exception ex) {
            showError(ex);
        }
        finally {
            GIS.Unlock();
        }
        lblStatus.setText("Select a receiver and press Connect. Files are saved in " + outFolder);
    }//GEN-LAST:event_formWindowOpened

    private TGIS_LayerVector createLayer(String _name) {
        return (TGIS_LayerVector) TGIS_Utils.GisCreateLayer(_name, new File(outFolder, _name + ".kml").getPath());
    }

    private static void addField(TGIS_LayerVector _layer, String _name) {
        if (_layer.FindField(_name) < 0)
            _layer.AddField(_name, TGIS_FieldType.String, 20, 0);
    }

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        disconnect();
        if (GIS.MustSave() && JOptionPane.showConfirmDialog(
            this, "Save all unsaved work?", "GPSTracker", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
            save();
    }//GEN-LAST:event_formWindowClosing

    private void showError(Exception _ex) {
        JOptionPane.showMessageDialog(this, _ex.toString(), "GPSTracker", JOptionPane.ERROR_MESSAGE);
    }

    // -------------------------------------------------------------------------
    // receiver
    // -------------------------------------------------------------------------

    private void btnFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFileActionPerformed
        JFileChooser dlg;

        dlg = new JFileChooser();
        dlg.setFileFilter(new FileNameExtensionFilter("NMEA sentences", "nmea", "txt", "log"));
        if (dlg.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
            cmbPort.setSelectedItem(dlg.getSelectedFile().getPath());
    }//GEN-LAST:event_btnFileActionPerformed

    private void btnConnectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConnectActionPerformed
        InputStream input;
        String      port;
        int         delay;

        if (reader != null) {
            disconnect();
            lblStatus.setText("Disconnected");
            return;
        }

        port = cmbPort.getSelectedItem().toString().trim();
        delay = FILE_DELAY;
        try {
            if (cmbPort.getSelectedIndex() == SAMPLE_TRACK)
                input = getClass().getResourceAsStream("/resources/track.nmea");
            else if (new File(port).isFile())
                input = new FileInputStream(port);
            else {
                input = NmeaReader.openPort(port, Integer.parseInt(cmbBaud.getSelectedItem().toString()));
                delay = 0;
            }
        }
        catch (IOException ex) {
            showError(ex);
            return;
        }

        lastRecorded = null;
        lastPosition = null;
        memLog.setText("");
        reader = new NmeaReader(input, delay, this);
        reader.start();
        btnConnect.setText("Disconnect");
        lblStatus.setText("Connected: " + port);
    }//GEN-LAST:event_btnConnectActionPerformed

    private void disconnect() {
        if (reader != null)
            reader.stopReading();
        reader = null;
        route = null;
        btnConnect.setText("Connect");
    }

    @Override
    public void sentenceRead(String _sentence) {
        if (memLog.getLineCount() > LOG_LINES)
            memLog.setText("");
        memLog.append(_sentence + "\n");
        memLog.setCaretPosition(memLog.getDocument().getLength());
    }

    @Override
    public void readingFinished(Exception _error) {
        disconnect();
        lblStatus.setText(_error == null ? "End of data" : "Error: " + _error);
    }

    @Override
    public void positionChanged(GpsPosition _position) {
        TGIS_Point ptg;
        boolean    first;

        lblLatitude.setText(TGIS_Utils.GisLatitudeToStr(_position.getLatitude()));
        lblLongitude.setText(TGIS_Utils.GisLongitudeToStr(_position.getLongitude()));
        lblAltitude.setText(String.format(Locale.US, "%.1f m", _position.getAltitude()));
        lblSpeed.setText(String.format(Locale.US, "%.1f km/h", _position.getSpeed()));
        lblCourse.setText(String.format(Locale.US, "%.0f deg", _position.getCourse()));
        lblTime.setText(_position.getTime());
        lblSatellites.setText(String.valueOf(_position.getSatellites()));
        lblPrecision.setText(String.format(Locale.US, "%.1f m", _position.getPrecision()));

        first = lastPosition == null;
        ptg = TGIS_Utils.GisPoint(_position.getLongitude(), _position.getLatitude());
        lastPosition = GIS.getCS().FromWGS(ptg);
        edtPoint.setEnabled(true);
        btnAdd.setEnabled(true);

        if (first) {
            GIS.FullExtent();
            GIS.setZoom(FIRST_ZOOM * GIS.getZoom());
            GIS.setCenter(lastPosition);
        }
        if (btnRecord.isSelected())
            record(ptg, _position.getPrecision());
    }

    // -------------------------------------------------------------------------
    // recording
    // -------------------------------------------------------------------------

    private static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    /**
     * Adds a position to the route.
     *
     * @param _ptg position in WGS 84, in radians
     */
    private void record(TGIS_Point _ptg, double _precision) {
        TGIS_CSEllipsoid ellipsoid;

        // a receiver which does not move still gives different positions
        ellipsoid = TGIS_Utils.getCSGeographicCoordinateSystemList().ByEPSG(4326).getDatum().getEllipsoid();
        if (route != null && ellipsoid.Distance(_ptg, lastRecorded) < _precision) return;

        if (route == null) {
            route = routes.CreateShape(TGIS_ShapeType.Arc);
            route.AddPart();
        }
        route.Lock(TGIS_Lock.Extent);
        route.AddPoint(lastPosition);
        route.Unlock();
        route.SetField("Date", now());
        lastRecorded = _ptg;

        GIS.setCenter(lastPosition);
    }

    private void btnRecordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRecordActionPerformed
        // the next recording is a new route
        route = null;
    }//GEN-LAST:event_btnRecordActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        TGIS_Shape shp;

        shp = points.CreateShape(TGIS_ShapeType.Point);
        shp.Lock(TGIS_Lock.Extent);
        shp.AddPart();
        shp.AddPoint(lastPosition);
        shp.Unlock();
        shp.SetField("Name", edtPoint.getText());
        shp.SetField("Date", now());

        edtPoint.setText("Point " + (points.GetLastUid() + 1));
        GIS.setCenter(lastPosition);
        GIS.InvalidateWholeMap();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        save();
    }//GEN-LAST:event_btnSaveActionPerformed

    private void save() {
        // saved shapes are read again, so the recording is continued in a new one
        route = null;
        try {
            GIS.SaveAll();
            lblStatus.setText("Saved in " + outFolder);
        }
        catch (Exception ex) {
            showError(ex);
        }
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

    private void GISMouseMoved(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_GISMouseMoved
        TGIS_Point ptg;

        if (GIS.getIsEmpty()) return;

        // places outside the world have no coordinates
        ptg = GIS.getCS().ToWGS(GIS.ScreenToMap(new TPoint(evt.getX(), evt.getY())));
        if (Math.abs(ptg.X) <= Math.PI && Math.abs(ptg.Y) <= Math.PI / 2)
            lblStatus.setText(TGIS_Utils.GisLongitudeToStr(ptg.X) + " : " + TGIS_Utils.GisLatitudeToStr(ptg.Y));
        else
            lblStatus.setText(" ");
    }//GEN-LAST:event_GISMouseMoved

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
            java.util.logging.Logger.getLogger(GPSTrackerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(GPSTrackerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(GPSTrackerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(GPSTrackerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new GPSTrackerUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnConnect;
    private javax.swing.JButton btnDrag;
    private javax.swing.JButton btnFile;
    private javax.swing.JButton btnFullExtent;
    private javax.swing.JToggleButton btnRecord;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnZoom;
    private javax.swing.JComboBox<String> cmbBaud;
    private javax.swing.JComboBox<String> cmbPort;
    private javax.swing.JTextField edtPoint;
    private javax.swing.JPanel grpPoint;
    private javax.swing.JPanel grpPosition;
    private javax.swing.JPanel grpSource;
    private javax.swing.JLabel lblAltitude;
    private javax.swing.JLabel lblAltitudeName;
    private javax.swing.JLabel lblBaud;
    private javax.swing.JLabel lblCourse;
    private javax.swing.JLabel lblCourseName;
    private javax.swing.JLabel lblLatitude;
    private javax.swing.JLabel lblLatitudeName;
    private javax.swing.JLabel lblLongitude;
    private javax.swing.JLabel lblLongitudeName;
    private javax.swing.JLabel lblPort;
    private javax.swing.JLabel lblPrecision;
    private javax.swing.JLabel lblPrecisionName;
    private javax.swing.JLabel lblSatellites;
    private javax.swing.JLabel lblSatellitesName;
    private javax.swing.JLabel lblSpeed;
    private javax.swing.JLabel lblSpeedName;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTime;
    private javax.swing.JLabel lblTimeName;
    private javax.swing.JTextArea memLog;
    private javax.swing.JPanel pnlLeft;
    private javax.swing.JPanel pnlLeftTop;
    private javax.swing.JScrollPane scrLog;
    private javax.swing.JToolBar.Separator sepSave;
    private javax.swing.JToolBar tlbMain;
    // End of variables declaration//GEN-END:variables
}
