/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * SQLWizard sample - formats in which layers can be stored in a database.
 */
package sqlwizard;

import java.util.Arrays;

/**
 * Format of layers in a database.
 */
enum StorageType {

    NATIVE("Native", false),
    OPENGISBLOB("OpenGisBlob", false),
    OPENGISBLOB2("OpenGisBlob2", false),
    PIXELSTORE2("PixelStore2", true),
    GEOPACKAGE("Gpkg", false, "SQLITE"),
    POSTGIS("PostGis", false, "POSTGRESQL"),
    KATMAI("Katmai", false, "MSSQL"),
    GEOMEDIA("Geomedia", false, "MSSQL", "ORACLE", "MSJET"),
    GEOMEDIAMSSPATIAL("GeomediaMsSpatial", false, "MSSQL"),
    GEOMEDIAORACLESPATIAL("GeomediaOracleSpatial", false, "ORACLE"),
    PERSONALGDB("PersonalGdb", false, "MSJET"),
    SPATIALWARE("SpatialWare", false, "MSSQL"),
    ORACLESPATIAL("OracleSpatial", false, "ORACLE"),
    ORACLESPATIALPC("OracleSpatialPc", false, "ORACLE"),
    ORACLESPATIALTIN("OracleSpatialTin", false, "ORACLE"),
    ORACLEGEORASTER("OracleGeoraster", true, "ORACLE"),
    SDEBINARY("SdeBinary", false, "MSSQL", "ORACLE"),
    SDERASTER("SdeRaster", true, "MSSQL", "ORACLE"),
    DB2SPATIALEXTENDER("DB2SpatialExtender", false, "DB2"),
    IFXSPATIALDATABLADE("IfxSpatialDataBlade", false, "INFORMIX"),
    ANYWHERESPATIAL("AnywhereSpatial", false, "SYBASE");

    private final String   storage;
    private final boolean  raster;
    private final String[] dialects;

    /**
     * @param _storage  value of the Storage parameter
     * @param _raster   true for pixel layers
     * @param _dialects dialects with this storage; empty for all dialects
     */
    StorageType(String _storage, boolean _raster, String... _dialects) {
        storage = _storage;
        raster = _raster;
        dialects = _dialects;
    }

    /**
     * Extension of a file with a description of the layer.
     */
    String getExtension() {
        return raster ? ".ttkps" : ".ttkls";
    }

    boolean isSupported(String _dialect) {
        return dialects.length == 0 || Arrays.asList(dialects).contains(_dialect);
    }

    @Override
    public String toString() {
        return storage;
    }
}
