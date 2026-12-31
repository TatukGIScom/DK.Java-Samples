/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * MeshViewer sample - chart of a profile or of a time series.
 */
package meshviewer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import javax.swing.JPanel;

/**
 * Chart of values, with colors of the map under the line.
 */
class ChartPanel extends JPanel {

    // milliseconds in a day
    static final double DAY = 24.0 * 3600 * 1000;

    private static final Color COLOR_PLOT  = new Color(248, 249, 251);
    private static final Color COLOR_GRID  = new Color(227, 230, 235);
    private static final Color COLOR_FRAME = new Color(148, 156, 163);
    private static final Color COLOR_TEXT  = new Color(75, 85, 99);
    private static final Color COLOR_LINE  = new Color(31, 41, 55);
    private static final Color COLOR_MIN   = new Color(37, 99, 235);
    private static final Color COLOR_MAX   = new Color(220, 38, 38);
    private static final Color COLOR_MARK  = new Color(245, 158, 11);
    private static final Color COLOR_FILL  = new Color(166, 202, 240);

    private final String hint;

    // description
    private String   title     = "";
    private String   details   = "";
    private String   axisX     = "";
    private String   axisY     = "";

    // data; positions are days if zone is set
    private double[] positions = new double[0];
    private double[] values    = new double[0];
    private TimeZone zone;
    private int      marked    = -1;
    private Color[]  colors    = new Color[0];

    // ranges and the place of the plot
    private double   xmin;
    private double   xmax;
    private double   vmin;
    private double   vmax;
    private double   lo;
    private double   hi;
    private int      left;
    private int      top;
    private int      right;
    private int      bottom;

    ChartPanel(String _hint) {
        hint = _hint;
        setBackground(Color.WHITE);
    }

    void clear() {
        setData("", "", new double[0], new double[0]);
        setAxes("", "", null);
    }

    void setData(String _title, String _details, double[] _positions, double[] _values) {
        title = _title;
        details = _details;
        positions = _positions;
        values = _values;
        marked = -1;
        repaint();
    }

    /**
     * @param _zone time zone of positions in days, null if they are numbers
     */
    void setAxes(String _axisX, String _axisY, TimeZone _zone) {
        axisX = _axisX;
        axisY = _axisY;
        zone = _zone;
        repaint();
    }

    void setColors(Color[] _colors) {
        colors = _colors;
        repaint();
    }

    /**
     * Marks a value, -1 for none.
     */
    void setMarked(int _index) {
        marked = _index;
        repaint();
    }

    boolean isMarked() {
        return marked >= 0;
    }

    // -------------------------------------------------------------------------
    // numbers
    // -------------------------------------------------------------------------

    /**
     * Round step which divides a range: 1, 2 or 5 and a power of 10.
     */
    static double niceStep(double _range, int _parts) {
        double raw;
        double size;

        raw = _range / Math.max(_parts, 1);
        size = Math.pow(10, Math.floor(Math.log10(raw)));
        for (int i : new int[] {1, 2, 5}) {
            if (raw / size <= i)
                return i * size;
        }
        return 10 * size;
    }

    private static String numberText(double _value, double _step) {
        int decimals;

        if (Math.abs(_value) >= 1e7 || Math.abs(_step) < 1e-5)
            return String.format(Locale.US, "%.2E", _value);

        decimals = Math.max(0, Math.min(6, (int) Math.ceil(-Math.log10(_step))));
        return String.format(Locale.US, "%." + decimals + "f", _value);
    }

    private String positionText(double _position, double _step) {
        SimpleDateFormat format;
        double           span;

        if (zone == null)
            return numberText(_position, _step);

        span = xmax - xmin;
        format = new SimpleDateFormat(
            span >= 365 ? "MM.yyyy" : span >= 3 ? "dd.MM" : span >= 1 ? "dd.MM HH:mm" : "HH:mm:ss"
        );
        format.setTimeZone(zone);
        return format.format(new Date(Math.round(_position * DAY)));
    }

    // -------------------------------------------------------------------------
    // drawing
    // -------------------------------------------------------------------------

    private int toX(double _position) {
        return left + (int) Math.round((right - left) * (_position - xmin) / (xmax - xmin));
    }

    private int toY(double _value) {
        return bottom - (int) Math.round((bottom - top) * (_value - lo) / (hi - lo));
    }

    private static void drawDot(Graphics2D _graphics, int _x, int _y, Color _color) {
        _graphics.setColor(Color.WHITE);
        _graphics.fillOval(_x - 5, _y - 5, 11, 11);
        _graphics.setColor(_color);
        _graphics.fillOval(_x - 4, _y - 4, 9, 9);
    }

    @Override
    protected void paintComponent(Graphics _graphics) {
        Graphics2D  g;
        FontMetrics metrics;
        int         line;
        int         x;
        int         y;
        int         cnt;
        int         imin;
        int         imax;
        double      sum;
        double      step;

        super.paintComponent(_graphics);
        g = (Graphics2D) _graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        metrics = g.getFontMetrics();
        line = metrics.getHeight();

        // range of values
        cnt = 0;
        imin = -1;
        imax = -1;
        sum = 0;
        for (int i = 0; i < values.length; i++) {
            if (Double.isNaN(values[i])) continue;

            if (imin < 0 || values[i] < values[imin])
                imin = i;
            if (imax < 0 || values[i] > values[imax])
                imax = i;
            sum += values[i];
            cnt++;
        }

        // title and details
        g.setColor(COLOR_LINE);
        g.setFont(getFont().deriveFont(Font.BOLD));
        g.drawString(title, line / 2, line);
        x = line / 2 + g.getFontMetrics().stringWidth(title) + line;
        g.setFont(getFont());
        g.setColor(COLOR_TEXT);
        g.drawString(details, x, line);
        if (cnt == 0) {
            g.drawString(title.isEmpty() ? hint : "No values at this place", line / 2, 5 * line / 2);
            g.dispose();
            return;
        }
        vmin = values[imin];
        vmax = values[imax];

        // the last line: statistics in colors of dots
        step = vmax > vmin ? (vmax - vmin) / 100 : 0.01;
        y = getHeight() - line / 2;
        x = line / 2;
        x = drawStatistic(g, x, y, "min " + numberText(vmin, step), COLOR_MIN);
        x = drawStatistic(g, x, y, "mean " + numberText(sum / cnt, step), COLOR_TEXT);
        x = drawStatistic(g, x, y, "max " + numberText(vmax, step), COLOR_MAX);
        g.setColor(COLOR_TEXT);
        g.drawString(axisX, Math.max(x, (getWidth() - metrics.stringWidth(axisX)) / 2), y);

        // name of the vertical axis is above it
        g.drawString(axisY, line / 2, 2 * line + 2);

        // place of the plot
        top = 3 * line;
        bottom = getHeight() - 3 * line;
        right = getWidth() - line;
        if (bottom - top > line) {
            step = prepareAxes(metrics);
            if (right - left > line) {
                drawAxes(g, metrics, step);
                drawValues(g);

                if (marked >= 0 && marked < values.length) {
                    x = toX(positions[marked]);
                    g.setColor(COLOR_MARK);
                    g.drawLine(x, top, x, bottom);
                    if (!Double.isNaN(values[marked]))
                        drawDot(g, x, toY(values[marked]), COLOR_MARK);
                }
                drawDot(g, toX(positions[imin]), toY(vmin), COLOR_MIN);
                drawDot(g, toX(positions[imax]), toY(vmax), COLOR_MAX);
            }
        }
        g.dispose();
    }

    private static int drawStatistic(Graphics2D _graphics, int _x, int _y, String _text, Color _color) {
        _graphics.setColor(_color);
        _graphics.drawString(_text, _x, _y);
        return _x + _graphics.getFontMetrics().stringWidth(_text + "   ");
    }

    /**
     * Counts ranges of axes and the left side of the plot.
     *
     * @return step of the vertical axis
     */
    private double prepareAxes(FontMetrics _metrics) {
        double step;
        int    width;

        xmin = positions[0];
        xmax = positions[positions.length - 1];
        if (xmax <= xmin) {
            xmin -= 1;
            xmax += 1;
        }

        // the same values still need a range
        if (vmax > vmin)
            step = niceStep(vmax - vmin, (bottom - top) / (2 * _metrics.getHeight()));
        else
            step = niceStep(Math.max(Math.abs(vmin) * 0.1, 1e-6), 1);
        lo = Math.floor(vmin / step) * step;
        hi = Math.ceil(vmax / step) * step;
        if (hi <= lo) {
            lo -= step;
            hi += step;
        }

        width = 0;
        for (double tick = lo; tick <= hi + step / 2; tick += step)
            width = Math.max(width, _metrics.stringWidth(numberText(tick, step)));
        left = width + _metrics.getHeight();
        return step;
    }

    private void drawAxes(Graphics2D _graphics, FontMetrics _metrics, double _step) {
        String txt;
        double step;
        double first;
        int    parts;
        int    width;
        int    last;
        int    x;
        int    y;

        _graphics.setColor(COLOR_PLOT);
        _graphics.fillRect(left, top, right - left, bottom - top);

        // vertical axis
        for (double tick = lo; tick <= hi + _step / 2; tick += _step) {
            y = toY(tick);
            _graphics.setColor(COLOR_GRID);
            _graphics.drawLine(left, y, right, y);
            txt = numberText(tick, _step);
            _graphics.setColor(COLOR_TEXT);
            _graphics.drawString(txt, left - 4 - _metrics.stringWidth(txt), y + _metrics.getAscent() / 2 - 1);
        }

        // horizontal axis; dates are at even parts, because of unequal months
        txt = positionText(xmax, (xmax - xmin) / 4);
        parts = Math.max(2, (int) ((right - left) / (1.8 * _metrics.stringWidth(txt))));
        if (zone == null) {
            step = niceStep(xmax - xmin, parts);
            first = Math.ceil(xmin / step) * step;
        }
        else {
            step = (xmax - xmin) / parts;
            first = xmin;
        }
        last = 0;
        for (double tick = first; tick <= xmax + step / 1000; tick += step) {
            x = toX(tick);
            _graphics.setColor(COLOR_GRID);
            _graphics.drawLine(x, top, x, bottom);

            // skip texts which do not fit
            txt = positionText(tick, step);
            width = _metrics.stringWidth(txt);
            if (x - width / 2 <= last || x + width / 2 > getWidth()) continue;
            _graphics.setColor(COLOR_TEXT);
            _graphics.drawString(txt, x - width / 2, bottom + _metrics.getHeight());
            last = x + width / 2 + 6;
        }
    }

    /**
     * Color of a part of the range of values, 0..1.
     */
    private Color colorOf(double _part) {
        Color res;

        if (colors.length == 0) return COLOR_FILL;

        res = colors[(int) Math.round(Math.max(0, Math.min(1, _part)) * (colors.length - 1))];
        // a bit lighter than on the map
        return new Color(
            res.getRed() + (255 - res.getRed()) / 3,
            res.getGreen() + (255 - res.getGreen()) / 3,
            res.getBlue() + (255 - res.getBlue()) / 3
        );
    }

    private void drawValues(Graphics2D _graphics) {
        double pos;
        double part;
        double val;
        int    k;

        // colors between neighboring values
        k = 0;
        for (int x = left; x <= right && values.length > 1; x++) {
            pos = xmin + (xmax - xmin) * (x - left) / (right - left);
            while (k < values.length - 2 && positions[k + 1] < pos)
                k++;
            if (Double.isNaN(values[k]) || Double.isNaN(values[k + 1])) continue;

            part = 0;
            if (positions[k + 1] > positions[k])
                part = Math.max(0, Math.min(1, (pos - positions[k]) / (positions[k + 1] - positions[k])));
            val = values[k] + (values[k + 1] - values[k]) * part;
            _graphics.setColor(colorOf(vmax > vmin ? (val - vmin) / (vmax - vmin) : 0.5));
            _graphics.drawLine(x, toY(val), x, bottom);
        }

        _graphics.setColor(COLOR_FRAME);
        _graphics.drawRect(left, top, right - left, bottom - top);

        // the line is broken where there is no value
        _graphics.setColor(COLOR_LINE);
        _graphics.setStroke(new BasicStroke(2));
        for (int i = 1; i < values.length; i++) {
            if (Double.isNaN(values[i - 1]) || Double.isNaN(values[i])) continue;
            _graphics.drawLine(toX(positions[i - 1]), toY(values[i - 1]), toX(positions[i]), toY(values[i]));
        }
        _graphics.setStroke(new BasicStroke(1));
    }
}
