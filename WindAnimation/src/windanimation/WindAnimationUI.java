/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * WindAnimation sample - animated wind on the map (Java Swing).
 *
 * What the sample shows:
 *   - Loading a raster layer as the background of the map
 *   - Writing a custom layer which draws an animation, see LayerWind
 *   - Loading wind data (U and V components) from a JSON file, simulation of
 *     particles moved by the wind, see WindEngine
 *   - Turning off the cache of the layer, so that it can be drawn alone
 *   - Refreshing only the topmost layer from a javax.swing.Timer; the
 *     background is not drawn again
 *
 * Key TatukGIS classes and methods used:
 *   TGIS_ViewerWnd                   - map viewer
 *   TGIS_ViewerWnd.InvalidateTopmost - draws again only layers without a cache
 *   TGIS_Layer.setCachedPaint        - false for the animated layer
 *   LayerWind                        - custom layer of this sample
 * =============================================================================
 */
package windanimation;

import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.Timer;
import tatukgis.jdk.TGIS_Utils;

/**
 * Main frame of the WindAnimation sample.
 */
public class WindAnimationUI extends javax.swing.JFrame {

    // time between two frames of the animation, in milliseconds
    private static final int TIMER_INTERVAL = 60;

    // advances the wind particles
    private Timer timer;

    public WindAnimationUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        GIS = new tatukgis.jdk.TGIS_ViewerWnd();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("WindAnimation - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });

        GIS.setPreferredSize(new java.awt.Dimension(800, 533));
        GIS.setAutoStyle(false);
        GIS.setDelayedUpdate(700);
        GIS.setProgressiveUpdate(100);
        GIS.setMode(2);
        getContentPane().add(GIS, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        LayerWind lv;

        // background
        GIS.Open(TGIS_Utils.GisSamplesDataDirDownload() + "/World/VisibleEarth/world_8km.jpg");

        // animated layer
        lv = new LayerWind();
        lv.setName("wind");
        lv.setCachedPaint(false);
        GIS.Add(lv);
        GIS.FullExtent();

        timer = new Timer(TIMER_INTERVAL, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent _e) {
                GIS.InvalidateTopmost();
            }
        });
        timer.start();
    }//GEN-LAST:event_formWindowOpened

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        if (timer != null)
            timer.stop();
    }//GEN-LAST:event_formWindowClosing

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
            java.util.logging.Logger.getLogger(WindAnimationUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(WindAnimationUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(WindAnimationUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(WindAnimationUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new WindAnimationUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    // End of variables declaration//GEN-END:variables
}
