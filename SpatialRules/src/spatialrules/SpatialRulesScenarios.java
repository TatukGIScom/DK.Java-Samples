/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * SpatialRules sample - the scenarios (Java Swing).
 *
 * Every scenario is one method that builds a small map: layers, rules and
 * mistakes made on purpose. Read a method from the top to the bottom like a
 * tutorial: the text given to step() is also shown in the window of the sample.
 *
 *   waterNetwork       lines and points: valves, pipes and hydrants
 *   roadsAndBuses      lines: ends, crossings, lines on top of lines
 *   parcels            polygons: overlaps, gaps, borders, zones
 *   wrongShapes        geometry that is not valid, and how to correct it
 *   numbersAndOwnRules numbers of shapes, relations, a rule made by your code
 *   mapOfPoland        data from files: rules saved with a project
 *
 * Together they use all kinds of rules (TGIS_SpatialRuleKind).
 * =============================================================================
 */
package spatialrules;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import tatukgis.jdk.TGIS_Color;
import tatukgis.jdk.TGIS_FieldType;
import tatukgis.jdk.TGIS_GeometryFactory;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_Shape;
import tatukgis.jdk.TGIS_SpatialRule;
import tatukgis.jdk.TGIS_SpatialRuleCustomEvent;
import tatukgis.jdk.TGIS_SpatialRuleCustomEventArgs;
import tatukgis.jdk.TGIS_SpatialRuleKind;
import tatukgis.jdk.TGIS_SpatialRuleSeverity;
import tatukgis.jdk.TGIS_SpatialRules;
import tatukgis.jdk.TGIS_SpatialRulesValidator;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerWnd;

/**
 * Builds the maps of the sample.
 */
public class SpatialRulesScenarios {

    /** Field with the name of a shape. */
    public static final String FIELD_NAME = "NAME";

    private final TGIS_ViewerWnd    viewer;
    private final List<String>      text;
    private final String            folder;
    private       TGIS_SpatialRules rules;
    private       int               iStep;
    private       int               iTry;

    /**
     * Creates the builder of the maps shown in the given viewer.
     */
    public SpatialRulesScenarios(TGIS_ViewerWnd _viewer) {
        File dir;

        viewer = _viewer;
        text   = new ArrayList<String>();
        dir    = new File(System.getProperty("java.io.tmpdir"), "SpatialRules");
        dir.mkdirs();
        folder = dir.getPath() + File.separator;
    }

    /** Text of the scenario. */
    public List<String> getText() {
        return text;
    }

    /** Folder for the files that the sample writes. */
    public String getFolder() {
        return folder;
    }

    /**
     * Names for the list of scenarios.
     */
    public static String[] getNames() {
        return new String[] {
            "1. Water network",
            "2. Roads and bus lines",
            "3. Parcels, buildings and zones",
            "4. Wrong shapes and how to correct them",
            "5. Numbers of shapes and your own rules",
            "6. Map of Poland from files"
        };
    }

    /**
     * Closes the map and builds another one.
     */
    public void show(int _index) {
        TGIS_SpatialRulesValidator validator;

        text.clear();
        iStep = 0;
        iTry  = 0;

        viewer.Lock();
        try {
            viewer.Close();

            // Every viewer has one validator. It holds the rules of the open project
            // and checks them. Nothing has to be created or freed.
            validator = viewer.getSpatialRulesValidator();
            rules     = validator.getRules();
            rules.Clear();
            rules.setTolerance(0);

            // needed only for rules of kind Custom; the viewer keeps the validator,
            // and setting the event again replaces the handler
            validator.setCustomRuleEvent(new TGIS_SpatialRuleCustomEvent() {
                @Override
                public void Invoke(Object _sender, TGIS_SpatialRuleCustomEventArgs _e) {
                    doCustomRule(_sender, _e);
                }
            });

            switch (_index) {
                case 0: waterNetwork();       break;
                case 1: roadsAndBuses();      break;
                case 2: parcels();            break;
                case 3: wrongShapes();        break;
                case 4: numbersAndOwnRules(); break;
                case 5: mapOfPoland();        break;
            }

            viewer.FullExtent();
        }
        finally {
            viewer.Unlock();
        }
    }

    // -------------------------------------------------------------------------
    // 1. Water network
    // -------------------------------------------------------------------------

    private void waterNetwork() {
        TGIS_LayerVector pipes;
        TGIS_LayerVector valves;
        TGIS_LayerVector hydrants;
        TGIS_SpatialRule rule;

        about("Rules for lines and points. No topology has to be built: the rules " +
              "work with ordinary vector layers.");

        step("The map has three layers in memory: pipes, valves and hydrants. " +
             "Rules find a layer by its name.");
        pipes    = addLayer("pipes"   , 0x1F5FBF);
        valves   = addLayer("valves"  , 0x2E8B57);
        hydrants = addLayer("hydrants", 0xA02020);

        pipes.AddField("KIND", TGIS_FieldType.String, 10, 0);
        addShape(pipes, "M1", "LINESTRING(0 0,100 0)"   ).SetField("KIND", "MAIN");
        addShape(pipes, "M2", "LINESTRING(100 0,200 0)" ).SetField("KIND", "MAIN");
        // mistake: there is no valve at the upper end of M3
        addShape(pipes, "M3", "LINESTRING(200 0,200 80)").SetField("KIND", "MAIN");
        addShape(pipes, "S1", "LINESTRING(50 0,50 40)"  ).SetField("KIND", "SERVICE");
        addShape(pipes, "S2", "LINESTRING(150 0,150 40)").SetField("KIND", "SERVICE");
        // mistake: S3 crosses M1
        addShape(pipes, "S3", "LINESTRING(20 -30,20 40)").SetField("KIND", "SERVICE");

        addShape(valves, "V1", "POINT(0 0)"  );
        addShape(valves, "V2", "POINT(100 0)");
        // 4 mm from the end of the pipe, see the tolerance below
        addShape(valves, "V3", "POINT(200.004 0)");
        // mistake: V4 is in the same place as V2
        addShape(valves, "V4", "POINT(100 0)");

        addShape(hydrants, "H1", "POINT(50 40)");
        // mistake: H2 is 5 m from the end of S2
        addShape(hydrants, "H2", "POINT(155 40)");
        addShape(hydrants, "H3", "POINT(20 40)");

        step("A rule is one sentence: a source layer, a requirement and often a " +
             "target layer. \"Pipes must start and end at valves\" is " +
             "Rules.Add( EndpointsCoveredBy, pipes, valves ).");
        rule = rules.Add(TGIS_SpatialRuleKind.EndpointsCoveredBy, "pipes", "valves");

        step("SourceQuery limits the rule to some shapes, here to main pipes. " +
             "Message is the text of the problem that your user will read.");
        rule.setSourceQuery("KIND = 'MAIN'");
        rule.setMessage("There must be a valve at both ends of a main pipe");

        step("Hydrants must be at the end of a service pipe, and pipes must not " +
             "cross each other.");
        rule = rules.Add(TGIS_SpatialRuleKind.OnEndpointOf, "hydrants", "pipes");
        rule.setTargetQuery("KIND = 'SERVICE'");
        rule.setMessage("The hydrant is not connected");
        rules.Add(TGIS_SpatialRuleKind.NoIntersect, "pipes");

        step("A rule can be a warning. Warnings are listed, but they never stop " +
             "an edit or a save.");
        rule = rules.Add(TGIS_SpatialRuleKind.NoDuplicates, "valves");
        rule.setSeverity(TGIS_SpatialRuleSeverity.Warning);
        rule.setMessage("Two valves are in the same place");

        step("Tolerance 0.01: places closer than 1 cm are the same place, so valve " +
             "V3, 4 mm from the end of its pipe, is right.");
        rules.setTolerance(0.01);

        // Programs that use TGIS_TopoRules keep their rules in text files: source
        // layer, target layer, relation, expected, strong, description.
        writeLines(folder + "network.rules", new String[] {
            "valves,pipes,INTERSECT,True,True,The valve is not on a pipe"
        });

        tryIt("Click All data: 3 errors and 1 warning. Click a problem to see its " +
              "place.");
        tryIt("Click Edit, then hydrant H2 on the map. Drag it to the end of pipe " +
              "S2 and click End edit. Check again: the problem is gone.");
        tryIt("Edit pipe M1 and move its left end away from valve V1. End edit " +
              "finds the mistake before it is in your data.");
        tryIt("Click Import to add the rule of the old file network.rules.");
    }

    // -------------------------------------------------------------------------
    // 2. Roads and bus lines
    // -------------------------------------------------------------------------

    private void roadsAndBuses() {
        TGIS_LayerVector roads;
        TGIS_LayerVector buses;

        about("Rules for networks of lines: ends that are not connected, crossings " +
              "without a node, lines on top of lines.");

        step("Roads have to meet at their ends, so that routes can be found.");
        roads = addLayer("roads", 0x808080);
        addShape(roads, "R1", "LINESTRING(100 0,0 0,0 100,100 100)");
        addShape(roads, "R2", "LINESTRING(100 0,100 100)");
        // mistake: R3 and R4 could be one road, nothing else meets them at (200 50)
        addShape(roads, "R3", "LINESTRING(100 0,200 0,200 50)");
        addShape(roads, "R4", "LINESTRING(200 50,200 100,100 100)");
        // mistake: a dead end
        addShape(roads, "R5", "LINESTRING(100 100,100 150)");
        // mistake: R6 ends on R2, but R2 has no end there
        addShape(roads, "R6", "LINESTRING(100 100,60 50,100 50)");
        // mistake: R7 crosses itself
        addShape(roads, "R7",
                 "LINESTRING(100 0,100 -50,150 -50,150 -25,60 -25,100 0)");

        step("NoDangles finds dead ends and NoPseudoNodes finds roads that could " +
             "be one road. Both can be right on a real map, so they are warnings.");
        rules.Add(TGIS_SpatialRuleKind.NoDangles, "roads").setSeverity(
            TGIS_SpatialRuleSeverity.Warning);
        rules.Add(TGIS_SpatialRuleKind.NoPseudoNodes, "roads").setSeverity(
            TGIS_SpatialRuleSeverity.Warning);

        step("NoTouchInterior: roads may meet only at their ends. " +
             "NoSelfIntersect: a road does not cross itself.");
        rules.Add(TGIS_SpatialRuleKind.NoTouchInterior, "roads");
        rules.Add(TGIS_SpatialRuleKind.NoSelfIntersect, "roads");

        step("Bus lines run on roads. One bus line can use many roads: CoveredBy " +
             "takes all roads together.");
        buses = addLayer("buses", 0xF0A030);
        buses.getParams().getLine().setWidth(-5);
        addShape(buses, "B1", "LINESTRING(0 0,0 100,100 100,100 0)");
        // mistake: the last part does not run on a road
        addShape(buses, "B2", "LINESTRING(200 0,200 100,170 60)");
        // mistake: goes back on the same road
        addShape(buses, "B3", "LINESTRING(0 0,200 0,150 0)");
        rules.Add(TGIS_SpatialRuleKind.CoveredBy, "buses", "roads").setMessage(
            "The bus line leaves the road");

        step("NoSelfOverlap: a bus line may cross itself, but it does not use the " +
             "same road twice.");
        rules.Add(TGIS_SpatialRuleKind.NoSelfOverlap, "buses");

        tryIt("Click All data. The size of a problem of lines is a length.");
        tryIt("Zoom in to road R7 and click Visible map: only problems that you " +
              "can see are listed.");
        tryIt("Clear the check box of a rule in the list and check again. The " +
              "rule stays in the project, but it is not used.");
    }

    // -------------------------------------------------------------------------
    // 3. Parcels, buildings and zones
    // -------------------------------------------------------------------------

    private void parcels() {
        TGIS_LayerVector zones;
        TGIS_LayerVector parcels;
        TGIS_LayerVector buildings;
        TGIS_LayerVector borders;
        TGIS_LayerVector stones;
        TGIS_SpatialRule rule;

        about("Rules for polygons: the classic checks of a land register.");

        step("Parcels must not overlap and there must be no gaps between them. " +
             "The common area of P4 and P5 and the gap next to P6 are mistakes.");
        zones   = addLayer("zones"  , 0xD8D8E8);
        parcels = addLayer("parcels", 0xFBF4D9);
        parcels.AddField("SURVEYED", TGIS_FieldType.String, 3, 0);
        addShape(parcels, "P1", "POLYGON((0 0,0 50,50 50,50 0,0 0))"
                ).SetField("SURVEYED", "YES");
        addShape(parcels, "P2", "POLYGON((50 0,50 50,100 50,100 0,50 0))"
                ).SetField("SURVEYED", "YES");
        addShape(parcels, "P3", "POLYGON((100 0,100 50,150 50,150 0,100 0))"
                ).SetField("SURVEYED", "YES");
        addShape(parcels, "P4", "POLYGON((0 50,0 100,50 100,50 50,0 50))");
        addShape(parcels, "P5", "POLYGON((46 50,46 100,100 100,100 50,46 50))");
        addShape(parcels, "P6", "POLYGON((106 50,100 100,150 100,150 50,106 50))");
        rules.Add(TGIS_SpatialRuleKind.NoOverlap, "parcels");
        rules.Add(TGIS_SpatialRuleKind.NoGaps   , "parcels");

        step("Planning zones cover all parcels. Two zones may cover one parcel " +
             "together (CoveredBy). P3 and P6 reach out of the zones.");
        addShape(zones, "Z1", "POLYGON((-10 -10,-10 110,75 110,75 -10,-10 -10))");
        addShape(zones, "Z2", "POLYGON((75 -10,75 110,140 110,140 -10,75 -10))");
        rules.Add(TGIS_SpatialRuleKind.CoveredBy, "parcels", "zones").setMessage(
            "There is no zone for a part of the parcel");

        step("A building stands on one parcel (CoveredByOne). B2 stands on two.");
        buildings = addLayer("buildings", 0xC9A9A0);
        addShape(buildings, "B1", "POLYGON((10 10,10 30,30 30,30 10,10 10))");
        addShape(buildings, "B2", "POLYGON((90 10,90 25,110 25,110 10,90 10))");
        rules.Add(TGIS_SpatialRuleKind.CoveredByOne, "buildings", "parcels"
                 ).setMessage("The building must stand on one parcel");

        step("Border lines cover the whole border of surveyed parcels " +
             "(BoundaryCoveredBy). The line on the right side of P3 is missing.");
        borders = addLayer("borders", 0x2E8B57);
        borders.getParams().getLine().setWidth(-3);
        addShape(borders, "L1", "LINESTRING(0 0,150 0)"   );
        addShape(borders, "L2", "LINESTRING(0 50,150 50)" );
        addShape(borders, "L3", "LINESTRING(0 0,0 50)"    );
        addShape(borders, "L4", "LINESTRING(50 0,50 50)"  );
        addShape(borders, "L5", "LINESTRING(100 0,100 50)");
        rule = rules.Add(TGIS_SpatialRuleKind.BoundaryCoveredBy, "parcels", "borders");
        rule.setSourceQuery("SURVEYED = 'YES'");
        rule.setMessage("A border line is missing");

        step("Border stones stand on borders of parcels (CoveredByBoundary). S3 " +
             "stands inside of a parcel.");
        stones = addLayer("stones", 0x303030);
        addShape(stones, "S1", "POINT(0 0)"  );
        addShape(stones, "S2", "POINT(50 50)");
        addShape(stones, "S3", "POINT(25 70)");
        rules.Add(TGIS_SpatialRuleKind.CoveredByBoundary, "stones", "parcels");

        tryIt("Click All data. The size of a problem of polygons is an area, and " +
              "the map shows exactly the common area or the gap.");
        tryIt("Click Edit, then parcel P6. Drag its lower left corner to the " +
              "corner of P3: it snaps to it. After End edit the gap is closed.");
        tryIt("Double click a rule to see it in the window for rules, with a " +
              "picture of a right and a wrong example.");
    }

    // -------------------------------------------------------------------------
    // 4. Wrong shapes and how to correct them
    // -------------------------------------------------------------------------

    private void wrongShapes() {
        TGIS_LayerVector lakes;
        TGIS_LayerVector rivers;
        TGIS_SpatialRule rule;

        about("Shapes with a wrong geometry give wrong areas and fail in buffers, " +
              "overlays and databases. Find them, see what is wrong and correct " +
              "them.");

        step("ValidGeometry checks crossings, spikes, missing points, parts and " +
             "holes of every shape.");
        lakes = addLayer("lakes", 0xA8D0E8);
        addShape(lakes, "right", "POLYGON((0 0,0 30,30 30,30 0,0 0)," +
                                         "(10 10,20 10,20 20,10 20,10 10))");
        addShape(lakes, "crosses itself",
                 "POLYGON((50 0,80 30,80 0,50 30,50 0))");
        addShape(lakes, "spike",
                 "POLYGON((100 0,100 30,115 30,115 45,115 30,130 30,130 0,100 0))");
        addShape(lakes, "hole outside",
                 "POLYGON((0 50,0 80,30 80,30 50,0 50)," +
                         "(35 60,45 60,45 70,35 70,35 60))");
        addShape(lakes, "parts overlap",
                 "MULTIPOLYGON(((60 50,60 80,80 80,80 50,60 50))," +
                              "((70 60,70 70,95 70,95 60,70 60)))");
        rules.Add(TGIS_SpatialRuleKind.ValidGeometry, "lakes");

        rivers = addLayer("rivers", 0x1F5FBF);
        addShape(rivers, "river",
                 "LINESTRING(0 100,40 120,60 100,30 95,50 125)");
        rules.Add(TGIS_SpatialRuleKind.ValidGeometry, "rivers");

        step("A shape can be valid and still not be what you want: SinglePart finds " +
             "shapes of many parts, MinimumSize finds shapes that are too small.");
        addShape(lakes, "two parts",
                 "MULTIPOLYGON(((110 60,110 80,120 80,120 60,110 60))," +
                              "((125 60,125 80,135 80,135 60,125 60)))");
        addShape(lakes, "tiny", "POLYGON((90 100,90 102,92 102,92 100,90 100))");
        rules.Add(TGIS_SpatialRuleKind.SinglePart, "lakes").setSeverity(
            TGIS_SpatialRuleSeverity.Warning);
        rule = rules.Add(TGIS_SpatialRuleKind.MinimumSize, "lakes");
        rule.setMinSize(10);
        rule.setSeverity(TGIS_SpatialRuleSeverity.Warning);

        step("TGIS_ShapeValidator tells what is wrong with one shape, and " +
             "TGIS_Topology.FixShapeEx makes a right one. See btnFixActionPerformed " +
             "in SpatialRulesUI.java.");

        tryIt("Click All data and choose a problem of the rule \"must have a valid " +
              "geometry\". Click Fix shape: the map shows the wrong places in red " +
              "and the corrected shape in green.");
        tryIt("Click Accept to put the corrected shape into the layer, or Discard " +
              "to leave it as it is.");
        tryIt("A corrected shape can have new parts, and then the rule SinglePart " +
              "reports it. Rules help to see such effects.");
    }

    // -------------------------------------------------------------------------
    // 5. Numbers of shapes and your own rules
    // -------------------------------------------------------------------------

    private void numbersAndOwnRules() {
        TGIS_LayerVector districts;
        TGIS_LayerVector schools;
        TGIS_LayerVector buildings;
        TGIS_LayerVector power;
        TGIS_SpatialRule rule;

        about("Business rules: how many shapes are allowed, which relation is " +
              "right, and checks written in your own code.");

        step("Every district has 1 or 2 schools: the rule Contains with MinCount " +
             "and MaxCount. D2 has no school and D3 has three.");
        districts = addLayer("districts", 0xFBF4D9);
        districts.AddField("MAX_FLOORS", TGIS_FieldType.Number, 5, 0);
        addShape(districts, "D1", "POLYGON((0 0,0 100,60 100,60 0,0 0))"
                ).SetField("MAX_FLOORS", 2);
        addShape(districts, "D2", "POLYGON((60 0,60 100,120 100,120 0,60 0))"
                ).SetField("MAX_FLOORS", 5);
        addShape(districts, "D3", "POLYGON((120 0,120 100,180 100,180 0,120 0))"
                ).SetField("MAX_FLOORS", 10);

        schools = addLayer("schools", 0x1F5FBF);
        addShape(schools, "S1", "POINT(20 80)" );
        addShape(schools, "S2", "POINT(130 80)");
        addShape(schools, "S3", "POINT(150 80)");
        addShape(schools, "S4", "POINT(170 80)");
        // mistake: in no district
        addShape(schools, "S5", "POINT(90 110)");

        rule = rules.Add(TGIS_SpatialRuleKind.Contains, "districts", "schools");
        rule.setMinCount(1);
        rule.setMaxCount(2);
        rule.setMessage("A district needs 1 or 2 schools");
        rules.Add(TGIS_SpatialRuleKind.Inside, "schools", "districts");

        step("Relate is for any other relation of two shapes. With MaxCount 0 the " +
             "relation is forbidden: no building stands under a power line.");
        buildings = addLayer("buildings", 0xC9A9A0);
        buildings.AddField("FLOORS", TGIS_FieldType.Number, 5, 0);
        addShape(buildings, "B1", "POLYGON((10 10,10 25,30 25,30 10,10 10))"
                ).SetField("FLOORS", 2);
        // mistake: 4 floors in a district with 2 floors
        addShape(buildings, "B2", "POLYGON((35 30,35 45,50 45,50 30,35 30))"
                ).SetField("FLOORS", 4);
        // mistake: under the power line
        addShape(buildings, "B3", "POLYGON((80 50,80 70,100 70,100 50,80 50))"
                ).SetField("FLOORS", 5);
        power = addLayer("power", 0xD06020);
        addShape(power, "W1", "LINESTRING(-10 60,190 60)");

        rule = rules.Add(TGIS_SpatialRuleKind.Relate, "buildings", "power");
        rule.setDe9im(TGIS_SpatialRules.RelationMask("INTERSECT"));
        rule.setMinCount(0);
        rule.setMaxCount(0);
        rule.setMessage("A building stands under a power line");

        step("Custom: your code decides. CustomRuleEvent is called for every " +
             "building. It compares FLOORS with MAX_FLOORS of the district. See " +
             "doCustomRule.");
        rule = rules.Add(TGIS_SpatialRuleKind.Custom, "buildings");
        rule.setMessage("The building is too high for its district");

        tryIt("Click All data: 5 errors, one of them found by the code of the " +
              "sample.");
        tryIt("Click Rules and change the largest number of schools to 3. Click " +
              "Check there: the problem of D3 is gone.");
        tryIt("Click Edit, then building B2. Move it into district D2, where 5 " +
              "floors are allowed, and click End edit.");
    }

    /**
     * Called for every shape of the source layer of a rule of kind Custom. The
     * same event serves all such rules of the viewer: _e.getRule() tells which
     * one it is.
     */
    private void doCustomRule(Object _sender, TGIS_SpatialRuleCustomEventArgs _e) {
        TGIS_LayerVector districts;
        TGIS_Shape       district;
        int              floors;
        int              allowed;

        // rules of other projects are not known here
        if (!_e.getRule().getSourceLayer().equals("buildings")) return;
        if (!(viewer.Get("districts") instanceof TGIS_LayerVector)) return;
        districts = (TGIS_LayerVector)viewer.Get("districts");

        district = districts.Locate(_e.getShape().Centroid(), 0);
        if (district == null) return;

        floors  = fieldToInt(_e.getShape().GetField("FLOORS"));
        allowed = fieldToInt(district.GetField("MAX_FLOORS"));
        if (floors > allowed)
            _e.getReport().AddIssue(_e.getRule(), _e.getShape(),
                                    String.format("%s: %d floors, allowed are %d",
                                                  _e.getRule().getMessage(), floors, allowed
                                                 )
                                   );
    }

    // -------------------------------------------------------------------------
    // 6. Map of Poland from files
    // -------------------------------------------------------------------------

    private void mapOfPoland() {
        final String[] FILES = new String[] {
            "country", "cityarea", "pwaters", "lwaters", "rdline", "city"
        };
        final int[] COLORS = new int[] {
            0xFBF4D9, 0xC9A9A0, 0xA8D0E8, 0x70A8D8, 0x808080, 0xA02020
        };
        String           source;
        File[]           found;
        TGIS_LayerVector layer;

        about("The same rules for data from files. Rules are saved with the " +
              "project, and changes are checked before they are saved.");

        source = new File(TGIS_Utils.GisSamplesDataDirDownload(),
                          "World/Countries/Poland/DCW").getPath() + File.separator;
        if (!new File(source + FILES[0] + ".shp").exists()) {
            step("The sample data was not found: " + source);
            return;
        }

        step("The sample works with copies of the files in " + folder +
             ", so that you can save your changes.");
        found = new File(source).listFiles();
        for (int i = 0; i < FILES.length; i++)
            for (File path : found)
                if (path.getName().toLowerCase().startsWith(FILES[i] + "."))
                    copyFile(path, new File(folder + path.getName()));

        step("A project that does not exist yet is opened empty. Then the layers " +
             "are added.");
        new File(folder + "poland.ttkproject").delete();
        viewer.Open(folder + "poland.ttkproject", false);
        for (int i = 0; i < FILES.length; i++) {
            layer = (TGIS_LayerVector)TGIS_Utils.GisCreateLayer(
                      FILES[i], folder + FILES[i] + ".shp"
                    );
            viewer.Add(layer);
            setColor(layer, COLORS[i]);
            layer.getParams().getLine().setWidth(-1);
            layer.getParams().getMarker().setSize(-4);
        }

        step("Rules that the data has to keep are errors.");
        rules.Add(TGIS_SpatialRuleKind.NoOverlap    , "country");
        rules.Add(TGIS_SpatialRuleKind.NoGaps       , "country");
        rules.Add(TGIS_SpatialRuleKind.ValidGeometry, "pwaters");
        rules.Add(TGIS_SpatialRuleKind.Inside       , "city", "country");
        rules.Add(TGIS_SpatialRuleKind.NoDuplicates , "city");

        step("Rules that only give hints are warnings: rivers that cross, roads " +
             "that run on top of each other, towns in lakes.");
        rules.Add(TGIS_SpatialRuleKind.NoIntersect, "lwaters").setSeverity(
            TGIS_SpatialRuleSeverity.Warning);
        rules.Add(TGIS_SpatialRuleKind.NoOverlap, "rdline").setSeverity(
            TGIS_SpatialRuleSeverity.Warning);
        rules.Add(TGIS_SpatialRuleKind.NoOverlap, "cityarea", "pwaters").setSeverity(
            TGIS_SpatialRuleSeverity.Warning);

        step("SaveAll writes the rules into the project file.");
        viewer.SaveAll();

        tryIt("Click All data. These are real mistakes of an old map: a lake that " +
              "crosses itself, a town entered twice, doubled roads.");
        tryIt("Choose the lake with the wrong geometry, then click Fix shape and " +
              "Accept.");
        tryIt("Click Edit, then a town near the border. Move it out of the country " +
              "and click End edit. Accept the mistake, then click Save: you are " +
              "asked again, and No keeps the files as they are.");
        tryIt("Click Open again: the rules come back from the project file.");
    }

    // -------------------------------------------------------------------------
    // helpers
    // -------------------------------------------------------------------------

    /**
     * Text for the window: what the scenario is about.
     */
    private void about(String _text) {
        text.add(_text);
    }

    /**
     * Text for the window: one step of the tutorial.
     */
    private void step(String _text) {
        if (iStep == 0) {
            text.add("");
            text.add("HOW IT IS MADE");
        }
        iStep++;
        text.add(String.format("%d. %s", iStep, _text));
    }

    /**
     * Text for the window: what the user can try.
     */
    private void tryIt(String _text) {
        if (iTry == 0) {
            text.add("");
            text.add("TRY IT");
        }
        iTry++;
        text.add(String.format("%d. %s", iTry, _text));
    }

    /**
     * Adds an empty layer that exists only in memory. The color is 0xRRGGBB.
     */
    private TGIS_LayerVector addLayer(String _name, int _color) {
        TGIS_LayerVector result;

        result = new TGIS_LayerVector();
        result.setName(_name);
        viewer.Add(result);
        result.AddField(FIELD_NAME, TGIS_FieldType.String, 30, 0);

        setColor(result, _color);
        result.getParams().getLine().setWidth(-2);
        result.getParams().getMarker().setSize(-8);
        result.getParams().getLabels().setField(FIELD_NAME);
        result.getParams().getLabels().setDuplicates(true);
        return result;
    }

    private void setColor(TGIS_LayerVector _layer, int _color) {
        TGIS_Color color;

        color = TGIS_Color.FromRGB(_color);
        _layer.getParams().getArea().setColor(color);
        _layer.getParams().getArea().setOutlineColor(TGIS_Color.getGray());
        _layer.getParams().getLine().setColor(color);
        _layer.getParams().getMarker().setColor(color);
        _layer.getParams().getMarker().setOutlineWidth(0);
    }

    /**
     * Adds a shape given as WKT text.
     */
    private TGIS_Shape addShape(TGIS_LayerVector _layer, String _name, String _wkt) {
        TGIS_Shape shp;
        TGIS_Shape result;

        shp = TGIS_GeometryFactory.GisCreateShapeFromWKT(_wkt);
        // the layer keeps its own copy
        result = _layer.AddShape(shp);
        result.SetField(FIELD_NAME, _name);
        return result;
    }

    /**
     * Value of a numeric field as an integer, 0 if it is empty or not a
     * number.
     */
    private static int fieldToInt(Object _value) {
        if (_value instanceof Number)
            return ((Number)_value).intValue();
        try {
            return Integer.parseInt(String.valueOf(_value).trim());
        }
        catch (NumberFormatException e) {
            return 0;
        }
    }

    private static void writeLines(String _path, String[] _lines) {
        try {
            Files.write(new File(_path).toPath(), Arrays.asList(_lines),
                        StandardCharsets.UTF_8);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void copyFile(File _source, File _target) {
        try {
            Files.copy(_source.toPath(), _target.toPath(),
                       StandardCopyOption.REPLACE_EXISTING);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
