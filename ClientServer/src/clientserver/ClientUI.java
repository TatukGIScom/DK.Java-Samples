/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * ClientServer sample - window of the client (Java Swing).
 *
 * The client sends commands to the server and shows received maps. It does not
 * use the Developer Kernel, the map is drawn by the server.
 * The network protocol is described in ServerUI.
 */
package clientserver;

import java.awt.Toolkit;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

/**
 * Main frame of the client.
 */
public class ClientUI extends javax.swing.JFrame {

    // time to wait for the server, in milliseconds
    private static final int CONNECT_TIMEOUT = 5000;
    private static final int READ_TIMEOUT    = 30000;

    private Socket          socket;
    private DataInputStream input;

    public ClientUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTop = new javax.swing.JPanel();
        pnlConnection = new javax.swing.JPanel();
        lblHost = new javax.swing.JLabel();
        edtHost = new javax.swing.JTextField();
        lblPort = new javax.swing.JLabel();
        edtPort = new javax.swing.JTextField();
        btnConnect = new javax.swing.JButton();
        btnDisconnect = new javax.swing.JButton();
        pnlCommand = new javax.swing.JPanel();
        lblCommand = new javax.swing.JLabel();
        cmbCommand = new javax.swing.JComboBox<>();
        btnSend = new javax.swing.JButton();
        scrImage = new javax.swing.JScrollPane();
        lblImage = new javax.swing.JLabel();
        scrLog = new javax.swing.JScrollPane();
        memLog = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ClientServer:Client - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });

        pnlTop.setLayout(new java.awt.GridLayout(2, 1, 0, 0));

        pnlConnection.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 4));

        lblHost.setText("Host");
        pnlConnection.add(lblHost);

        edtHost.setText("127.0.0.1");
        edtHost.setColumns(10);
        pnlConnection.add(edtHost);

        lblPort.setText("Port");
        pnlConnection.add(lblPort);

        edtPort.setText("9099");
        edtPort.setColumns(4);
        pnlConnection.add(edtPort);

        btnConnect.setText("Connect");
        btnConnect.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConnectActionPerformed(evt);
            }
        });
        pnlConnection.add(btnConnect);

        btnDisconnect.setText("Disconnect");
        btnDisconnect.setEnabled(false);
        btnDisconnect.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDisconnectActionPerformed(evt);
            }
        });
        pnlConnection.add(btnDisconnect);

        pnlTop.add(pnlConnection);

        pnlCommand.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 4));

        lblCommand.setText("Command");
        lblCommand.setEnabled(false);
        pnlCommand.add(lblCommand);

        cmbCommand.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Draw", "ZoomIn", "ZoomOut", "Quit" }));
        cmbCommand.setEnabled(false);
        pnlCommand.add(cmbCommand);

        btnSend.setText("Send command");
        btnSend.setEnabled(false);
        btnSend.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSendActionPerformed(evt);
            }
        });
        pnlCommand.add(btnSend);

        pnlTop.add(pnlCommand);

        getContentPane().add(pnlTop, java.awt.BorderLayout.NORTH);

        scrImage.setPreferredSize(new java.awt.Dimension(540, 270));

        lblImage.setText("");
        lblImage.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        scrImage.setViewportView(lblImage);

        getContentPane().add(scrImage, java.awt.BorderLayout.CENTER);

        memLog.setEditable(false);
        memLog.setRows(6);
        scrLog.setViewportView(memLog);

        getContentPane().add(scrLog, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        closeConnection();
    }//GEN-LAST:event_formWindowClosing

    /**
     * Enables controls which can be used in the current state.
     *
     * @param _busy true when the client waits for an answer
     */
    private void updateControls(boolean _busy) {
        boolean connected;

        connected = socket != null;
        btnConnect.setEnabled(!connected && !_busy);
        btnDisconnect.setEnabled(connected);
        lblCommand.setEnabled(connected);
        cmbCommand.setEnabled(connected);
        btnSend.setEnabled(connected && !_busy);
    }

    // -------------------------------------------------------------------------
    // connection
    // -------------------------------------------------------------------------

    private void btnConnectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConnectActionPerformed
        memLog.setText("");
        try {
            socket = new Socket();
            socket.setSoTimeout(READ_TIMEOUT);
            socket.connect(
                new InetSocketAddress(edtHost.getText().trim(), Integer.parseInt(edtPort.getText().trim())),
                CONNECT_TIMEOUT
            );
            input = new DataInputStream(socket.getInputStream());

            memLog.append("Connected to remote server\n");
            memLog.append("Server said -> " + readLine() + "\n");
        }
        catch (IOException | IllegalArgumentException ex) {
            closeConnection();
            showError(ex);
        }
        updateControls(false);
    }//GEN-LAST:event_btnConnectActionPerformed

    private void btnDisconnectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDisconnectActionPerformed
        disconnected();
    }//GEN-LAST:event_btnDisconnectActionPerformed

    private void disconnected() {
        if (socket == null) return;

        closeConnection();
        memLog.append("Disconnected from remote server\n");
        updateControls(false);
    }

    private void closeConnection() {
        try {
            if (socket != null)
                socket.close();
        }
        catch (IOException ex) {
            // already closed
        }
        socket = null;
        input = null;
    }

    private void showError(Throwable _ex) {
        JOptionPane.showMessageDialog(this, _ex.toString(), getTitle(), JOptionPane.ERROR_MESSAGE);
    }

    // -------------------------------------------------------------------------
    // commands
    // -------------------------------------------------------------------------

    /**
     * Sends the command. The answer is read in a background thread, because
     * drawing of the map takes some time.
     */
    private void btnSendActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSendActionPerformed
        final Socket          sck;
        final DataInputStream inp;
        final String          cmd;

        sck = socket;
        inp = input;
        cmd = cmbCommand.getSelectedItem().toString();

        updateControls(true);
        new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() throws Exception {
                sck.getOutputStream().write((cmd + "\r\n").getBytes(StandardCharsets.UTF_8));
                return readImage(inp);
            }

            @Override
            protected void done() {
                try {
                    lblImage.setIcon(get());
                    updateControls(false);
                }
                catch (InterruptedException ex) {
                    disconnected();
                }
                catch (ExecutionException ex) {
                    // end of data: the connection was closed after Quit
                    if (!(ex.getCause() instanceof EOFException) && sck == socket)
                        showError(ex.getCause());
                    disconnected();
                }
            }
        }.execute();
    }//GEN-LAST:event_btnSendActionPerformed

    /**
     * Reads the size of the image and the image.
     */
    private static ImageIcon readImage(DataInputStream _input) throws IOException {
        byte[] data;

        data = new byte[_input.readInt()];
        _input.readFully(data);
        return new ImageIcon(ImageIO.read(new ByteArrayInputStream(data)));
    }

    /**
     * Reads a line of text ended by CR LF.
     */
    private String readLine() throws IOException {
        ByteArrayOutputStream line;
        int                   b;

        line = new ByteArrayOutputStream();
        while ((b = input.read()) >= 0 && b != '\n') {
            if (b != '\r')
                line.write(b);
        }
        return line.toString("UTF-8");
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
            java.util.logging.Logger.getLogger(ClientUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ClientUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ClientUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ClientUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ClientUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnConnect;
    private javax.swing.JButton btnDisconnect;
    private javax.swing.JButton btnSend;
    private javax.swing.JComboBox<String> cmbCommand;
    private javax.swing.JTextField edtHost;
    private javax.swing.JTextField edtPort;
    private javax.swing.JLabel lblCommand;
    private javax.swing.JLabel lblHost;
    private javax.swing.JLabel lblImage;
    private javax.swing.JLabel lblPort;
    private javax.swing.JTextArea memLog;
    private javax.swing.JPanel pnlCommand;
    private javax.swing.JPanel pnlConnection;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JScrollPane scrImage;
    private javax.swing.JScrollPane scrLog;
    // End of variables declaration//GEN-END:variables
}
