/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * BIMViewer sample - operations on a layer with a building model.
 *
 * The class has no user interface. What it provides:
 *   - colors by type, storey, material or any property, with a legend made of
 *     parameter sections
 *   - visibility: one storey, only selected elements, transparent surroundings
 *   - searching by a label, name, type, GUID or a property value
 *   - quantities of elements saved to a CSV file
 *   - storey plans as polygons
 *
 * Two fields are added to the layer: bimValue (value used for colors) and
 * bimFaded (1 for transparent elements).
 */
package bimviewer;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import tatukgis.jdk.TGIS_Color;
import tatukgis.jdk.TGIS_Extent;
import tatukgis.jdk.TGIS_FieldType;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_LayerWexBIM;
import tatukgis.jdk.TGIS_Point3D;
import tatukgis.jdk.TGIS_Shape;
import tatukgis.jdk.TGIS_Utils;

/**
 * Tools for a layer with a building model.
 */
class BimTools {

    /**
     * Quantities of elements of the same storey and type.
     */
    private static class ReportRow {
        int    count;
        double length;
        double area;
        double volume;
        double solid;
    }

    private static final String FIELD_LABEL = "ifcProductLabel";
    private static final String FIELD_TYPE = "ifcType";
    private static final String FIELD_VALUE = "bimValue";
    private static final String FIELD_FADED = "bimFaded";

    private static final String TYPE_SPACE = "IfcSpace";

    private static final int MAX_VALUES = 30;
    private static final int MAX_CLASSES = 6;

    // colors easy to tell apart, then repeated darker
    private static final int[] PALETTE = {
        0x4E79A7, 0xF28E2B, 0x59A14F, 0xE15759, 0x76B7B2, 0xEDC948,
        0xB07AA1, 0x9C755F, 0xFF9DA7, 0x86BCB6, 0xD37295, 0xA0CBE8
    };

    private TGIS_LayerVector layer;
    private BimElement       project;
    private List<TGIS_Shape> shapes = Collections.emptyList();

    // elements and names of their storeys by a label
    private final Map<Integer, BimElement> elements = new HashMap<>();
    private final Map<Integer, String>     storeyOf = new HashMap<>();

    /** Storeys from the lowest one. */
    final List<String> storeys = new ArrayList<>();

    /**
     * Starts working with a layer.
     *
     * @param _layer null to stop
     * @param _shapes all editable shapes of the layer
     */
    void attach(TGIS_LayerVector _layer, BimElement _project, List<TGIS_Shape> _shapes) {
        TGIS_LayerWexBIM wex;

        layer = _layer;
        project = _project;
        shapes = _shapes;
        storeys.clear();
        elements.clear();
        storeyOf.clear();
        readElements(project, "");

        if (!(layer instanceof TGIS_LayerWexBIM)) return;

        // order by the elevation, NaN if it is not known
        wex = (TGIS_LayerWexBIM) layer;
        for (int i = 0; i < storeys.size() - 1; i++)
            for (int j = 0; j < storeys.size() - 1 - i; j++)
                // false if any of them is NaN
                if (wex.GetStoreyElevation(storeys.get(j)) > wex.GetStoreyElevation(storeys.get(j + 1)))
                    Collections.swap(storeys, j, j + 1);
    }

    private void readElements(BimElement _element, String _storey) {
        String storey;

        if (_element == null) return;

        storey = _storey;
        if ("IfcBuildingStorey".equalsIgnoreCase(_element.type)) {
            storey = _element.name;
            if (!storeys.contains(storey))
                storeys.add(storey);
        }

        elements.put(_element.id, _element);
        storeyOf.put(_element.id, storey);
        for (BimElement child : _element.elements)
            readElements(child, storey);
    }

    // -------------------------------------------------------------------------
    // helpers
    // -------------------------------------------------------------------------

    private static boolean hasText(String _text, String _part) {
        return _text.toUpperCase(Locale.ROOT).contains(_part.toUpperCase(Locale.ROOT));
    }

    /**
     * Reads a number.
     *
     * @return null if the text is not a number
     */
    private static Double toNumber(String _text) {
        try {
            return Double.valueOf(_text.trim());
        }
        catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String csvText(String _text) {
        return "\"" + _text.replace("\"", "\"\"") + "\"";
    }

    private static String fieldText(TGIS_Shape _shape, String _name) {
        Object val;

        val = _shape.GetField(_name);
        return val == null ? "" : val.toString();
    }

    private static int labelOf(TGIS_Shape _shape) {
        Object val;

        val = _shape.GetField(FIELD_LABEL);
        return val instanceof Number ? ((Number) val).intValue() : 0;
    }

    private static boolean isSpace(TGIS_Shape _shape) {
        return TYPE_SPACE.equalsIgnoreCase(fieldText(_shape, FIELD_TYPE));
    }

    private Set<Integer> selectedLabels() {
        Set<Integer> res;

        res = new HashSet<>();
        for (TGIS_Shape shp : shapes)
            if (shp.getIsSelected())
                res.add(labelOf(shp));
        return res;
    }

    private String storeyName(int _label) {
        String res;

        res = storeyOf.get(_label);
        return res == null ? "" : res;
    }

    private static String propertyOf(BimElement _element, String _name) {
        for (BimElement.PropertySet set : _element.propertySets)
            for (String[] property : set.properties)
                if (_name.equalsIgnoreCase(set.name + "." + property[0]) || _name.equalsIgnoreCase(property[0]))
                    return property[1];
        return "";
    }

    private String valueOf(TGIS_Shape _shape, String _name) {
        BimElement element;

        if ("Type".equalsIgnoreCase(_name))
            return fieldText(_shape, FIELD_TYPE);
        if ("Material".equalsIgnoreCase(_name))
            return layer.FindField("material") < 0 ? "" : fieldText(_shape, "material");
        if ("Storey".equalsIgnoreCase(_name))
            return storeyName(labelOf(_shape));
        element = elements.get(labelOf(_shape));
        return element == null ? "" : propertyOf(element, _name);
    }

    // -------------------------------------------------------------------------
    // colors
    // -------------------------------------------------------------------------

    /**
     * Lists 'Set.Property' names of all elements.
     */
    Set<String> getProperties() {
        Set<String> res;

        res = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (BimElement element : elements.values())
            if (!"IfcProject".equalsIgnoreCase(element.type))
                for (BimElement.PropertySet set : element.propertySets)
                    for (String[] property : set.properties)
                        res.add(set.name + "." + property[0]);
        return res;
    }

    private void setSections(List<String> _values, List<TGIS_Color> _colors) {
        String solid;

        solid = FIELD_FADED + "<>1";
        if (layer.FindField(FIELD_FADED) < 0) {
            layer.AddField(FIELD_FADED, TGIS_FieldType.Number, 1, 0);
            for (TGIS_Shape shp : shapes)
                shp.SetField(FIELD_FADED, 0);
        }

        // a shape is drawn by every section it matches, so a transparent
        // shape must not match any other section
        layer.getParamsList().ClearAndSetDefaults();
        layer.getParams().setQuery(solid);
        // original colors
        layer.getParams().getArea().setColorAsText("FIELD:color:ARGB");
        layer.getParams().getArea().setOutlineColorAsText("FIELD:color:ARGB");

        if (!_values.isEmpty())
            layer.getParams().setLegend("Other");
        for (int i = 0; i < _values.size(); i++) {
            layer.getParamsList().Add();
            layer.getParams().setQuery(
                solid + " AND " + FIELD_VALUE + "='" + _values.get(i).replace("'", "''") + "'");
            layer.getParams().setLegend(_values.get(i));
            layer.getParams().getArea().setColor(_colors.get(i));
            layer.getParams().getArea().setOutlineColor(_colors.get(i));
            layer.getParams().getArea().setShowLegend(true);
        }

        layer.getParamsList().Add();
        layer.getParams().setQuery(FIELD_FADED + "=1");
        layer.getParams().setLegend("Transparent");
        layer.getParams().getArea().setColor(TGIS_Color.FromARGB(0x28969696));
        layer.getParams().getArea().setOutlineWidth(0);
        layer.getParamsList().setSelected(0);
    }

    /**
     * Sets colors.
     *
     * @param _name 'Type', 'Storey', 'Material' or 'Set.Property'; empty for
     *              original colors
     */
    void colorBy(String _name) {
        List<String>     values;
        List<TGIS_Color> colors;
        Set<String>      found;
        String           val;
        Double           num;
        double           min;
        double           max;
        boolean          numeric;
        int              idx;

        if (layer == null) return;

        if (layer.FindField(FIELD_VALUE) < 0)
            layer.AddField(FIELD_VALUE, TGIS_FieldType.String, 1, 0);

        values = new ArrayList<>();
        colors = new ArrayList<>();
        if (!_name.isEmpty()) {
            found = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            numeric = true;
            min = Double.MAX_VALUE;
            max = -Double.MAX_VALUE;
            for (TGIS_Shape shp : shapes) {
                val = valueOf(shp, _name);
                shp.SetField(FIELD_VALUE, val);
                if (val.isEmpty()) continue;
                found.add(val);
                num = toNumber(val);
                if (num == null)
                    numeric = false;
                else {
                    min = Math.min(min, num);
                    max = Math.max(max, num);
                }
            }

            if (numeric && found.size() > MAX_CLASSES) {
                addIntervals(values, colors, min, max);
                for (TGIS_Shape shp : shapes) {
                    num = toNumber(fieldText(shp, FIELD_VALUE));
                    if (num == null) continue;
                    idx = Math.min(MAX_CLASSES - 1, (int) (MAX_CLASSES * (num - min) / (max - min)));
                    shp.SetField(FIELD_VALUE, values.get(idx));
                }
            }
            else
                addValues(values, colors, found, "Storey".equalsIgnoreCase(_name));
        }

        setSections(values, colors);
    }

    /**
     * Makes intervals of a number, from light to dark.
     */
    private static void addIntervals(List<String> _values, List<TGIS_Color> _colors, double _min, double _max) {
        double step;
        int    k;

        step = (_max - _min) / MAX_CLASSES;
        k = MAX_CLASSES - 1;
        for (int i = 0; i < MAX_CLASSES; i++) {
            _values.add(String.format(Locale.US, "%.6g - %.6g", _min + step * i, _min + step * (i + 1)));
            _colors.add(TGIS_Color.FromARGB(
                0xFF000000 | (222 - 214 * i / k) << 16 | (235 - 166 * i / k) << 8 | (247 - 99 * i / k)));
        }
    }

    private void addValues(List<String> _values, List<TGIS_Color> _colors, Set<String> _found, boolean _storeys) {
        int color;
        int k;

        // storeys from the lowest one
        for (String val : _storeys ? storeys : _found)
            if (_found.contains(val) && _values.size() < MAX_VALUES)
                _values.add(val);
        for (int i = 0; i < _values.size(); i++) {
            color = PALETTE[i % PALETTE.length];
            k = 100 - 25 * (i / PALETTE.length);
            _colors.add(TGIS_Color.FromARGB(
                0xFF000000
                | (((color >> 16) & 0xFF) * k / 100) << 16
                | (((color >> 8) & 0xFF) * k / 100) << 8
                | ((color & 0xFF) * k / 100)));
        }
    }

    // -------------------------------------------------------------------------
    // visibility
    // -------------------------------------------------------------------------

    /**
     * Shows elements of one storey.
     *
     * @param _storey empty for all storeys
     */
    void showStorey(String _storey) {
        if (_storey.isEmpty()) {
            showAll();
            return;
        }

        for (TGIS_Shape shp : shapes)
            shp.setIsHidden(!storeyName(labelOf(shp)).equals(_storey) || isSpace(shp));
    }

    /**
     * Hides all elements except the selected ones.
     */
    void isolateSelected() {
        Set<Integer> labels;

        labels = selectedLabels();
        if (labels.isEmpty()) return;

        for (TGIS_Shape shp : shapes)
            shp.setIsHidden(!labels.contains(labelOf(shp)));
    }

    /**
     * Hides selected elements.
     */
    void hideSelected() {
        Set<Integer> labels;

        labels = selectedLabels();
        if (labels.isEmpty()) return;

        for (TGIS_Shape shp : shapes)
            if (labels.contains(labelOf(shp)))
                shp.setIsHidden(true);
        layer.DeselectAll();
    }

    /**
     * Makes all elements transparent except the selected ones.
     */
    void fadeOthers() {
        Set<Integer> labels;

        labels = selectedLabels();
        if (labels.isEmpty()) return;

        // sections may have not been created yet
        if (layer.FindField(FIELD_FADED) < 0)
            setSections(new ArrayList<String>(), new ArrayList<TGIS_Color>());

        for (TGIS_Shape shp : shapes)
            shp.SetField(FIELD_FADED, labels.contains(labelOf(shp)) ? 0 : 1);
        layer.DeselectAll();
    }

    /**
     * Shows everything except spaces.
     */
    void showAll() {
        boolean faded;

        if (layer == null) return;

        faded = layer.FindField(FIELD_FADED) >= 0;
        for (TGIS_Shape shp : shapes) {
            shp.setIsHidden(isSpace(shp));
            if (faded)
                shp.SetField(FIELD_FADED, 0);
        }
    }

    // -------------------------------------------------------------------------
    // searching
    // -------------------------------------------------------------------------

    /**
     * Selects elements by a label, a part of the name, type or GUID, or by
     * 'property=value'.
     *
     * @return number of elements
     */
    int find(String _text) {
        Set<Integer> labels;
        Set<Integer> found;
        String       text;
        String       val;
        int          k;
        boolean      match;

        if (layer == null) return 0;

        layer.DeselectAll();
        text = _text.trim();
        if (text.isEmpty()) return 0;

        labels = new HashSet<>();
        k = text.indexOf('=');
        val = k > 0 ? text.substring(k + 1).trim() : "";
        for (BimElement element : elements.values()) {
            if (k > 0)
                match = !val.isEmpty() && propertyOf(element, text.substring(0, k).trim()).equalsIgnoreCase(val);
            else
                match = String.valueOf(element.id).equals(text) || hasText(element.name, text)
                        || hasText(element.type, text) || element.guid.equalsIgnoreCase(text);
            if (match)
                labels.add(element.id);
        }

        found = new HashSet<>();
        for (TGIS_Shape shp : shapes)
            if (!shp.getIsHidden() && labels.contains(labelOf(shp))) {
                shp.setIsSelected(true);
                found.add(labelOf(shp));
            }
        return found.size();
    }

    /**
     * Extent of selected shapes.
     *
     * @return null if nothing is selected
     */
    TGIS_Extent selectedExtent() {
        TGIS_Extent res;

        res = null;
        for (TGIS_Shape shp : shapes)
            if (shp.getIsSelected())
                res = res == null ? shp.getExtent() : TGIS_Utils.GisMaxExtent(res, shp.getExtent());
        return res;
    }

    // -------------------------------------------------------------------------
    // report and plans
    // -------------------------------------------------------------------------

    /**
     * Metres in the unit of the layer.
     */
    private double unitFactor() {
        String text;

        // a model placed on a map is in metres
        if (project == null || layer.getCS().getEPSG() != 0) return 1;

        text = propertyOf(project, "Units.Length").toUpperCase(Locale.ROOT);
        if (text.startsWith("MILLI")) return 0.001;
        if (text.startsWith("CENTI")) return 0.01;
        if (text.startsWith("FOOT")) return 0.3048;
        if (text.startsWith("INCH")) return 0.0254;
        return 1;
    }

    /**
     * Reads a quantity.
     *
     * @param _names names from the most to the least important
     */
    private static double quantityOf(BimElement _element, String... _names) {
        for (String name : _names)
            for (BimElement.PropertySet set : _element.propertySets)
                if (hasText(set.name, "Quantities") || hasText(set.name, "Qto_"))
                    for (String[] property : set.properties)
                        if (property[0].equalsIgnoreCase(name) && toNumber(property[1]) != null)
                            return toNumber(property[1]);
        return 0;
    }

    /**
     * Volume of a closed solid with triangles directed outside.
     */
    private static double solidVolume(TGIS_Shape _shape) {
        TGIS_Point3D p;
        TGIS_Point3D p0;
        TGIS_Point3D p1;
        TGIS_Point3D p2;
        double       res;

        res = 0;
        p = _shape.GetPoint3D(0, 0);
        for (int i = 0; i < _shape.GetNumParts(); i++)
            for (int j = 0; j < _shape.GetPartSize(i) / 3; j++) {
                p0 = _shape.GetPoint3D(i, 3 * j);
                p1 = _shape.GetPoint3D(i, 3 * j + 1);
                p2 = _shape.GetPoint3D(i, 3 * j + 2);
                res += (p0.X - p.X) * ((p1.Y - p.Y) * (p2.Z - p.Z) - (p2.Y - p.Y) * (p1.Z - p.Z))
                       - (p0.Y - p.Y) * ((p1.X - p.X) * (p2.Z - p.Z) - (p2.X - p.X) * (p1.Z - p.Z))
                       + (p0.Z - p.Z) * ((p1.X - p.X) * (p2.Y - p.Y) - (p2.X - p.X) * (p1.Y - p.Y));
            }
        return Math.abs(res) / 6;
    }

    /**
     * Saves quantities of visible elements grouped by a storey and type.
     *
     * @return number of rows
     */
    int saveReport(File _file) throws IOException {
        Map<Integer, Double>   solids;
        Map<String, ReportRow> rows;
        List<String>           lines;
        BimElement             element;
        ReportRow              row;
        String                 storey;
        String                 key;
        double                 scale;

        // an element can have several shapes
        solids = new TreeMap<>();
        scale = Math.pow(unitFactor(), 3);
        for (TGIS_Shape shp : shapes)
            if (!shp.getIsHidden() && shp.GetNumPoints() > 0)
                solids.merge(labelOf(shp), solidVolume(shp) * scale, Double::sum);

        // by a position of the storey and a type
        rows = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Map.Entry<Integer, Double> solid : solids.entrySet()) {
            element = elements.get(solid.getKey());
            if (element == null) continue;
            storey = storeyName(solid.getKey());
            key = String.format(Locale.US, "%04d", storeys.indexOf(storey) + 1)
                  + csvText(storey) + "," + csvText(element.type);
            row = rows.get(key);
            if (row == null) {
                row = new ReportRow();
                rows.put(key, row);
            }
            row.count++;
            row.length += quantityOf(element, "Length", "NetLength", "GrossLength");
            row.area += quantityOf(element, "NetSideArea", "NetArea", "Area", "GrossSideArea", "GrossArea");
            row.volume += quantityOf(element, "NetVolume", "Volume", "GrossVolume");
            row.solid += solid.getValue();
        }

        // quantities are written as they are in the file, the last column is
        // measured; the first character is a byte order mark for Excel
        lines = new ArrayList<>();
        lines.add("\uFEFFStorey,Type,Count,Length,Area,Volume,Volume of geometry [m3]");
        for (Map.Entry<String, ReportRow> entry : rows.entrySet()) {
            row = entry.getValue();
            lines.add(String.format(Locale.US, "%s,%d,%.3f,%.3f,%.3f,%.3f", entry.getKey().substring(4),
                                    row.count, row.length, row.area, row.volume, row.solid));
        }
        Files.write(_file.toPath(), lines, StandardCharsets.UTF_8);
        return rows.size();
    }

    /**
     * Creates a layer with the section of a storey, 1.2 m above its level.
     *
     * @return null if the plan is empty
     */
    TGIS_LayerVector createPlan(String _storey) {
        TGIS_LayerWexBIM wex;
        TGIS_LayerVector res;
        double           level;

        if (!(layer instanceof TGIS_LayerWexBIM)) return null;

        wex = (TGIS_LayerWexBIM) layer;
        level = wex.GetStoreyElevation(_storey);
        if (Double.isNaN(level)) return null;

        res = new TGIS_LayerVector();
        res.setName("Plan");
        res.setCaption("Plan: " + _storey);
        if (wex.CreatePlan(res, level + 1.2 / unitFactor(), FIELD_TYPE + " <> 'IFCSPACE'") == 0) {
            res.Dispose();
            return null;
        }

        res.getParams().getArea().setColorAsText("FIELD:color:ARGB");
        res.getParams().getArea().setOutlineColor(TGIS_Color.getBlack());
        return res;
    }
}
