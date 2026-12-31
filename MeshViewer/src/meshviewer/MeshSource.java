/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * MeshViewer sample - a mesh or a dataset of a file, and how to open it.
 */
package meshviewer;

import RemObjects.Elements.System.VarParameter;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import tatukgis.jdk.TGIS_Layer;
import tatukgis.jdk.TGIS_LayerInfo;
import tatukgis.jdk.TGIS_LayerMDAL;
import tatukgis.jdk.TGIS_LayerMDALGrid;
import tatukgis.jdk.TGIS_LayerMDALRaster;
import tatukgis.jdk.TGIS_LayerMDALVector;
import tatukgis.jdk.TGIS_MDALLayerInfo;
import tatukgis.jdk.TGIS_Utils;

/**
 * What to open from a file.
 */
class MeshSource {

    // drivers written after "?" in the path
    static final String DRIVER_COMPOUND = "DK-MDAL";
    static final String DRIVER_GRID     = "DK-MDAL-GRID";
    static final String DRIVER_VECTOR   = "DK-MDAL-VECTOR";

    private final File file;

    private String driver  = DRIVER_COMPOUND;
    private int    mesh    = -1;
    private int    group   = -1;
    private String dataset = "";
    private int    band;

    MeshSource(File _file) {
        file = _file;
    }

    /**
     * Source for a row of the list of meshes and datasets.
     */
    MeshSource(File _file, TGIS_MDALLayerInfo _info, String _driver) {
        file = _file;
        driver = _driver;
        mesh = _info.MeshIndex;
        group = _info.GroupIndex;

        // a dataset of a raster is chosen for a grid; a mesh has groups instead
        if (_info.IsRaster && DRIVER_GRID.equals(_driver)) {
            band = _info.RasterBand;
            if (band == 0 && _info.DatasetName != null)
                dataset = _info.DatasetName;
        }
    }

    File getFile() {
        return file;
    }

    int getGroup() {
        return group;
    }

    /**
     * True for a row with a mesh, false for a row with its dataset.
     */
    static boolean isMesh(TGIS_MDALLayerInfo _info) {
        return _info.DatasetName == null || _info.DatasetName.isEmpty();
    }

    /**
     * Lists meshes and datasets of a file.
     *
     * @return empty list if MDAL cannot read the file
     */
    static List<TGIS_MDALLayerInfo> list(File _file) {
        List<TGIS_MDALLayerInfo> res;
        TGIS_LayerMDAL           layer;

        res = new ArrayList<>();
        layer = new TGIS_LayerMDAL();
        try {
            if (layer.PreRecognize(_file.getPath(), new VarParameter<String>(""))) {
                layer.setPath(_file.getPath());
                for (TGIS_LayerInfo info : layer.GetAvailableLayers())
                    res.add((TGIS_MDALLayerInfo) info);
            }
        }
        finally {
            layer.Dispose();
        }
        return res;
    }

    /**
     * Source of a file with nothing to choose.
     *
     * @return null if there is more than one way to open the file
     */
    static MeshSource direct(File _file) {
        List<TGIS_MDALLayerInfo> infos;
        int                      meshes;

        infos = list(_file);
        meshes = 0;
        for (TGIS_MDALLayerInfo info : infos) {
            if (isMesh(info))
                meshes++;
        }
        if (meshes != 1) return null;

        if (infos.get(0).IsRaster)
            return infos.size() == 2 ? new MeshSource(_file, infos.get(1), DRIVER_GRID) : null;

        // datasets of a very big mesh are not listed
        return infos.size() > 1 ? new MeshSource(_file) : null;
    }

    /**
     * Makes a layer, not opened yet.
     *
     * @return null if the file is not recognized
     */
    TGIS_Layer createLayer() {
        TGIS_Layer res;

        res = TGIS_Utils.GisCreateLayer(file.getName(), file.getPath() + "?" + driver);
        if (res instanceof TGIS_LayerMDAL)
            ((TGIS_LayerMDAL) res).setMeshIndex(mesh);
        else if (res instanceof TGIS_LayerMDALGrid)
            ((TGIS_LayerMDALGrid) res).setMeshIndex(mesh);
        else if (res instanceof TGIS_LayerMDALVector)
            ((TGIS_LayerMDALVector) res).setMeshIndex(mesh);
        else if (res instanceof TGIS_LayerMDALRaster) {
            ((TGIS_LayerMDALRaster) res).setSubDatasetPath(dataset);
            if (band > 0)
                ((TGIS_LayerMDALRaster) res).getParams().getPixel().setGridBand(band);
        }
        return res;
    }
}
