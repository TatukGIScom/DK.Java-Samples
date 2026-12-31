package projectconvert;

import tatukgis.jdk.TGIS_ViewerBmp;

public class ProjectConvert {
    
    public static void main(String[] args) {
        TGIS_ViewerBmp GIS;
        String path;
        if (args.length != 1){
            System.out.println("TatukGIS Samples - TTKGP -> TTKPROJECT converter");
            System.out.println("Enter path of the TTKGP project. TTKPROJECT output will be placed in the same directory.");
            System.out.println("TTKGP file will be kept in its place after conversion.");
            System.out.println("Usage: projectconvert path_to_ttkgp_file");

        }else{
            path = args[0];
            if (!new java.io.File(path).isFile()) {
                System.out.println("### ERROR: File not found: " + path);
                return;
            }

            GIS = new TGIS_ViewerBmp();
            GIS.Open(path);
            path = path.replace(".ttkgp", "");
            GIS.SaveProjectAs(path + ".ttkproject");
        }
    }
}
