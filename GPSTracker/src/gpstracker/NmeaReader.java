/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * GPSTracker sample - reading of NMEA 0183 sentences from a port or a file.
 */
package gpstracker;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import javax.swing.SwingUtilities;

/**
 * Thread which reads sentences and reports positions.
 */
class NmeaReader extends Thread {

    /**
     * Receiver of data; methods are called in the event thread of Swing.
     */
    interface Listener {

        void sentenceRead(String _sentence);

        void positionChanged(GpsPosition _position);

        /**
         * @param _error null if all data was read or the reading was stopped
         */
        void readingFinished(Exception _error);
    }

    private final InputStream input;
    private final int         delay;
    private final Listener    listener;
    private final GpsPosition position = new GpsPosition();

    private volatile boolean stopped;

    /**
     * @param _delay milliseconds between positions of a file, 0 for a port
     */
    NmeaReader(InputStream _input, int _delay, Listener _listener) {
        super("NMEA reader");
        setDaemon(true);
        input = _input;
        delay = _delay;
        listener = _listener;
    }

    /**
     * Opens a serial port, also a virtual one of a Bluetooth or USB receiver.
     * Java has no classes for serial ports, but the system can open a port like
     * a file; its speed is set by a command of the system.
     *
     * @param _port COM3 on Windows, a device like /dev/ttyUSB0 on other systems
     */
    static InputStream openPort(String _port, int _baudRate) throws IOException {
        boolean windows;
        Process process;

        windows = System.getProperty("os.name").startsWith("Windows");
        if (windows)
            process = new ProcessBuilder(
                "mode.com", _port, "BAUD=" + _baudRate, "PARITY=N", "DATA=8", "STOP=1"
            ).start();
        else
            process = new ProcessBuilder("stty", "-F", _port, String.valueOf(_baudRate), "raw").start();
        try {
            if (process.waitFor() != 0)
                throw new IOException("Port not found: " + _port);
        }
        catch (InterruptedException ex) {
            throw new IOException(ex);
        }

        return new FileInputStream(new File(windows ? "\\\\.\\" + _port : _port));
    }

    /**
     * Stops the reading. A port is closed by the thread after the next sentence.
     */
    void stopReading() {
        stopped = true;
        interrupt();
    }

    @Override
    public void run() {
        Exception error;
        String    line;

        error = null;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.US_ASCII))) {
            line = reader.readLine();
            while (line != null && !stopped) {
                report(line.trim());
                line = reader.readLine();
            }
        }
        catch (InterruptedException ex) {
            // stopped
        }
        catch (IOException ex) {
            error = ex;
        }
        reportEnd(error);
    }

    private void report(final String _line) throws InterruptedException {
        final GpsPosition current;

        if (_line.isEmpty()) return;

        // the copy is not changed by next sentences
        current = position.parse(_line) ? position.clone() : null;
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (stopped) return;

                listener.sentenceRead(_line);
                if (current != null)
                    listener.positionChanged(current);
            }
        });
        if (current != null && delay > 0)
            sleep(delay);
    }

    private void reportEnd(final Exception _error) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (!stopped)
                    listener.readingFinished(_error);
            }
        });
    }
}
