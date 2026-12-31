/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * Simulation of particles moved by the wind.
 *
 * The wind is a grid of vectors: U (to the east) and V (to the north) in m/s,
 * one vector for each degree of longitude and latitude. In each frame:
 *   - particles which are too old, or outside of the map, start again at
 *     a random place of the visible extent
 *   - the wind at the place of a particle is interpolated from the grid
 *   - the particle is moved by the wind; the length of the move depends on the
 *     visible extent, so the animation looks the same at each zoom
 *   - the color of the particle depends on the speed of the wind
 *
 * Key TatukGIS classes used:
 *   TGIS_JSONObject, TGIS_JSONArray - reading of a JSON file
 *   TGIS_RendererAbstract           - drawing
 */
package windanimation;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Random;
import tatukgis.jdk.TGIS_Color;
import tatukgis.jdk.TGIS_Extent;
import tatukgis.jdk.TGIS_JSONArray;
import tatukgis.jdk.TGIS_JSONObject;
import tatukgis.jdk.TGIS_RendererAbstract;
import tatukgis.rtl.TRect;

public class WindEngine {

    // particles outside of the map by more than this margin start again, pixels
    private static final int MARGIN = 10;

    // colors for speeds of the wind in m/s
    private static final float[]   SPEEDS = { 0, 2, 5, 8, 12, 17 };
    private static final int[][]   COLORS = {
        { 30, 50, 90 },   // dark blue
        { 30, 144, 255 }, // light blue
        { 0, 250, 154 },  // green
        { 255, 255, 0 },  // yellow
        { 255, 140, 0 },  // orange
        { 220, 20, 60 }   // red
    };

    private static class Particle {
        double lon, lat;   // position on the map
        float  oldX, oldY; // previous position on the screen
        float  x, y;       // current position on the screen
        float  speed;
        int    age, maxAge;
    }

    private final Random     random = new Random();
    private final Particle[] particles;

    private int       gridW;
    private int       gridH;
    private float[][] gridU;
    private float[][] gridV;

    public WindEngine(int _count) {
        particles = new Particle[_count];
        for (int i = 0; i < _count; i++) {
            particles[i] = new Particle();
            // a particle older than its maximum age gets a place in the first
            // frame; until then it is outside of the map
            particles[i].age = 1;
        }
    }

    // -------------------------------------------------------------------------
    // data
    // -------------------------------------------------------------------------

    /**
     * Loads the wind from JSON data: an array with an object for the U component
     * and an object for the V component. Each object has a header with the size
     * of the grid and an array of values, row by row from the north.
     */
    public void loadDataFromJSON(InputStream _stream) throws IOException {
        TGIS_JSONObject json;
        TGIS_JSONObject component;
        TGIS_JSONObject header;
        TGIS_JSONArray  data;
        float[][]       grid;

        json = TGIS_JSONObject.ParseJSON(readText(_stream));
        if (json == null || !json.IsArray())
            throw new IOException("Wrong format of wind data");

        try {
            for (int i = 0; i < json.getAsArray().getCount(); i++) {
                component = json.getAsArray().getItems(i);
                header = component.FindObject("header");
                data = component.FindObject("data").getAsArray();

                gridW = header.FindObject("nx").AsInteger();
                gridH = header.FindObject("ny").AsInteger();
                grid = new float[gridW][gridH];
                for (int k = 0; k < Math.min(data.getCount(), gridW * gridH); k++)
                    grid[k % gridW][k / gridW] = (float) data.getItems(k).AsDouble();

                if (header.FindObject("parameterNumberName").AsString().startsWith("U-component"))
                    gridU = grid;
                else
                    gridV = grid;
            }
        }
        finally {
            json.Dispose();
        }

        if (gridU == null || gridV == null)
            throw new IOException("U or V component of the wind not found");
    }

    private static String readText(InputStream _stream) throws IOException {
        ByteArrayOutputStream result;
        byte[]                buf;
        int                   len;

        if (_stream == null) throw new IOException("Wind data not found");

        try {
            result = new ByteArrayOutputStream();
            buf = new byte[65536];
            while ((len = _stream.read(buf)) > 0)
                result.write(buf, 0, len);
            return result.toString("UTF-8");
        }
        finally {
            _stream.close();
        }
    }

    // -------------------------------------------------------------------------
    // simulation
    // -------------------------------------------------------------------------

    /**
     * Moves all particles.
     *
     * @param _map    place of the extent on the screen
     * @param _extent visible extent
     * @param _scale  speed of the animation
     */
    public void update(TRect _map, TGIS_Extent _extent, float _scale) {
        double dLon, dLat;
        float  u, v;

        dLon = _extent.XMax - _extent.XMin;
        dLat = _extent.YMax - _extent.YMin;

        for (Particle p : particles) {
            p.age++;
            toScreen(p, _map, _extent);
            p.oldX = p.x;
            p.oldY = p.y;

            if (p.age > p.maxAge || isOutside(p, _map)) {
                // start again at a random place
                p.lon = _extent.XMin + random.nextDouble() * dLon;
                p.lat = _extent.YMin + random.nextDouble() * dLat;
                p.age = 0;
                p.maxAge = 20 + random.nextInt(30);
                toScreen(p, _map, _extent);
                p.oldX = p.x;
                p.oldY = p.y;
                continue;
            }

            u = interpolate(gridU, p.lon, p.lat);
            v = interpolate(gridV, p.lon, p.lat);
            p.speed = (float) Math.sqrt(u * u + v * v);

            p.lon += u * _scale * 0.0005 * dLon;
            p.lat += v * _scale * 0.0005 * dLat;
            toScreen(p, _map, _extent);
        }
    }

    private static void toScreen(Particle _p, TRect _map, TGIS_Extent _extent) {
        _p.x = (float) (_map.Left +
            (_p.lon - _extent.XMin) / (_extent.XMax - _extent.XMin) * (_map.Right - _map.Left));
        _p.y = (float) (_map.Top +
            (_extent.YMax - _p.lat) / (_extent.YMax - _extent.YMin) * (_map.Bottom - _map.Top));
    }

    private static boolean isOutside(Particle _p, TRect _map) {
        return _p.x < _map.Left - MARGIN || _p.x > _map.Right + MARGIN ||
               _p.y < _map.Top - MARGIN || _p.y > _map.Bottom + MARGIN;
    }

    /**
     * Bilinear interpolation of the grid.
     */
    private float interpolate(float[][] _grid, double _lon, double _lat) {
        float gx, gy;
        float xf, yf;
        int   x0, y0;
        int   x1;

        // columns are longitudes 0..360, rows are latitudes from the north
        gx = (float) (((_lon % 360) + 360) % 360);
        gy = (float) (90 - _lat);

        x0 = Math.max(0, Math.min((int) gx, gridW - 1));
        y0 = Math.max(0, Math.min((int) gy, gridH - 2));
        x1 = (x0 + 1) % gridW; // the grid goes around the world
        xf = gx - x0;
        yf = Math.max(0, Math.min(gy - y0, 1));

        return (1 - xf) * (1 - yf) * _grid[x0][y0] +
               xf * (1 - yf) * _grid[x1][y0] +
               (1 - xf) * yf * _grid[x0][y0 + 1] +
               xf * yf * _grid[x1][y0 + 1];
    }

    public float getAverageSpeed() {
        float total;

        total = 0;
        for (Particle p : particles)
            total += p.speed;
        return total / particles.length;
    }

    // -------------------------------------------------------------------------
    // drawing
    // -------------------------------------------------------------------------

    /**
     * Draws a line from the previous to the current position of each particle.
     */
    public void drawParticles(TGIS_RendererAbstract _rnd) {
        for (Particle p : particles) {
            _rnd.getCanvasPen().Color = speedToColor(p.speed);
            _rnd.getCanvasPen().Width = 1;
            _rnd.CanvasDrawLine(Math.round(p.oldX), Math.round(p.oldY), Math.round(p.x), Math.round(p.y));
        }
    }

    private static TGIS_Color speedToColor(float _speed) {
        int   i;
        float f;

        i = 0;
        while (i < SPEEDS.length - 2 && _speed > SPEEDS[i + 1])
            i++;
        f = Math.min((_speed - SPEEDS[i]) / (SPEEDS[i + 1] - SPEEDS[i]), 1);

        return TGIS_Color.FromARGB(
            0xFF000000 |
            mix(COLORS[i][0], COLORS[i + 1][0], f) << 16 |
            mix(COLORS[i][1], COLORS[i + 1][1], f) << 8 |
            mix(COLORS[i][2], COLORS[i + 1][2], f)
        );
    }

    private static int mix(int _from, int _to, float _factor) {
        return Math.round(_from + (_to - _from) * _factor);
    }
}
