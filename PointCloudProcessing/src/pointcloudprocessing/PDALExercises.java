/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * PointCloudProcessing sample - exercises of the PDAL workshop.
 *
 * Exercises of https://pdal.io/workshop run by TGIS_PDALPipelineBuilder on
 * small files made from the workshop data. The class has no user interface.
 */
package pointcloudprocessing;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import tatukgis.jdk.TGIS_CSFactory;
import tatukgis.jdk.TGIS_DimensionType;
import tatukgis.jdk.TGIS_FilePDAL;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_Lock;
import tatukgis.jdk.TGIS_PDALDimension;
import tatukgis.jdk.TGIS_PDALPipeline;
import tatukgis.jdk.TGIS_PDALPipelineBuilder;
import tatukgis.jdk.TGIS_PDALPointView;
import tatukgis.jdk.TGIS_PDALReader;
import tatukgis.jdk.TGIS_Point3D;
import tatukgis.jdk.TGIS_Shape;
import tatukgis.jdk.TGIS_ShapeType;
import tatukgis.jdk.TGIS_Utils;

/**
 * Exercises of the PDAL workshop.
 */
class PDALExercises {

    // subfolder with pipeline files
    static final String PIPELINES_FOLDER = "pipelines";

    // files of the data folder
    private static final String IN_INTERESTING = "interesting.las";
    private static final String IN_CSITE       = "CSite1_part.laz";
    private static final String IN_GROUND      = "denoised-ground-only.laz";
    private static final String IN_HILLSHADE   = "hillshade.tif";

    // optional data of the workshop, 350 MB, not installed with samples
    private static final String IN_CSD = "S1C1_csd_004.csd";

    // distance of the search near a point, in feet of interesting.las
    private static final int NEAR_DISTANCE = 500;

    // number of the nearest points to find
    private static final int NEAR_COUNT = 3;

    // number of classes of the histogram
    private static final int HISTOGRAM_BINS = 16;

    // polygon in the middle of CSite1_part.laz
    private static final String CLIP_POLYGON =
        "POLYGON((512400 5403600,512750 5403620,512700 5403850,512450 5403830,512400 5403600))";

    // options of writers.las for coordinates in degrees
    private static final String DEGREES_OPTIONS =
        "\"scale_x\":0.0000001,\"scale_y\":0.0000001,\"offset_x\":\"auto\",\"offset_y\":\"auto\"";

    // indexes of exercises which are more than one pipeline with one output
    private static final int EX_INFO      = 0;
    private static final int EX_NEAR      = 3;
    private static final int EX_BOUNDARY  = 11;
    private static final int EX_CLIP      = 12;
    private static final int EX_MESH      = 14;
    private static final int EX_HISTOGRAM = 15;
    private static final int EX_BATCH     = 16;
    private static final int EX_OPTIONAL  = 18;

    // title, description, name of the output file (or empty)
    private static final String[][] EXERCISES = {
        {"Info and statistics",
         "filters.stats: count, dimensions and statistics of Z, from the metadata (7.1, 7.2).", ""},
        {"Compression: LAS to LAZ",
         "writers.las to a .laz name compresses points (8.1).", "interesting.laz"},
        {"Reprojection to WGS 84",
         "filters.reprojection to EPSG:4326, with a scale suitable for degrees (8.2).", "interesting_wgs84.las"},
        {"Points near the center",
         "filters.crop by a point and a distance, then the 3 nearest points found by a cursor (7.3).", ""},
        {"Thinning by distance",
         "filters.sample keeps points at least 2 m apart, Poisson dart throwing (9.6).", "thin_sample.laz"},
        {"Thinning by voxels",
         "filters.voxelcenternearestneighbor keeps a point for each 2 m voxel (9.6).", "thin_voxel.laz"},
        {"Removing noise",
         "filters.outlier marks noise as class 7, filters.range removes it (9.4).", "clean.laz"},
        {"Ground classification",
         "filters.outlier and filters.smrf find ground, filters.range keeps class 2 (9.7).", "ground.laz"},
        {"DTM raster of ground",
         "writers.gdal interpolates ground points (idw) into a 2 m GeoTIFF (9.8).", "dtm.tif"},
        {"Raster of intensity",
         "writers.gdal writes the mean Intensity of 1 m cells (9.10).", "intensity.tif"},
        {"Raster of classification",
         "filters.smrf classifies ground, writers.gdal writes classes of 1 m cells (9.10).", "classification.tif"},
        {"Boundary and density",
         "filters.hexbin computes the density and the boundary of points (9.1, 9.5).", ""},
        {"Clipping by a polygon",
         "filters.crop keeps points inside a polygon given as WKT (9.2).", "clipped.laz"},
        {"Colorization from a raster",
         "filters.colorization sets Red from a hillshade raster, filters.assign copies it to Green and Blue (9.3).",
         "colored.laz"},
        {"Meshing",
         "filters.delaunay triangulates points; triangles become a vector layer and a PLY file (9.9).",
         "interesting_mesh.ply"},
        {"Histogram of heights",
         "A cursor counts heights into classes, instead of Python and matplotlib (10.1).", ""},
        {"Batch DTM of files",
         "One DTM for each point cloud of the data folder, as a batch of pipelines (12.1).", ""},
        {"Stream mode processing",
         "A pipeline which can be streamed (range, reprojection, writer) keeps few points in memory.",
         "stream_wgs84.laz"},
        {"Georeferencing (optional data)",
         "readers.optech georeferences laser returns with GNSS/IMU (11.1). Copy S1C1_csd_004.csd of the workshop "
         + "(350 MB) to the data folder.", "S1C1_csd_004.laz"}
    };

    private final File dataFolder;
    private final File outFolder;

    PDALExercises(File _dataFolder, File _outFolder) {
        dataFolder = _dataFolder;
        outFolder = _outFolder;
    }

    static int getCount() {
        return EXERCISES.length;
    }

    static String getTitle(int _index) {
        return EXERCISES[_index][0];
    }

    static String getDescription(int _index) {
        return EXERCISES[_index][1];
    }

    // -------------------------------------------------------------------------
    // files
    // -------------------------------------------------------------------------

    private String inPath(String _name) {
        return new File(dataFolder, _name).getPath();
    }

    private String outPath(String _name) {
        return new File(outFolder, _name).getPath();
    }

    /**
     * Path which can be used in JSON.
     */
    private static String slashed(String _path) {
        return _path.replace('\\', '/');
    }

    static boolean hasExtension(File _file, String... _extensions) {
        for (String ext : _extensions) {
            if (_file.getName().toLowerCase(Locale.ROOT).endsWith(ext))
                return true;
        }
        return false;
    }

    static String getNameNoExt(File _file) {
        int pos;

        pos = _file.getName().lastIndexOf('.');
        return pos < 0 ? _file.getName() : _file.getName().substring(0, pos);
    }

    private static List<File> listFiles(File _folder, String... _extensions) {
        List<File> res;
        File[]     files;

        res = new ArrayList<>();
        files = _folder.listFiles();
        if (files != null) {
            Arrays.sort(files);
            for (File file : files) {
                if (hasExtension(file, _extensions))
                    res.add(file);
            }
        }
        return res;
    }

    List<File> listPipelines() {
        return listFiles(new File(dataFolder, PIPELINES_FOLDER), ".json");
    }

    private File batchOutput(File _file) {
        return new File(outFolder, "dtm_" + getNameNoExt(_file) + ".tif");
    }

    // -------------------------------------------------------------------------
    // pipelines
    // -------------------------------------------------------------------------

    /**
     * Center of the 3D extent of interesting.las.
     */
    private TGIS_Point3D nearCenter() {
        TGIS_FilePDAL file;

        file = new TGIS_FilePDAL(inPath(IN_INTERESTING));
        try {
            file.Open();
            return TGIS_Utils.GisPoint3D(
                (file.getExtent().XMin + file.getExtent().XMax) / 2,
                (file.getExtent().YMin + file.getExtent().YMax) / 2,
                (file.getExtent().ZMin + file.getExtent().ZMax) / 2
            );
        }
        finally {
            file.Dispose();
        }
    }

    /**
     * Options of filters.crop which keep points near the center.
     */
    private static String nearCrop(TGIS_Point3D _center) {
        return "\"point\":\"POINT(" + _center.X + " " + _center.Y + " " + _center.Z + ")\","
            + "\"distance\":" + NEAR_DISTANCE;
    }

    /**
     * Makes the pipeline of an exercise.
     */
    private void build(int _index, TGIS_PDALPipelineBuilder _builder) {
        List<File> files;
        String     out;

        out = outPath(EXERCISES[_index][2]);
        switch (_index) {
            case EX_INFO:
                _builder.Reader(inPath(IN_INTERESTING)).Stats();
                break;
            case 1:
                _builder.Reader(inPath(IN_INTERESTING)).WriterLas(out);
                break;
            case 2:
                _builder.Reader(inPath(IN_INTERESTING)).Reproject("EPSG:4326")
                    .Stage("writers.las", "\"filename\":\"" + slashed(out) + "\"," + DEGREES_OPTIONS);
                break;
            case EX_NEAR:
                _builder.Reader(inPath(IN_INTERESTING)).Stage("filters.crop", nearCrop(nearCenter()));
                break;
            case 4:
                _builder.Reader(inPath(IN_CSITE)).Sample(2).WriterLas(out);
                break;
            case 5:
                _builder.Reader(inPath(IN_CSITE)).Voxel(2).WriterLas(out);
                break;
            case 6:
                _builder.Reader(inPath(IN_CSITE)).Outlier(8, 3).Range("Classification![7:7]").WriterLas(out);
                break;
            case 7:
                _builder.Reader(inPath(IN_CSITE)).Assign("Classification = 0").Outlier(8, 2)
                    .Stage("filters.smrf", "\"ignore\":\"Classification[7:7]\"")
                    .Range("Classification[2:2]").WriterLas(out);
                break;
            case 8:
                _builder.Reader(inPath(IN_GROUND)).WriterGdal(out, 2.0, "idw", "Z");
                break;
            case 9:
                _builder.Reader(inPath(IN_CSITE)).WriterGdal(out, 1.0, "mean", "Intensity");
                break;
            case 10:
                _builder.Reader(inPath(IN_CSITE)).Smrf().WriterGdal(out, 1.0, "max", "Classification");
                break;
            case EX_BOUNDARY:
                _builder.Reader(inPath(IN_CSITE)).Hexbin();
                break;
            case EX_CLIP:
                _builder.Reader(inPath(IN_CSITE)).CropPolygon(CLIP_POLYGON).WriterLas(out);
                break;
            case 13:
                // only one dimension can be read from a band; others are copied
                _builder.Reader(inPath(IN_CSITE))
                    .Stage("filters.colorization", "\"raster\":\"" + slashed(inPath(IN_HILLSHADE)) + "\","
                           + "\"dimensions\":\"Red:1:1.0\"")
                    .Range("Red[1:]").Assign("Green = Red").Assign("Blue = Red").WriterLas(out);
                break;
            case EX_MESH:
                _builder.Reader(inPath(IN_INTERESTING)).Delaunay().WriterPly(out);
                break;
            case EX_HISTOGRAM:
                _builder.Reader(inPath(IN_CSITE));
                break;
            case EX_BATCH:
                files = listFiles(dataFolder, ".las", ".laz");
                if (!files.isEmpty())
                    buildDtm(files.get(0), _builder);
                break;
            case 17:
                _builder.Reader(inPath(IN_CSITE)).Range("Classification![7:7]").Reproject("EPSG:4326")
                    .Stage("writers.las", "\"filename\":\"" + slashed(out) + "\"," + DEGREES_OPTIONS);
                break;
            case EX_OPTIONAL:
                _builder.Reader(inPath(IN_CSD)).Reproject("EPSG:32614").Range("Intensity[0:500]").Writer(out);
                break;
        }
    }

    private void buildDtm(File _file, TGIS_PDALPipelineBuilder _builder) {
        _builder.Reader(_file.getPath()).WriterGdal(batchOutput(_file).getPath(), 2.0, "idw", "Z");
    }

    /**
     * Pipeline of an exercise as JSON.
     */
    String getJson(int _index) {
        TGIS_PDALPipelineBuilder builder;

        builder = new TGIS_PDALPipelineBuilder();
        try {
            build(_index, builder);
            return builder.Json();
        }
        finally {
            builder.Dispose();
        }
    }

    /**
     * Runs a pipeline: in the stream mode if possible, otherwise in memory.
     *
     * @return number of points, -1 for the stream mode
     */
    private static long runPipeline(String _json) {
        TGIS_PDALPipeline pipeline;

        pipeline = new TGIS_PDALPipeline(_json);
        try {
            if (pipeline.IsStreamable() && _json.contains("\"writers.")) {
                pipeline.ExecuteAsStream();
                return -1;
            }
            return pipeline.Execute();
        }
        finally {
            pipeline.Dispose();
        }
    }

    // -------------------------------------------------------------------------
    // running
    // -------------------------------------------------------------------------

    /**
     * Runs an exercise.
     */
    PDALResult run(int _index) throws IOException {
        PDALResult               res;
        TGIS_PDALPipelineBuilder builder;
        long                     start;
        String                   title;

        res = new PDALResult();
        title = getTitle(_index);
        if (_index == EX_OPTIONAL && !new File(dataFolder, IN_CSD).exists()) {
            res.log.add(title + ": skipped, the data is not installed.");
            res.log.add(getDescription(_index));
            return res;
        }

        checkFolders();
        start = System.currentTimeMillis();
        switch (_index) {
            case EX_INFO:
                runInfo(getJson(_index), res);
                res.outputs.add(new File(dataFolder, IN_INTERESTING));
                break;
            case EX_NEAR:
                runNear(res);
                res.outputs.add(new File(dataFolder, IN_INTERESTING));
                break;
            case EX_BOUNDARY:
                runBoundary(getJson(_index), res);
                res.outputs.add(new File(dataFolder, IN_CSITE));
                break;
            case EX_HISTOGRAM:
                runHistogram(res);
                res.outputs.add(new File(dataFolder, IN_CSITE));
                break;
            case EX_BATCH:
                runBatch(res);
                break;
            default:
                res.points = runPipeline(getJson(_index));
                res.outputs.add(new File(outFolder, EXERCISES[_index][2]));
                break;
        }

        if (_index == EX_CLIP)
            res.polygonWkt = CLIP_POLYGON;
        else if (_index == EX_MESH) {
            // triangles are read from the pipeline without the writer
            builder = new TGIS_PDALPipelineBuilder();
            res.meshJson = builder.Reader(inPath(IN_INTERESTING)).Delaunay().Json();
            builder.Dispose();
        }

        logOutputs(res);
        logTime(title, start, res);
        return res;
    }

    /**
     * Runs a pipeline file. ${DATA} and ${OUT} in the file are replaced by the
     * folders; names of files like ./exercises/... in pipelines of the workshop
     * are relative to the data folder.
     */
    PDALResult runFile(File _file) throws IOException {
        PDALResult res;
        String     json;
        long       start;
        Matcher    match;
        File       file;

        checkFolders();
        json = new String(Files.readAllBytes(_file.toPath()), StandardCharsets.UTF_8);
        json = json.replace("${DATA}", slashed(dataFolder.getPath()));
        json = json.replace("${OUT}", slashed(outFolder.getPath()));
        json = json.replace("\"./", "\"" + slashed(dataFolder.getPath()) + "/");

        res = new PDALResult();
        start = System.currentTimeMillis();
        res.points = runPipeline(json);

        // show files written to the output folder
        match = Pattern.compile("\"filename\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        while (match.find()) {
            file = new File(match.group(1));
            if (outFolder.equals(file.getParentFile()))
                res.outputs.add(file);
        }

        logOutputs(res);
        logTime(_file.getName(), start, res);
        res.log.add(json);
        return res;
    }

    private void checkFolders() throws IOException {
        if (!dataFolder.isDirectory())
            throw new FileNotFoundException("Sample data not found: " + dataFolder);
        Files.createDirectories(outFolder.toPath());
    }

    private static String format(String _format, Object... _args) {
        return String.format(Locale.US, _format, _args);
    }

    private static void logTime(String _title, long _start, PDALResult _result) {
        String txt;

        txt = _title + ": ";
        if (_result.points > 0)
            txt += _result.points + " points processed";
        else
            txt += "done";
        _result.log.add(0, txt + format(" in %.1f s", (System.currentTimeMillis() - _start) / 1000.0));
    }

    /**
     * Adds sizes of output files to the log.
     */
    private static void logOutputs(PDALResult _result) {
        TGIS_FilePDAL file;
        String        txt;

        for (File output : _result.outputs) {
            if (!output.exists()) {
                _result.log.add("Missing output: " + output);
                continue;
            }

            txt = output.getName() + ": " + output.length() + " bytes";
            if (hasExtension(output, ".las", ".laz")) {
                file = new TGIS_FilePDAL(output.getPath());
                try {
                    file.Open();
                    txt += ", " + file.getPointCount() + " points";
                }
                finally {
                    file.Dispose();
                }
            }
            _result.log.add(txt);
        }
    }

    // -------------------------------------------------------------------------
    // exercises with own code
    // -------------------------------------------------------------------------

    /**
     * Shows dimensions of points and statistics from the metadata.
     */
    private static void runInfo(String _json, PDALResult _result) {
        TGIS_PDALPipeline  pipeline;
        TGIS_PDALPointView view;
        StringBuilder      txt;
        Matcher            match;
        String             wkt;

        pipeline = new TGIS_PDALPipeline(_json);
        try {
            _result.points = pipeline.Execute();
            if (pipeline.getViewCount() == 0) return;

            view = pipeline.getView(0);
            _result.log.add("Points: " + view.getPointCount() + ", point size: " + view.getPointSize() + " bytes");

            txt = new StringBuilder("Dimensions:");
            for (int i = 0; i < view.getDimensionCount(); i++) {
                txt.append(i == 0 ? " " : ", ");
                txt.append(view.getDimension(i).getName());
                txt.append(" (").append(view.getDimension(i).getTypeName()).append(")");
            }
            _result.log.add(txt.toString());

            wkt = view.getWkt();
            if (wkt != null)
                _result.log.add("Spatial reference: " + wkt.substring(0, Math.min(80, wkt.length())) + "...");

            // the object with statistics of Z
            match = Pattern.compile("\\{([^{}]*\"name\": \"Z\"[^{}]*)\\}").matcher(pipeline.getMetadata());
            if (match.find())
                _result.log.add("Statistics: " + match.group(1).replaceAll("\\s+", " ").trim());
        }
        finally {
            pipeline.Dispose();
        }
    }

    /**
     * Finds the nearest points: reads points near the center by a cursor.
     */
    private void runNear(PDALResult _result) {
        TGIS_Point3D    center;
        TGIS_FilePDAL   file;
        TGIS_PDALReader reader;
        double[]        best;
        String[]        info;
        double          dist;
        int             pos;

        best = new double[NEAR_COUNT];
        info = new String[NEAR_COUNT];
        Arrays.fill(best, Double.MAX_VALUE);

        center = nearCenter();
        file = new TGIS_FilePDAL(inPath(IN_INTERESTING));
        try {
            file.setFilters("[{\"type\":\"filters.crop\"," + nearCrop(center) + "}]");
            file.Open();
            reader = file.CreateReader();
            try {
                for (reader.MoveFirst(); !reader.Eof(); reader.MoveNext()) {
                    _result.points++;
                    dist = Math.sqrt(
                        Math.pow(reader.getX() - center.X, 2)
                        + Math.pow(reader.getY() - center.Y, 2)
                        + Math.pow(reader.getZ() - center.Z, 2)
                    );

                    // insert to the sorted list
                    pos = NEAR_COUNT;
                    while (pos > 0 && dist < best[pos - 1])
                        pos--;
                    if (pos == NEAR_COUNT) continue;

                    for (int i = NEAR_COUNT - 1; i > pos; i--) {
                        best[i] = best[i - 1];
                        info[i] = info[i - 1];
                    }
                    best[pos] = dist;
                    info[pos] = format(
                        "  %.2f %.2f %.2f, %.2f ft away",
                        reader.getX(), reader.getY(), reader.getZ(), dist
                    );
                }
            }
            finally {
                reader.Dispose();
            }
        }
        finally {
            file.Dispose();
        }

        _result.log.add(format(
            "Center: %.2f %.2f %.2f, %d points within %d ft",
            center.X, center.Y, center.Z, _result.points, NEAR_DISTANCE
        ));
        _result.log.add("The nearest points:");
        for (String line : info) {
            if (line != null)
                _result.log.add(line);
        }
    }

    /**
     * Reads the density and the boundary from the metadata.
     */
    private static void runBoundary(String _json, PDALResult _result) {
        TGIS_PDALPipeline pipeline;
        String            meta;
        Matcher           match;

        pipeline = new TGIS_PDALPipeline(_json);
        try {
            _result.points = pipeline.Execute();
            meta = pipeline.getMetadata();
        }
        finally {
            pipeline.Dispose();
        }
        if (meta == null) return;

        match = Pattern.compile("\"boundary\": \"([^\"]*)\"").matcher(meta);
        if (match.find())
            _result.polygonWkt = match.group(1);
        match = Pattern.compile("\"density\": ([0-9.eE+-]+)").matcher(meta);
        if (match.find())
            _result.log.add("Density: " + match.group(1) + " points per square unit");
        _result.log.add("Boundary: " + _result.polygonWkt.length() + " characters of WKT");
    }

    /**
     * Counts heights in classes and draws a histogram as a text.
     */
    private void runHistogram(PDALResult _result) {
        TGIS_FilePDAL   file;
        TGIS_PDALReader reader;
        long[]          bins;
        long            most;
        double          zmin;
        double          step;
        int             bin;
        char[]          bar;

        bins = new long[HISTOGRAM_BINS];
        file = new TGIS_FilePDAL(inPath(IN_CSITE));
        try {
            file.Open();
            zmin = file.getExtent().ZMin;
            step = (file.getExtent().ZMax - zmin) / HISTOGRAM_BINS;
            if (step <= 0) step = 1;

            reader = file.CreateReader();
            try {
                for (reader.MoveFirst(); !reader.Eof(); reader.MoveNext()) {
                    bin = (int) ((reader.getZ() - zmin) / step);
                    bins[Math.max(0, Math.min(HISTOGRAM_BINS - 1, bin))]++;
                    _result.points++;
                }
            }
            finally {
                reader.Dispose();
            }
        }
        finally {
            file.Dispose();
        }

        most = 1;
        for (long cnt : bins)
            most = Math.max(most, cnt);

        _result.log.add("Heights of " + IN_CSITE + ":");
        for (int i = HISTOGRAM_BINS - 1; i >= 0; i--) {
            bar = new char[(int) Math.round(40.0 * bins[i] / most)];
            Arrays.fill(bar, '#');
            _result.log.add(format(
                "  %7.1f - %7.1f m %8d %s", zmin + i * step, zmin + (i + 1) * step, bins[i], new String(bar)
            ));
        }
    }

    /**
     * Makes a DTM for each point cloud of the data folder.
     */
    private void runBatch(PDALResult _result) {
        TGIS_PDALPipelineBuilder builder;

        builder = new TGIS_PDALPipelineBuilder();
        try {
            for (File file : listFiles(dataFolder, ".las", ".laz")) {
                builder.Clear();
                buildDtm(file, builder);
                runPipeline(builder.Json());
                _result.outputs.add(batchOutput(file));
            }
        }
        finally {
            builder.Dispose();
        }
    }

    // -------------------------------------------------------------------------
    // vector layers
    // -------------------------------------------------------------------------

    /**
     * Makes a vector layer of triangles made by a pipeline.
     */
    static TGIS_LayerVector meshLayer(String _json) {
        TGIS_LayerVector   res;
        TGIS_PDALPipeline  pipeline;
        TGIS_PDALPointView view;
        TGIS_PDALDimension dx;
        TGIS_PDALDimension dy;
        TGIS_PDALDimension dz;
        TGIS_Shape         shp;
        int[]              triangles;
        byte[]             buf;
        int                offset;

        res = new TGIS_LayerVector();
        res.setName("Mesh");
        res.Open();

        pipeline = new TGIS_PDALPipeline(_json);
        try {
            pipeline.Execute();
            if (pipeline.getViewCount() == 0) return res;

            view = pipeline.getView(0);
            triangles = view.ReadTriangles();

            // a triangle can use any points, so all of them are needed
            buf = new byte[(int) (view.getPointCount() * view.getPointSize())];
            view.ReadPoints(0, (int) view.getPointCount(), buf);
            dx = view.getDimension(view.IndexOfDimension("X"));
            dy = view.getDimension(view.IndexOfDimension("Y"));
            dz = view.getDimension(view.IndexOfDimension("Z"));

            for (int i = 0; i + 2 < triangles.length; i += 3) {
                shp = res.CreateShape(TGIS_ShapeType.Polygon, TGIS_DimensionType.XYZ);
                shp.Lock(TGIS_Lock.Extent);
                shp.AddPart();
                for (int k = 0; k < 3; k++) {
                    offset = triangles[i + k] * view.getPointSize();
                    shp.AddPoint3D(TGIS_Utils.GisPoint3D(
                        TGIS_PDALPointView.DecodeDouble(buf, offset, dx),
                        TGIS_PDALPointView.DecodeDouble(buf, offset, dy),
                        TGIS_PDALPointView.DecodeDouble(buf, offset, dz)
                    ));
                }
                shp.Unlock();
            }

            if (view.getWkt() != null && !view.getWkt().isEmpty())
                res.setCS(TGIS_CSFactory.ByWKT(view.getWkt()));
        }
        finally {
            pipeline.Dispose();
        }
        return res;
    }

    /**
     * Makes a layer of a polygon given as WKT.
     */
    static TGIS_LayerVector polygonLayer(String _wkt) {
        TGIS_LayerVector res;

        res = new TGIS_LayerVector();
        res.setName("Polygon");
        res.Open();
        res.CreateShape(TGIS_ShapeType.Polygon).ImportFromWKT(_wkt);
        res.RecalcExtent();
        return res;
    }
}
