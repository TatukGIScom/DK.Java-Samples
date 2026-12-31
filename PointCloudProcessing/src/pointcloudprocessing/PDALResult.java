/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * PointCloudProcessing sample - result of an exercise.
 */
package pointcloudprocessing;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Log of an exercise and what can be shown on the map.
 */
class PDALResult {

    // lines which describe what was done
    final List<String> log = new ArrayList<>();

    // files to show: point clouds and rasters
    final List<File> outputs = new ArrayList<>();

    // polygon to show: a boundary or a clipping polygon
    String polygonWkt = "";

    // pipeline of a mesh
    String meshJson = "";

    // number of points of the last pipeline, -1 for the stream mode
    long points;
}
