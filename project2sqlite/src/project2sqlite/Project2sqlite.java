/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * project2sqlite sample - console converter that moves vector layers of
 * a project (e.g. shapefiles) to a SQLite database (Java).
 *
 * How it works:
 *   - The source project is opened in an off-screen viewer (TGIS_ViewerBmp)
 *   - The configuration of the source project is copied to the output project
 *   - Each vector layer is imported to a SQL layer, and the layer of the output
 *     project points to this SQL layer
 *   - The output project is saved; files of the source layers are not changed
 *   - Pixel layers are skipped
 *
 * Usage:
 *   project2sqlite InputProject OutputProject [db [embedded|ttkls]]
 *
 * Parameters:
 *   InputProject    source project file
 *   OutputProject   output project file, must have the same extension
 *   db              path to the SQLite database, relative to the folder of the
 *                   output project (default: Layers.sqlite)
 *   embedded|ttkls  put the connection into the project (default), or create
 *                   a .ttkls file for each layer
 *
 * Key TatukGIS classes and methods used:
 *   TGIS_ViewerBmp                  - off-screen viewer
 *   TGIS_ConfigFactory.CreateConfig - configuration of the output project
 *   TGIS_ConfigProjectIni, TGIS_ConfigProjectXml
 *                                   - project formats .ttkgp and .ttkproject
 *   TGIS_LayerSqlJdbc               - layer in a database
 *   setConnectionPoolId, OpenConnection, ExecuteSQL
 *                                   - connection shared by all layers
 *   TGIS_LayerVector.ImportLayer    - copies shapes from another layer
 *   TGIS_Utils.GisCanonicalSQLName  - layer name usable as a table name
 *   TGIS_Utils.GisPathRelative      - path relative to a folder
 *
 * The SQLite JDBC driver comes with the SQLLayer sample.
 * =============================================================================
 */
package project2sqlite;

import java.io.File;
import tatukgis.jdk.TGIS_Config;
import tatukgis.jdk.TGIS_ConfigFactory;
import tatukgis.jdk.TGIS_ConfigFormat;
import tatukgis.jdk.TGIS_ConfigProjectIni;
import tatukgis.jdk.TGIS_ConfigProjectXml;
import tatukgis.jdk.TGIS_Layer;
import tatukgis.jdk.TGIS_LayerAbstract;
import tatukgis.jdk.TGIS_LayerSqlJdbc;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_ShapeType;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerBmp;
import tatukgis.jdk.TGIS_XmlFile;
import tatukgis.rtl.TStringList;

public class Project2sqlite {

    private static final String TTKLS_EXT = ".ttkls";
    private static final String INI_PATH  = "Path";
    private static final String POOL_ID   = "project2sqlite";

    public static void main(String[] args) {
        System.out.println("TatukGIS Samples - Project->Sqlite converter.");

        if (args.length < 2) {
            System.out.println("Converts vector layers of a project into sqlite database.");
            System.out.println("Usage : ");
            System.out.println("  project2sqlite InputProject OutputProject [db [embedded|ttkls]]");
            System.out.println("Parameters:");
            System.out.println("  InputProject OutputProject - paths to project files (must have the same extension)");
            System.out.println("Optional parameters:");
            System.out.println("  db - path to sqlite database");
            System.out.println("  embedded|ttkls - use embedded path to database in project or create ttkls");
            return;
        }

        try {
            convert(
                args[0],
                new File(args[1]).getAbsoluteFile(),
                args.length > 2 ? args[2] : "Layers.sqlite",
                !(args.length > 3 && args[3].equals("ttkls"))
            );
        }
        catch (Exception ex) {
            System.out.println("### ERROR: " + ex.getMessage());
            System.exit(1);
        }
    }

    /**
     * Converts the project.
     *
     * @param _input    source project
     * @param _output   output project
     * @param _database path to the database, relative to the output project
     * @param _embedded true to put connections into the project
     */
    private static void convert(String _input, File _output, String _database, boolean _embedded) {
        TGIS_ViewerBmp     vwr;
        TGIS_Config        prj;
        TGIS_LayerAbstract la;
        TGIS_LayerVector   lv;
        TGIS_LayerSqlJdbc  db;
        TStringList        imported;
        TStringList        sqlPaths;
        File               folder;
        File               database;
        int                pos;

        folder = _output.getParentFile();
        if (!folder.isDirectory())
            throw new IllegalArgumentException("Directory " + folder + " not found");

        database = new File(_database);
        if (!database.isAbsolute())
            database = new File(folder, _database);

        vwr = new TGIS_ViewerBmp(128, 128);
        db = new TGIS_LayerSqlJdbc();
        try {
            vwr.Open(_input);
            System.out.println(" Opening project file: " + _input + " (" + vwr.getItems().getCount() + " layers)");

            prj = createProject((TGIS_Config) vwr.getProjectFile(), _output);

            // Layers with the same path to the database and the same pool id share
            // one connection. This object keeps it open for all layers. Without
            // waiting for the disk after each shape the import is much faster.
            db.setPath(connection("CONNECTION", databaseUrl(database), "\\n"));
            db.setConnectionPoolId(POOL_ID);
            db.OpenConnection();
            db.ExecuteSQL("PRAGMA synchronous=OFF");

            // paths of source layers already imported, and of their SQL layers
            imported = new TStringList();
            sqlPaths = new TStringList();

            System.out.println("  Importing layers :");
            for (int i = 0; i < vwr.getItems().getCount(); i++) {
                la = vwr.getItems().getItems(i);
                System.out.print("  " + (i + 1) + ". " + ((TGIS_Layer) la).getName() + " ... ");

                if (!(la instanceof TGIS_LayerVector)) {
                    System.out.println("skipped!");
                    continue;
                }

                lv = (TGIS_LayerVector) la;
                pos = imported.IndexOf(lv.getPath());
                if (pos < 0) {
                    pos = imported.Add(lv.getPath());
                    sqlPaths.Add(importLayer(lv, folder, database, _embedded));
                }
                // otherwise the same file is used by several layers

                setLayerPath(prj, lv, sqlPaths.getStrings(pos));
                System.out.println("ok!");
            }

            System.out.println(" Saving new project: " + _output);
            prj.Save();
            prj.Dispose();
        }
        finally {
            db.Dispose();
            vwr.Dispose();
        }
    }

    /**
     * Configuration of the output project as a copy of the source project.
     */
    private static TGIS_Config createProject(TGIS_Config _source, File _output) {
        TGIS_Config prj;
        TStringList lst;

        prj = TGIS_ConfigFactory.CreateConfig(null, _output.getPath());

        lst = new TStringList();
        if (_source != null)
            _source.GetStrings(lst);

        if (prj.getConfigFormat() == TGIS_ConfigFormat.Ini) {
            ((TGIS_ConfigProjectIni) prj).getIniObj().SetStrings(lst);
        }
        else {
            prj.ClearActiveSection();
            ((TGIS_ConfigProjectXml) prj).getIniObj().SetStrings(lst);
        }
        return prj;
    }

    /**
     * Copies the layer to the database.
     *
     * @return path of the SQL layer, relative to the folder
     */
    private static String importLayer(
        TGIS_LayerVector _layer,
        File             _folder,
        File             _database,
        boolean          _embedded
    ) {
        TGIS_LayerSqlJdbc lsv;
        TStringList       lst;
        String            jdbc;
        String            name;

        // The path in the output is relative, so the folder can be moved. Here
        // the full path is used, because the output project is not open.
        name = TGIS_Utils.GisCanonicalSQLName(_layer.getName());
        jdbc = "jdbc:sqlite:" + TGIS_Utils.GisPathRelative(_folder.getPath() + File.separator, _database.getPath());

        lsv = new TGIS_LayerSqlJdbc();
        try {
            lsv.setCS(_layer.getCS());
            lsv.setPath(connection(name, databaseUrl(_database), "\\n"));
            lsv.setConnectionPoolId(POOL_ID);

            lsv.ImportLayer(_layer, _layer.getExtent(), TGIS_ShapeType.Unknown, "", false);
        }
        finally {
            lsv.Dispose();
        }

        if (_embedded)
            return connection(name, jdbc, "\\n");

        lst = new TStringList();
        lst.setText(connection(name, jdbc, "\r\n"));
        lst.Delete(lst.getCount() - 1); // the extension
        lst.SaveToFile(new File(_folder, name + TTKLS_EXT).getPath());
        return name + TTKLS_EXT;
    }

    /**
     * Address of the database for the driver; "//" marks a full path which has
     * to be used without any changes.
     */
    private static String databaseUrl(File _database) {
        return "jdbc:sqlite://" + _database.getPath().replace('\\', '/');
    }

    /**
     * Description of a SQL layer. It is the content of a .ttkls file; the same
     * text with \n between lines and the extension at the end can be used
     * instead of the path of a file.
     */
    private static String connection(String _table, String _jdbc, String _eol) {
        return "[TatukGIS Layer]" + _eol +
               "Storage=Native" + _eol +
               "Dialect=SQLITE" + _eol +
               "Layer=" + _table + _eol +
               "JDBC=" + _jdbc + _eol +
               "Driver=org.sqlite.JDBC" + _eol +
               TTKLS_EXT;
    }

    /**
     * Changes the path of the layer in the output project.
     */
    private static void setLayerPath(TGIS_Config _prj, TGIS_LayerVector _layer, String _path) {
        TGIS_XmlFile xml;

        _prj.SetLayer(_layer);
        if (_prj.getConfigFormat() == TGIS_ConfigFormat.Ini) {
            _prj.WriteString(INI_PATH, _path, "");
        }
        else {
            // the path is an attribute of the layer, not of its first section
            xml = ((TGIS_ConfigProjectXml) _prj).getIniObj();
            xml.SetLayer(_layer.getName());
            xml.WriteAttribute(INI_PATH, _path);
        }
    }
}
