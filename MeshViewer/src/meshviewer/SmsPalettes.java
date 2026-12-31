/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * MeshViewer sample - palettes of SMS (.pal files).
 *
 * A palette in a file:
 *   "name" number_of_lines
 *   0_if_relative minimum maximum
 *   value red green blue
 *   ...
 */
package meshviewer;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import tatukgis.jdk.TGIS_Color;
import tatukgis.jdk.TGIS_LayerMDALGrid;

/**
 * Reads palettes and sets them on a grid.
 */
class SmsPalettes {

    private static final class Palette {

        private String  name;
        private boolean relative;
        private double  min;
        private double  max;

        private final List<Double>     values = new ArrayList<>();
        private final List<TGIS_Color> colors = new ArrayList<>();
    }

    private final List<Palette> palettes = new ArrayList<>();

    int getCount() {
        return palettes.size();
    }

    String getName(int _index) {
        return palettes.get(_index).name;
    }

    /**
     * Reads all palettes of a file.
     */
    void read(File _file) throws IOException {
        Palette palette;
        String  line;
        int     pos;

        palettes.clear();
        palette = null;
        for (String text : Files.readAllLines(_file.toPath(), StandardCharsets.ISO_8859_1)) {
            line = text.trim();
            if (line.startsWith("\"")) {
                pos = line.indexOf('"', 1);
                palette = new Palette();
                palette.name = line.substring(1, pos < 0 ? line.length() : pos);
                palettes.add(palette);
            }
            else if (palette != null) {
                try {
                    readLine(palette, line.split("\\s+"));
                }
                catch (NumberFormatException ex) {
                    throw new IOException("Wrong line of a palette: " + line, ex);
                }
            }
        }
    }

    private static void readLine(Palette _palette, String[] _parts) {
        if (_parts.length == 3) {
            _palette.relative = "0".equals(_parts[0]);
            _palette.min = Double.parseDouble(_parts[1]);
            _palette.max = Double.parseDouble(_parts[2]);
        }
        else if (_parts.length > 3) {
            _palette.values.add(Double.valueOf(_parts[0]));
            _palette.colors.add(TGIS_Color.FromRGB(
                (byte) Integer.parseInt(_parts[1]),
                (byte) Integer.parseInt(_parts[2]),
                (byte) Integer.parseInt(_parts[3])
            ));
        }
    }

    /**
     * Sets zones of a grid: from each value to the next one, in the color of
     * the first value.
     */
    void apply(int _index, TGIS_LayerMDALGrid _grid) {
        Palette  palette;
        double[] vals;
        double   range;

        palette = palettes.get(_index);
        range = palette.max - palette.min;
        vals = new double[palette.values.size()];
        for (int i = 0; i < vals.length; i++) {
            vals[i] = palette.values.get(i);
            if (palette.relative && range > 0)
                vals[i] = _grid.getMinHeight()
                    + (vals[i] - palette.min) / range * (_grid.getMaxHeight() - _grid.getMinHeight());
        }

        // a ramp would be used instead of zones
        _grid.getParams().getPixel().setColorRamp(null);
        _grid.getParams().getPixel().getAltitudeMapZones().Clear();
        for (int i = 0; i + 1 < vals.length; i++) {
            _grid.getParams().getPixel().getAltitudeMapZones().Add(
                vals[i], vals[i + 1], palette.colors.get(i), String.format("%.2f .. %.2f", vals[i], vals[i + 1])
            );
        }
    }
}
