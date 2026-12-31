/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * BIMViewer sample - spatial structure of a building, stored as JSON.
 *
 * WexBIM files and exported layers have only geometry. The structure (project,
 * site, building, storeys, elements) with properties is read from JSON, which
 * has the same format in the samples for all editions of DK.
 */
package bimviewer;

import java.util.ArrayList;
import java.util.List;
import tatukgis.jdk.TGIS_Extent3D;
import tatukgis.jdk.TGIS_JSONArray;
import tatukgis.jdk.TGIS_JSONObject;
import tatukgis.jdk.TGIS_Utils;

/**
 * Element of the structure.
 */
class BimElement {

    /**
     * Named set of properties.
     */
    static class PropertySet {

        String         name = "";
        List<String[]> properties = new ArrayList<>(); // name and value
    }

    private static final String[] EXTENT_NAMES = {"XMin", "YMin", "ZMin", "MMin", "XMax", "YMax", "ZMax", "MMax"};

    int               id;                              // the same as the field ifcProductLabel of shapes
    String            name = "";
    String            type = "";
    String            guid = "";
    List<PropertySet> propertySets = new ArrayList<>();
    List<BimElement>  elements = new ArrayList<>();
    TGIS_Extent3D     extent;                          // null if unknown

    BimElement() {
    }

    BimElement(int _id, String _type, String _name) {
        id = _id;
        type = _type;
        name = _name;
    }

    // -------------------------------------------------------------------------
    // reading
    // -------------------------------------------------------------------------

    /**
     * Reads the structure.
     *
     * @return the project, or null if the text is not a structure
     */
    static BimElement fromJSON(String _text) {
        TGIS_JSONObject json;

        // files can start with a byte order mark
        json = TGIS_JSONObject.ParseJSON(_text.startsWith("\uFEFF") ? _text.substring(1) : _text);
        if (json == null) return null;
        try {
            return json.IsObject() ? read(json) : null;
        }
        finally {
            json.Dispose();
        }
    }

    private static BimElement read(TGIS_JSONObject _json) {
        BimElement      res;
        TGIS_JSONObject val;
        TGIS_JSONArray  arr;

        res = new BimElement();
        val = _json.FindObject("Id");
        res.id = val == null ? 0 : val.AsInteger();
        res.name = text(_json, "Name");
        res.type = text(_json, "IfcType");
        res.guid = text(_json, "Guid");
        res.extent = readExtent(_json.FindObject("Extent"));

        arr = array(_json, "PropertySets");
        for (int i = 0; arr != null && i < arr.getCount(); i++)
            res.propertySets.add(readPropertySet(arr.getItems(i)));

        arr = array(_json, "Elements");
        for (int i = 0; arr != null && i < arr.getCount(); i++)
            res.elements.add(read(arr.getItems(i)));
        return res;
    }

    private static PropertySet readPropertySet(TGIS_JSONObject _json) {
        PropertySet    res;
        TGIS_JSONArray arr;

        res = new PropertySet();
        res.name = text(_json, "SetName");
        arr = array(_json, "Properties");
        for (int i = 0; arr != null && i < arr.getCount(); i++)
            res.properties.add(new String[]{text(arr.getItems(i), "Name"), text(arr.getItems(i), "Value")});
        return res;
    }

    private static TGIS_Extent3D readExtent(TGIS_JSONObject _json) {
        double[] val;
        boolean  empty;

        if (_json == null || !_json.IsObject()) return null;

        val = new double[EXTENT_NAMES.length];
        empty = true;
        for (int i = 0; i < val.length; i++) {
            if (_json.FindObject(EXTENT_NAMES[i]) != null)
                val[i] = _json.FindObject(EXTENT_NAMES[i]).AsDouble();
            empty = empty && val[i] == 0;
        }
        // M is not used by buildings
        return empty ? null : TGIS_Utils.GisExtent3D(val[0], val[1], val[2], val[4], val[5], val[6]);
    }

    private static TGIS_JSONArray array(TGIS_JSONObject _json, String _name) {
        TGIS_JSONObject val;

        val = _json.FindObject(_name);
        return val != null && val.IsArray() ? val.getAsArray() : null;
    }

    private static String text(TGIS_JSONObject _json, String _name) {
        TGIS_JSONObject val;
        String          res;

        val = _json.FindObject(_name);
        res = val == null ? null : val.AsString();
        return res == null ? "" : res;
    }

    // -------------------------------------------------------------------------
    // writing
    // -------------------------------------------------------------------------

    /**
     * Writes the structure as formatted text.
     */
    String toJSON() {
        StringBuilder txt;

        txt = new StringBuilder();
        write(txt, "");
        return txt.toString();
    }

    private void write(StringBuilder _txt, String _indent) {
        String  indent;
        boolean first;

        indent = _indent + "  ";
        _txt.append("{\n").append(indent).append("\"Id\": ").append(id).append(",\n");
        writeText(_txt.append(indent), "Name", name);
        writeText(_txt.append(",\n").append(indent), "IfcType", type);
        writeText(_txt.append(",\n").append(indent), "Guid", guid);

        _txt.append(",\n").append(indent).append("\"PropertySets\": [");
        first = true;
        for (PropertySet set : propertySets) {
            _txt.append(first ? "\n" : ",\n").append(indent).append("  ");
            writePropertySet(_txt, set, indent + "    ");
            first = false;
        }

        _txt.append("],\n").append(indent).append("\"Elements\": [");
        first = true;
        for (BimElement element : elements) {
            _txt.append(first ? "\n" : ",\n").append(indent).append("  ");
            element.write(_txt, indent + "  ");
            first = false;
        }
        _txt.append("]");

        if (extent != null) {
            _txt.append(",\n").append(indent).append("\"Extent\": {");
            writeExtent(_txt);
            _txt.append("}");
        }
        _txt.append("\n").append(_indent).append("}");
    }

    private static void writePropertySet(StringBuilder _txt, PropertySet _set, String _indent) {
        boolean first;

        writeText(_txt.append("{"), "SetName", _set.name);
        _txt.append(", \"Properties\": [");
        first = true;
        for (String[] property : _set.properties) {
            writeText(_txt.append(first ? "\n" : ",\n").append(_indent).append("{"), "Name", property[0]);
            writeText(_txt.append(", "), "Value", property[1]);
            _txt.append("}");
            first = false;
        }
        _txt.append("]}");
    }

    private void writeExtent(StringBuilder _txt) {
        double[] val;

        val = new double[]{
            extent.XMin, extent.YMin, extent.ZMin, extent.MMin, extent.XMax, extent.YMax, extent.ZMax, extent.MMax
        };
        for (int i = 0; i < val.length; i++)
            _txt.append(i > 0 ? ", " : "").append("\"").append(EXTENT_NAMES[i]).append("\": ").append(val[i]);
    }

    private static void writeText(StringBuilder _txt, String _name, String _value) {
        _txt.append("\"").append(_name).append("\": \"");
        for (char c : _value.toCharArray()) {
            if (c == '"' || c == '\\')
                _txt.append('\\').append(c);
            else if (c < ' ')
                _txt.append(String.format("\\u%04x", (int) c));
            else
                _txt.append(c);
        }
        _txt.append("\"");
    }
}
