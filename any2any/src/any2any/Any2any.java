package any2any;

import tatukgis.jdk.TGIS_Layer;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_ShapeType;
import tatukgis.jdk.TGIS_Utils;

public class Any2any {

    public static void main(String[] args) {
        TGIS_Layer la;
        TGIS_LayerVector lm;
        TGIS_LayerVector ll;
        int shape_type;

        System.out.println("TatukGIS Samples - ANY->ANY converter ( Vector files only )");
        if(args.length != 3){
            System.out.println("Usage: ANY2ANY source_file destination_file shape_type");
            System.out.println("Where shape_type:");
            System.out.println("    A - Arc");
            System.out.println("    G - polygon");
            System.out.println("    P - Point");
            System.out.println("    M - Multipoint");
            return;
        }else{            
            la = TGIS_Utils.GisCreateLayer("", args[0]);
            if(!(la instanceof TGIS_LayerVector)){
                System.out.println("ERROR: " + args[0] + " is not a vector file");
                return;
            }
            lm = (TGIS_LayerVector)la;
            lm.Open();
            
            switch( args[2].toUpperCase() ){
                case "A": shape_type = TGIS_ShapeType.Arc; break;
                case "G": shape_type = TGIS_ShapeType.Polygon; break;
                case "P": shape_type = TGIS_ShapeType.Point; break;
                case "M": shape_type = TGIS_ShapeType.MultiPoint; break;
                default : shape_type = TGIS_ShapeType.Unknown; break;
            }
            
            la = TGIS_Utils.GisCreateLayer("", args[1]);
            
            if(!(la instanceof TGIS_LayerVector)){
                System.out.println("ERROR: " + args[1] + " is not a vector file");
                return;
            }
            ll = (TGIS_LayerVector)la;
            
            ll.ImportLayer(lm, lm.getExtent(), shape_type, "", false);
            
        }
    }
    
}
