/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * ClientServer sample - maps sent by the network (Java Swing).
 *
 * The server draws a map without any viewer window and sends the image to many
 * clients. The client does not use the Developer Kernel at all.
 * Start the server first; "New client" opens a window of the client. The client
 * can be also started alone, see ClientUI.
 *
 * What the sample shows:
 *   - Drawing a map on a bitmap with TGIS_ViewerBmp, see sendMap
 *   - Serving many clients at the same time; each connection has its own
 *     thread, see serveClient
 *   - Using the viewer from many threads: all operations on the viewer are done
 *     in the event dispatch thread, one at a time, see drawMap
 *
 * Network protocol (the same as in Delphi and .NET versions of the sample, so
 * a client and a server from different platforms work together):
 *   - port 9099 (TCP/IP), commands are lines of text ended by CR LF
 *   - after connection the server sends one line with a welcome text
 *   - DRAW, ZOOMIN, ZOOMOUT: the answer is the size of the image (4 bytes, the
 *     most significant byte first) and the image as a BMP file; an unknown
 *     command is the same as DRAW
 *   - QUIT: the server closes the connection
 *
 * Key TatukGIS classes and methods used:
 *   TGIS_ViewerBmp         - viewer which draws on a bitmap
 *   Open                   - opens a project
 *   ZoomIn, ZoomOut, Draw  - changes the scale, draws the map
 * =============================================================================
 */
package clientserver;

import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerBmp;

/**
 * Main frame of the server.
 */
public class ServerUI extends javax.swing.JFrame {

    // address and port of the server
    private static final String SERVER_HOST = "127.0.0.1";
    private static final int    SERVER_PORT = 9099;

    private ServerSocket server;

    // open connections, closed together with the server
    private final List<Socket> clients = Collections.synchronizedList(new ArrayList<Socket>());

    // viewer without a window, and the bitmap used by this viewer
    private BufferedImage  bitmap;
    private TGIS_ViewerBmp viewer;

    public ServerUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tlbMain = new javax.swing.JToolBar();
        btnNewClient = new javax.swing.JButton();
        scrLog = new javax.swing.JScrollPane();
        memLog = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ClientServer:Server - TatukGIS DK.Java Swing Sample");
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

        btnNewClient.setText("New client");
        btnNewClient.setFocusable(false);
        btnNewClient.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNewClientActionPerformed(evt);
            }
        });
        tlbMain.add(btnNewClient);

        getContentPane().add(tlbMain, java.awt.BorderLayout.NORTH);

        memLog.setEditable(false);
        memLog.setColumns(60);
        memLog.setRows(10);
        scrLog.setViewportView(memLog);

        getContentPane().add(scrLog, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        bitmap = new BufferedImage(320, 240, BufferedImage.TYPE_INT_RGB);
        viewer = new TGIS_ViewerBmp(bitmap);
        viewer.Open(TGIS_Utils.GisSamplesDataDirDownload() + "/World/Countries/Poland/DCW/poland.ttkproject");

        startServer();
    }//GEN-LAST:event_formWindowOpened

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        closeQuietly(server);
        synchronized (clients) {
            for (Socket client : clients)
                closeQuietly(client);
        }
    }//GEN-LAST:event_formWindowClosing

    private void btnNewClientActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNewClientActionPerformed
        ClientUI client;

        client = new ClientUI();
        client.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        client.setVisible(true);
    }//GEN-LAST:event_btnNewClientActionPerformed

    /**
     * Adds a line to the log. It can be called from any thread.
     */
    private void addMessage(final String _text) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                memLog.append(_text + "\n");
            }
        });
    }

    // -------------------------------------------------------------------------
    // network
    // -------------------------------------------------------------------------

    /**
     * Starts a thread which waits for clients.
     */
    private void startServer() {
        try {
            server = new ServerSocket(SERVER_PORT, 50, InetAddress.getByName(SERVER_HOST));
        }
        catch (IOException ex) {
            addMessage("Cannot start the server: " + ex.getMessage());
            return;
        }

        addMessage("Waiting for connection on " + SERVER_HOST + ":" + SERVER_PORT);
        startThread(new Runnable() {
            @Override
            public void run() {
                try {
                    while (true)
                        acceptClient(server.accept());
                }
                catch (IOException ex) {
                    // the server was closed
                }
            }
        });
    }

    private void acceptClient(final Socket _client) {
        clients.add(_client);
        startThread(new Runnable() {
            @Override
            public void run() {
                try {
                    serveClient(_client);
                }
                catch (IOException ex) {
                    addMessage("Connection lost");
                }
                finally {
                    clients.remove(_client);
                    closeQuietly(_client);
                }
            }
        });
    }

    private static void startThread(Runnable _task) {
        Thread thread;

        thread = new Thread(_task);
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Reads commands of one client and sends answers.
     */
    private void serveClient(Socket _client) throws IOException {
        BufferedReader   in;
        DataOutputStream out;
        String           cmd;

        in = new BufferedReader(new InputStreamReader(_client.getInputStream(), StandardCharsets.UTF_8));
        out = new DataOutputStream(_client.getOutputStream());

        addMessage("Client connected");
        out.write("Welcome to TatukGIS ClientServer demo\r\n".getBytes(StandardCharsets.UTF_8));

        while ((cmd = in.readLine()) != null) {
            cmd = cmd.trim().toUpperCase(Locale.ROOT);
            if (cmd.equals("QUIT")) {
                addMessage(cmd);
                break;
            }

            if (!cmd.equals("ZOOMIN") && !cmd.equals("ZOOMOUT"))
                cmd = "DRAW";
            addMessage(cmd);
            sendMap(out, cmd);
        }
    }

    // -------------------------------------------------------------------------
    // map
    // -------------------------------------------------------------------------

    /**
     * Sends the size of the image and the image.
     */
    private void sendMap(DataOutputStream _out, final String _cmd) throws IOException {
        final ByteArrayOutputStream image;

        image = new ByteArrayOutputStream();
        try {
            // clients share one viewer, so it is used only by one thread
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override
                public void run() {
                    drawMap(_cmd, image);
                }
            });
        }
        catch (InterruptedException ex) {
            throw new IOException(ex);
        }
        catch (InvocationTargetException ex) {
            throw new IOException(ex.getCause());
        }

        _out.writeInt(image.size());
        image.writeTo(_out);
        _out.flush();
    }

    /**
     * Executes the command and draws the map.
     */
    private void drawMap(String _cmd, ByteArrayOutputStream _image) {
        if (_cmd.equals("ZOOMIN"))
            viewer.ZoomIn();
        else if (_cmd.equals("ZOOMOUT"))
            viewer.ZoomOut();

        viewer.Draw();
        try {
            ImageIO.write(bitmap, "bmp", _image);
        }
        catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void closeQuietly(java.io.Closeable _object) {
        try {
            if (_object != null)
                _object.close();
        }
        catch (IOException ex) {
            // already closed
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
            java.util.logging.Logger.getLogger(ServerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ServerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ServerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ServerUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ServerUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnNewClient;
    private javax.swing.JTextArea memLog;
    private javax.swing.JScrollPane scrLog;
    private javax.swing.JToolBar tlbMain;
    // End of variables declaration//GEN-END:variables
}
