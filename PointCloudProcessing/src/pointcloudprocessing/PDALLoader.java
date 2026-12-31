/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * PointCloudProcessing sample - loading of the native PDAL library.
 *
 * On Windows the library uses other DLL files with the same names as files of
 * Java. Windows does not load a DLL if another one with its name is already in
 * the process, and then PDAL gets a wrong file and cannot be loaded:
 *   - freetype.dll of Java 8 is loaded with the first text drawn by Swing, so
 *     PDAL must be loaded before any Swing code
 *   - msvcp140.dll is loaded at the start of newer versions of Java, so it
 *     cannot be older than the file delivered with PDAL. The library was loaded
 *     by Java 8 (1.8.0_242) and 21 (21.0.7), but not by 11.0.15 and 17.0.9
 */
package pointcloudprocessing;

import java.io.File;
import tatukgis.jdk.TGIS_FilePDAL;

/**
 * Loads the PDAL library.
 */
class PDALLoader {

    // folder of the library
    private static final File FOLDER = new File("x64").getAbsoluteFile();

    private static boolean loaded;

    private PDALLoader() {
    }

    /**
     * Loads the library from the folder, or from the system path.
     */
    static void load() {
        if (FOLDER.isDirectory())
            TGIS_FilePDAL.setLibraryPath(FOLDER.getPath());
        loaded = TGIS_FilePDAL.IsLibraryAvailable();
    }

    static boolean isLoaded() {
        return loaded;
    }

    /**
     * What to check if the library cannot be loaded.
     */
    static String getHelp() {
        return "PDAL cannot be loaded by Java " + System.getProperty("java.version") + " ("
            + System.getProperty("os.arch") + ").\n"
            + "- Copy all files of GDAL_enhanced.X64, with the proj subfolder, to " + FOLDER + "\n"
            + "- The library is only 64-bit, so Java must be 64-bit too.\n"
            + "- msvcp140.dll in the bin folder of Java cannot be older than the one delivered with PDAL; "
            + "use Java 8 or 21.";
    }
}
