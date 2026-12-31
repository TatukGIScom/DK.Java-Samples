/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * BIMViewer sample - export of a building and reading of its structure.
 */
package bimviewer;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import tatukgis.jdk.TGIS_BusyEvent;
import tatukgis.jdk.TGIS_LayerSHP;
import tatukgis.jdk.TGIS_LayerSqlJdbc;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_ShapeType;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.rtl.TStringList;

/**
 * Files with buildings. The structure is stored in a .json file with the same
 * name as the layer, or in the table ifcMetadata of a SQLite database.
 */
final class BimStorage {

    static final String TTKLS_EXT = ".ttkls";

    private static final String DB_EXT = ".db";
    private static final String STYLE_EXT = ".ttkstyle";

    private BimStorage() {
    }

    // -------------------------------------------------------------------------
    // reading
    // -------------------------------------------------------------------------

    /**
     * Reads the structure of a layer.
     *
     * @return null if there is no structure
     */
    static BimElement loadStructure(File _layer) throws IOException, SQLException {
        File file;

        if (_layer.getName().toLowerCase().endsWith(TTKLS_EXT)) {
            file = withExtension(_layer, DB_EXT);
            return file.isFile() ? loadFromDatabase(file, tableName(_layer)) : null;
        }

        file = withExtension(_layer, ".json");
        if (!file.isFile()) return null;
        return BimElement.fromJSON(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
    }

    private static BimElement loadFromDatabase(File _database, String _table) throws SQLException {
        try (Connection con = connect(_database)) {
            // databases made by other programs have no table with metadata
            try (ResultSet tables = con.getMetaData().getTables(null, null, "ifcMetadata", null)) {
                if (!tables.next()) return null;
            }
            try (PreparedStatement sql = con.prepareStatement("SELECT ifcdata FROM ifcMetadata WHERE name=?")) {
                sql.setString(1, _table);
                try (ResultSet res = sql.executeQuery()) {
                    return res.next() ? BimElement.fromJSON(res.getString(1)) : null;
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // export
    // -------------------------------------------------------------------------

    /**
     * Exports geometry with the style to SHP and the structure to JSON.
     */
    static void exportToSHP(TGIS_LayerVector _layer, BimElement _project, File _file, TGIS_BusyEvent _busy)
        throws IOException {
        TGIS_LayerSHP shp;

        shp = new TGIS_LayerSHP();
        try {
            shp.setPath(_file.getPath());
            importLayer(shp, _layer, _busy);
            shp.getParamsList().SaveToFile(_file.getPath() + STYLE_EXT);
        }
        finally {
            shp.Dispose();
        }
        Files.write(withExtension(_file, ".json").toPath(), _project.toJSON().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Exports geometry with the style and the structure to a SQLite database.
     *
     * @param _file .ttkls file with the description of the layer, the database
     *              is made in the same folder
     */
    static void exportToSQLite(TGIS_LayerVector _layer, BimElement _project, File _file, TGIS_BusyEvent _busy)
        throws SQLException {
        TGIS_LayerSqlJdbc sql;
        TStringList       lst;
        File              database;

        database = withExtension(_file, DB_EXT);

        // The file has a relative path, so the folder can be moved. The export
        // uses the full path, marked by "//", because the file is not open.
        lst = new TStringList();
        lst.setText(connection(tableName(_file), database.getName(), "\r\n"));
        lst.SaveToFile(_file.getPath());

        sql = new TGIS_LayerSqlJdbc();
        try {
            sql.setPath(connection(
                tableName(_file), "//" + database.getPath().replace('\\', '/'), "\\n"
            ) + TTKLS_EXT);
            importLayer(sql, _layer, _busy);
            sql.getParamsList().SaveToFile(_file.getPath() + STYLE_EXT);
        }
        finally {
            sql.Dispose();
        }

        try (Connection con = connect(database)) {
            try (Statement cmd = con.createStatement()) {
                cmd.executeUpdate("CREATE TABLE IF NOT EXISTS ifcMetadata (name TEXT, ifcdata TEXT)");
            }
            try (PreparedStatement cmd = con.prepareStatement("DELETE FROM ifcMetadata WHERE name=?")) {
                cmd.setString(1, tableName(_file));
                cmd.executeUpdate();
            }
            try (PreparedStatement cmd = con.prepareStatement("INSERT INTO ifcMetadata VALUES (?, ?)")) {
                cmd.setString(1, tableName(_file));
                cmd.setString(2, _project.toJSON());
                cmd.executeUpdate();
            }
        }
    }

    /**
     * Description of a SQL layer. It is the content of a .ttkls file; the same
     * text with \n between lines and the extension at the end can be used
     * instead of the path of a file.
     */
    private static String connection(String _table, String _database, String _eol) {
        return "[TatukGIS Layer]" + _eol +
               "Storage=Native" + _eol +
               "Dialect=SQLITE" + _eol +
               "Layer=" + _table + _eol +
               "JDBC=jdbc:sqlite:" + _database + _eol +
               "Driver=org.sqlite.JDBC" + _eol;
    }

    private static void importLayer(TGIS_LayerVector _output, TGIS_LayerVector _input, TGIS_BusyEvent _busy) {
        _output.setBusyEvent(_busy);
        _output.setCS(_input.getCS());
        _output.ImportLayer(_input, _input.getExtent(), TGIS_ShapeType.MultiPatch, "", false);
        _output.getParamsList().Assign(_input.getParamsList());
    }

    // -------------------------------------------------------------------------
    // names
    // -------------------------------------------------------------------------

    private static Connection connect(File _database) throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + _database.getPath());
    }

    private static String tableName(File _file) {
        return TGIS_Utils.GisCanonicalSQLName(withExtension(_file, "").getName());
    }

    /**
     * Changes the extension of a file.
     */
    static File withExtension(File _file, String _extension) {
        String name;
        int    pos;

        name = _file.getName();
        pos = name.lastIndexOf('.');
        if (pos > 0)
            name = name.substring(0, pos);
        return new File(_file.getAbsoluteFile().getParentFile(), name + _extension);
    }
}
