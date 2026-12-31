/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * MeshViewer sample - loading of the native MDAL library.
 *
 * On Windows the library uses other DLL files with the same names as files of
 * Java, for example freetype.dll of Java 8, which is loaded with the first text
 * drawn by Swing. Windows does not load a DLL if another one with its name is
 * already in the process, so MDAL must be loaded before any Swing code.
 */
package meshviewer;

import java.io.File;
import tatukgis.jdk.TGIS_FileMDAL;

/**
 * Loads the MDAL library.
 */
class MeshLibrary {

    // folder of the library
    private static final File FOLDER = new File("x64").getAbsoluteFile();

    private static boolean loaded;

    private MeshLibrary() {
    }

    /**
     * Loads the library from the folder, or from the system path.
     */
    static void load() {
        if (FOLDER.isDirectory())
            System.setProperty("jna.library.path", FOLDER.getPath());
        loaded = TGIS_FileMDAL.IsLibraryAvailable();
    }

    static boolean isLoaded() {
        return loaded;
    }

    /**
     * Version of the library, or that it is missing.
     */
    static String getVersion() {
        if (!loaded) return "MDAL cannot be loaded";

        return "MDAL " + TGIS_FileMDAL.MDALLibraryVersion() + ", " + TGIS_FileMDAL.DriverCount() + " drivers";
    }

    /**
     * What to check if the library cannot be loaded.
     */
    static String getHelp() {
        return "MDAL cannot be loaded by Java " + System.getProperty("java.version") + " ("
            + System.getProperty("os.arch") + ").\n"
            + "Copy all files of GDAL_enhanced.X64 to " + FOLDER + "\n"
            + "The library is only 64-bit, so Java must be 64-bit too.";
    }
}
