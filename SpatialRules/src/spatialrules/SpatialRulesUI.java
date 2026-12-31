/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * SpatialRules sample - rules that shapes of vector layers have to keep
 * (Java Swing).
 *
 * A rule is one sentence: "parcels must not overlap each other", "main pipes
 * must start and end at valves". Rules work with all vector layers. No topology
 * has to be built, and the data is not changed. Use them to
 *   - find mistakes in data that you got from others,
 *   - stop mistakes while a map is edited and before it is saved,
 *   - keep the requirements of your customer together with the project.
 *
 * Choose a scenario from the list at the top. Each one builds another map with
 * its own layers, rules and mistakes made on purpose, and tells what it does step
 * by step. The code of the scenarios is in SpatialRulesScenarios.java.
 *
 * This file shows how to use the rules in an application:
 *   btnCheckAllActionPerformed      check all data
 *   btnCheckVisibleActionPerformed  check only what is visible on the map
 *   btnNoViewerActionPerformed      check layers without a viewer
 *   chkEnabledActionPerformed       switch the checks of edits and saves off and on
 *   doValidate                      decide what happens with a wrong edit or save
 *   doBusy                          progress of long checks, Esc stops them
 *   showReport                      list the problems and show them on the map
 *   btnFixActionPerformed           see what is wrong with a shape and correct it
 *   showRulesForm                   the window of DK to add and change rules
 *   btnLoadRulesActionPerformed, btnSaveRulesActionPerformed,
 *   btnImportRulesActionPerformed   files with rules
 *
 * Key TatukGIS classes used:
 *   TGIS_SpatialRule           - one rule
 *   TGIS_SpatialRules          - list of rules; saved with the project
 *   TGIS_SpatialRulesValidator - checks the rules; every viewer has one
 *   TGIS_SpatialRulesReport    - result of a check: list of problems
 *   TGIS_SpatialRulesForm      - window for rules (tatukgis.jdk.pvl)
 *   TGIS_ShapeValidator        - tells what is wrong with one shape
 *   TGIS_Topology              - FixShapeEx corrects a shape
 *   TGIS_ControlLegend         - list of the layers of the map
 * =============================================================================
 */
package spatialrules;

import RemObjects.Elements.System.VarParameter;
import com.sun.jna.Library;
import com.sun.jna.Native;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import tatukgis.jdk.EGIS_Exception;
import tatukgis.jdk.TGIS_BrushStyle;
import tatukgis.jdk.TGIS_BusyEvent;
import tatukgis.jdk.TGIS_BusyEventArgs;
import tatukgis.jdk.TGIS_Color;
import tatukgis.jdk.TGIS_Extent;
import tatukgis.jdk.TGIS_FieldType;
import tatukgis.jdk.TGIS_LayerAbstract;
import tatukgis.jdk.TGIS_LayerVector;
import tatukgis.jdk.TGIS_Lock;
import tatukgis.jdk.TGIS_MarkerStyle;
import tatukgis.jdk.TGIS_Point;
import tatukgis.jdk.TGIS_Shape;
import tatukgis.jdk.TGIS_ShapeType;
import tatukgis.jdk.TGIS_ShapeValidator;
import tatukgis.jdk.TGIS_SpatialRule;
import tatukgis.jdk.TGIS_SpatialRuleKind;
import tatukgis.jdk.TGIS_SpatialRuleSeverity;
import tatukgis.jdk.TGIS_SpatialRules;
import tatukgis.jdk.TGIS_SpatialRulesEvent;
import tatukgis.jdk.TGIS_SpatialRulesEventArgs;
import tatukgis.jdk.TGIS_SpatialRulesIssue;
import tatukgis.jdk.TGIS_SpatialRulesMoment;
import tatukgis.jdk.TGIS_SpatialRulesReport;
import tatukgis.jdk.TGIS_SpatialRulesValidator;
import tatukgis.jdk.TGIS_Topology;
import tatukgis.jdk.TGIS_Utils;
import tatukgis.jdk.TGIS_ViewerMode;
import tatukgis.jdk.pvl.TGIS_PvlModalResult;
import tatukgis.jdk.pvl.TGIS_SpatialRulesForm;
import tatukgis.rtl.TNotifyEvent;
import tatukgis.rtl.TPoint;
import tatukgis.rtl.TStringList;

/**
 * Main frame of the SpatialRules sample.
 * The left panel holds the list of scenarios, the text of the chosen scenario
 * and the buttons. The right panel holds the map, the legend, the list of
 * rules and the list of problems found by the last check.
 */
public class SpatialRulesUI extends javax.swing.JFrame {

    // name given by TGIS_SpatialRulesReport.CreateLayer
    private static final String LAYER_PROBLEMS = "spatial_rules";

    // layers made by btnFixActionPerformed
    private static final String LAYER_WRONG    = "wrong places";
    private static final String LAYER_FIXED    = "corrected shape";

    // field with the name of a shape
    private static final String FIELD_NAME     = SpatialRulesScenarios.FIELD_NAME;

    // columns of the lists
    private static final int COL_RULE_ENABLED  = 0;
    private static final int COL_RULE_PROBLEMS = 3;

    private SpatialRulesScenarios scenarios;

    // The shape which is being corrected, see btnFixActionPerformed.
    private String fixedLayer = "";
    private long   fixedUid;

    // switches the rules on and off, see showRules
    private TableModelListener rulesListener;

    /**
     * Win32 API: state of a key at this moment, also while the application
     * does not process events, as during a long check (see doBusy).
     * JNA comes with DK.
     */
    private interface User32 extends Library {
        User32 INSTANCE = Native.load("user32", User32.class);
        short GetAsyncKeyState(int _key);
    }

    /**
     * Creates the frame. The map of the first scenario is built when the
     * window is opened, see formWindowOpened.
     */
    public SpatialRulesUI() {
        initComponents();

        tblRules.getColumnModel().getColumn(COL_RULE_PROBLEMS).setCellRenderer(rightAligned());
        tblProblems.getColumnModel().getColumn(3).setCellRenderer(rightAligned());
        GIS_Legend.setGIS_Viewer(GIS);

        // a JTextArea of Windows has a font of fixed width
        memText.setFont(lblScenario.getFont());

        // The window was moved to a monitor with another scale. Texts do not grow
        // exactly like the scale, so the columns are measured again, after the
        // controls of the window know the new monitor.
        addPropertyChangeListener("graphicsConfiguration", new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent _e) {
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        fitColumns(tblRules   );
                        fitColumns(tblProblems);
                    }
                });
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlLeft = new javax.swing.JPanel();
        pnlScenario = new javax.swing.JPanel();
        lblScenario = new javax.swing.JLabel();
        cmbScenario = new javax.swing.JComboBox<>();
        scrText = new javax.swing.JScrollPane();
        memText = new javax.swing.JTextArea();
        pnlGroups = new javax.swing.JPanel();
        grpCheck = new javax.swing.JPanel();
        pnlCheck = new javax.swing.JPanel();
        btnCheckAll = new javax.swing.JButton();
        btnCheckVisible = new javax.swing.JButton();
        btnNoViewer = new javax.swing.JButton();
        chkEnabled = new javax.swing.JCheckBox();
        grpCorrect = new javax.swing.JPanel();
        pnlEdit = new javax.swing.JPanel();
        btnEdit = new javax.swing.JButton();
        btnEndEdit = new javax.swing.JButton();
        btnUndo = new javax.swing.JButton();
        btnCancelEdit = new javax.swing.JButton();
        pnlFix = new javax.swing.JPanel();
        btnFix = new javax.swing.JButton();
        btnAccept = new javax.swing.JButton();
        btnDiscard = new javax.swing.JButton();
        grpRules = new javax.swing.JPanel();
        btnRules = new javax.swing.JButton();
        btnLoadRules = new javax.swing.JButton();
        btnSaveRules = new javax.swing.JButton();
        btnImportRules = new javax.swing.JButton();
        grpProject = new javax.swing.JPanel();
        btnSave = new javax.swing.JButton();
        btnOpenAgain = new javax.swing.JButton();
        btnFullExtent = new javax.swing.JButton();
        splMain = new javax.swing.JSplitPane();
        splMap = new javax.swing.JSplitPane();
        GIS = new tatukgis.jdk.TGIS_ViewerWnd();
        GIS_Legend = new tatukgis.jdk.TGIS_ControlLegend();
        splLists = new javax.swing.JSplitPane();
        scrRules = new javax.swing.JScrollPane();
        tblRules = new javax.swing.JTable();
        scrProblems = new javax.swing.JScrollPane();
        tblProblems = new javax.swing.JTable();
        lblStatus = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("SpatialRules - TatukGIS DK.Java Swing Sample");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/resources/icon.png")));
        setMinimumSize(new java.awt.Dimension(900, 620));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        pnlLeft.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        pnlLeft.setLayout(new java.awt.BorderLayout(0, 8));

        pnlScenario.setLayout(new java.awt.BorderLayout(0, 4));

        lblScenario.setDisplayedMnemonic('S');
        lblScenario.setLabelFor(cmbScenario);
        lblScenario.setText("Scenario");
        pnlScenario.add(lblScenario, java.awt.BorderLayout.NORTH);

        cmbScenario.setMaximumRowCount(12);
        cmbScenario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbScenarioActionPerformed(evt);
            }
        });
        pnlScenario.add(cmbScenario, java.awt.BorderLayout.CENTER);

        pnlLeft.add(pnlScenario, java.awt.BorderLayout.NORTH);

        memText.setEditable(false);
        memText.setColumns(32);
        memText.setLineWrap(true);
        memText.setRows(12);
        memText.setWrapStyleWord(true);
        scrText.setViewportView(memText);

        pnlLeft.add(scrText, java.awt.BorderLayout.CENTER);

        pnlGroups.setLayout(new javax.swing.BoxLayout(pnlGroups, javax.swing.BoxLayout.Y_AXIS));

        grpCheck.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Check"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 4, 6)));
        grpCheck.setLayout(new java.awt.BorderLayout(0, 4));

        pnlCheck.setLayout(new java.awt.GridLayout(1, 3, 6, 0));

        btnCheckAll.setText("All data");
        btnCheckAll.setToolTipText("Check all shapes");
        btnCheckAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCheckAllActionPerformed(evt);
            }
        });
        pnlCheck.add(btnCheckAll);

        btnCheckVisible.setText("Visible map");
        btnCheckVisible.setToolTipText("Check only what you see on the map");
        btnCheckVisible.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCheckVisibleActionPerformed(evt);
            }
        });
        pnlCheck.add(btnCheckVisible);

        btnNoViewer.setText("No viewer");
        btnNoViewer.setToolTipText("Open two layers from files and check them without a map");
        btnNoViewer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNoViewerActionPerformed(evt);
            }
        });
        pnlCheck.add(btnNoViewer);

        grpCheck.add(pnlCheck, java.awt.BorderLayout.CENTER);

        chkEnabled.setSelected(true);
        chkEnabled.setText("Check every edit and save automatically");
        chkEnabled.setToolTipText("TGIS_SpatialRulesValidator.Enabled");
        chkEnabled.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkEnabledActionPerformed(evt);
            }
        });
        grpCheck.add(chkEnabled, java.awt.BorderLayout.SOUTH);

        pnlGroups.add(grpCheck);

        grpCorrect.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Correct"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpCorrect.setLayout(new java.awt.GridLayout(2, 1, 0, 6));

        pnlEdit.setLayout(new java.awt.GridLayout(1, 4, 6, 0));

        btnEdit.setText("Edit");
        btnEdit.setToolTipText("Click a shape on the map to edit it");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });
        pnlEdit.add(btnEdit);

        btnEndEdit.setText("End edit");
        btnEndEdit.setToolTipText("Check the shape and end the edit");
        btnEndEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEndEditActionPerformed(evt);
            }
        });
        pnlEdit.add(btnEndEdit);

        btnUndo.setText("Undo");
        btnUndo.setToolTipText("Undo the last change");
        btnUndo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUndoActionPerformed(evt);
            }
        });
        pnlEdit.add(btnUndo);

        btnCancelEdit.setText("Cancel");
        btnCancelEdit.setToolTipText("End the edit without changes");
        btnCancelEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelEditActionPerformed(evt);
            }
        });
        pnlEdit.add(btnCancelEdit);

        grpCorrect.add(pnlEdit);

        pnlFix.setLayout(new java.awt.GridLayout(1, 3, 6, 0));

        btnFix.setText("Fix shape");
        btnFix.setToolTipText("Show a corrected geometry for the selected problem");
        btnFix.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFixActionPerformed(evt);
            }
        });
        pnlFix.add(btnFix);

        btnAccept.setText("Accept");
        btnAccept.setToolTipText("Put the corrected shape into the layer");
        btnAccept.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAcceptActionPerformed(evt);
            }
        });
        pnlFix.add(btnAccept);

        btnDiscard.setText("Discard");
        btnDiscard.setToolTipText("Leave the shape as it is");
        btnDiscard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiscardActionPerformed(evt);
            }
        });
        pnlFix.add(btnDiscard);

        grpCorrect.add(pnlFix);

        pnlGroups.add(grpCorrect);

        grpRules.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Rules"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpRules.setLayout(new java.awt.GridLayout(1, 4, 6, 0));

        btnRules.setText("Rules...");
        btnRules.setToolTipText("Add, change, delete and check rules");
        btnRules.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRulesActionPerformed(evt);
            }
        });
        grpRules.add(btnRules);

        btnLoadRules.setText("Load...");
        btnLoadRules.setToolTipText("Replace the rules by those of a file");
        btnLoadRules.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoadRulesActionPerformed(evt);
            }
        });
        grpRules.add(btnLoadRules);

        btnSaveRules.setText("Save as...");
        btnSaveRules.setToolTipText("Save the rules to a file");
        btnSaveRules.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveRulesActionPerformed(evt);
            }
        });
        grpRules.add(btnSaveRules);

        btnImportRules.setText("Import...");
        btnImportRules.setToolTipText("Add rules of TGIS_TopoRules");
        btnImportRules.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnImportRulesActionPerformed(evt);
            }
        });
        grpRules.add(btnImportRules);

        pnlGroups.add(grpRules);

        grpProject.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createTitledBorder("Project"), javax.swing.BorderFactory.createEmptyBorder(2, 6, 6, 6)));
        grpProject.setLayout(new java.awt.GridLayout(1, 3, 6, 0));

        btnSave.setText("Save");
        btnSave.setToolTipText("Check the changes and save everything");
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });
        grpProject.add(btnSave);

        btnOpenAgain.setText("Open again");
        btnOpenAgain.setToolTipText("Open the saved project again");
        btnOpenAgain.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOpenAgainActionPerformed(evt);
            }
        });
        grpProject.add(btnOpenAgain);

        btnFullExtent.setText("Full extent");
        btnFullExtent.setToolTipText("Show the whole map");
        btnFullExtent.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFullExtentActionPerformed(evt);
            }
        });
        grpProject.add(btnFullExtent);

        pnlGroups.add(grpProject);

        pnlLeft.add(pnlGroups, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlLeft, java.awt.BorderLayout.WEST);

        splMain.setOrientation(javax.swing.JSplitPane.VERTICAL_SPLIT);
        splMain.setResizeWeight(1.0);

        splMap.setResizeWeight(1.0);

        GIS.setPreferredSize(new java.awt.Dimension(690, 470));
        GIS.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                GISMouseReleased(evt);
            }
        });
        GIS.addMouseWheelListener(new java.awt.event.MouseWheelListener() {
            public void mouseWheelMoved(java.awt.event.MouseWheelEvent evt) {
                GISMouseWheelMoved(evt);
            }
        });
        splMap.setLeftComponent(GIS);

        GIS_Legend.setPreferredSize(new java.awt.Dimension(170, 470));
        splMap.setRightComponent(GIS_Legend);

        splMain.setTopComponent(splMap);

        splLists.setResizeWeight(0.5);

        scrRules.setPreferredSize(new java.awt.Dimension(430, 200));

        tblRules.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "On", "Rule", "Severity", "Problems"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Boolean.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                true, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblRules.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblRules.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblRules.getTableHeader().setReorderingAllowed(false);
        tblRules.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblRulesMouseClicked(evt);
            }
        });
        scrRules.setViewportView(tblRules);

        splLists.setLeftComponent(scrRules);

        scrProblems.setPreferredSize(new java.awt.Dimension(430, 200));

        tblProblems.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Problem", "Layer", "Shapes", "Size", "Severity"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblProblems.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblProblems.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblProblems.getTableHeader().setReorderingAllowed(false);
        scrProblems.setViewportView(tblProblems);

        splLists.setRightComponent(scrProblems);

        splMain.setBottomComponent(splLists);

        getContentPane().add(splMain, java.awt.BorderLayout.CENTER);

        lblStatus.setText(" ");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        getContentPane().add(lblStatus, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Application entry point.
     */
    public static void main(String args[]) {
        /* Set the Windows look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Windows".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(SpatialRulesUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(SpatialRulesUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(SpatialRulesUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(SpatialRulesUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form on the Event Dispatch Thread */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new SpatialRulesUI().setVisible(true);
            }
        });
    }

    // -------------------------------------------------------------------------
    // start and scenarios
    // -------------------------------------------------------------------------

    /**
     * Creates the builder of the scenarios, sets the events of the validator
     * and builds the map of the first scenario. The map is built when the
     * window is open, so that the viewer has its size.
     */
    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        scenarios = new SpatialRulesScenarios(GIS);
        cmbScenario.setModel(new javax.swing.DefaultComboBoxModel<String>(
                               SpatialRulesScenarios.getNames()
                             ));

        // shapes at the edge of the map can be shown in the center
        GIS.setRestrictedDrag(false);

        // The viewer keeps the validator when other projects are opened, so the events
        // are set only once.
        validator().setValidateEvent(new TGIS_SpatialRulesEvent() {
            @Override
            public void Invoke(Object _sender, TGIS_SpatialRulesEventArgs _e) {
                doValidate(_sender, _e);
            }
        });
        validator().setBusyEvent(new TGIS_BusyEvent() {
            @Override
            public void Invoke(Object _sender, TGIS_BusyEventArgs _e) {
                doBusy(_sender, _e);
            }
        });
        GIS.setEditorChangeEvent(new TNotifyEvent() {
            @Override
            public void Invoke(Object _sender) {
                updateButtons();
            }
        });

        // the check box of a rule switches it on and off
        rulesListener = new TableModelListener() {
            @Override
            public void tableChanged(TableModelEvent _e) {
                rulesTableChanged(_e);
            }
        };
        tblRules.getModel().addTableModelListener(rulesListener);

        tblProblems.getSelectionModel().addListSelectionListener(
            new javax.swing.event.ListSelectionListener() {
                @Override
                public void valueChanged(javax.swing.event.ListSelectionEvent _e) {
                    if (!_e.getValueIsAdjusting())
                        problemSelected();
                }
            }
        );

        // selecting the scenario builds its map, see cmbScenarioActionPerformed
        cmbScenario.setSelectedIndex(0);
    }//GEN-LAST:event_formWindowOpened

    private void cmbScenarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbScenarioActionPerformed
        // the list is filled when the window is opened
        if (scenarios == null) return;

        // an unfinished edit belongs to the old map
        if (GIS.getEditor().getInEdit()) {
            GIS.getEditor().RevertShape();
            GIS.getEditor().EndEdit();
        }
        clearProblems();

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            scenarios.show(cmbScenario.getSelectedIndex());
        }
        finally {
            setCursor(Cursor.getDefaultCursor());
        }

        memText.setText(String.join("\n", scenarios.getText()));
        memText.setCaretPosition(0);
        GIS.setMode(TGIS_ViewerMode.Drag);
        showRules();
        showStatus("Drag the map with the mouse and zoom with the wheel");
    }//GEN-LAST:event_cmbScenarioActionPerformed

    /**
     * The validator of the viewer. It has the rules of the open project and the
     * methods to check them.
     */
    private TGIS_SpatialRulesValidator validator() {
        return GIS.getSpatialRulesValidator();
    }

    // -------------------------------------------------------------------------
    // checks
    // -------------------------------------------------------------------------

    /**
     * ValidateAll checks every rule that is switched on with all shapes. The
     * caller owns the report.
     */
    private void btnCheckAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckAllActionPerformed
        TGIS_SpatialRulesReport report;

        if (!endEdit()) return;

        report = validator().ValidateAll();
        try {
            showReport(report, "All data");
        }
        finally {
            report.Dispose();
        }
    }//GEN-LAST:event_btnCheckAllActionPerformed

    /**
     * ValidateExtent finds only problems in a part of the map. It is faster for
     * big layers. There are also ValidateLayer, ValidateShape and
     * ValidateChanges.
     */
    private void btnCheckVisibleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckVisibleActionPerformed
        TGIS_SpatialRulesReport report;

        if (!endEdit()) return;

        report = validator().ValidateExtent(GIS.getVisibleExtent());
        try {
            showReport(report, "Visible map");
        }
        finally {
            report.Dispose();
        }
    }//GEN-LAST:event_btnCheckVisibleActionPerformed

    /**
     * A service or a console program has no viewer. It creates the rules and
     * the validator, and gives the layers to the validator.
     */
    private void btnNoViewerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNoViewerActionPerformed
        String                     folder;
        TGIS_LayerVector           countries;
        TGIS_LayerVector           cities;
        TGIS_SpatialRules          rules;
        TGIS_SpatialRulesValidator noViewer;
        TGIS_SpatialRulesReport    report;

        folder = new File(TGIS_Utils.GisSamplesDataDirDownload(),
                          "World/Countries/Poland/DCW").getPath() + File.separator;
        if (!new File(folder + "city.shp").exists()) {
            showStatus("The sample data was not found: " + folder);
            return;
        }

        countries = null;
        cities    = null;
        rules     = null;
        noViewer  = null;
        report    = null;
        try {
            countries = (TGIS_LayerVector)
                        TGIS_Utils.GisCreateLayer("country", folder + "country.shp");
            countries.Open();
            cities = (TGIS_LayerVector)
                     TGIS_Utils.GisCreateLayer("city", folder + "city.shp");
            cities.Open();

            rules = new TGIS_SpatialRules();
            rules.Add(TGIS_SpatialRuleKind.Inside, "city", "country");
            rules.Add(TGIS_SpatialRuleKind.NoDuplicates, "city");

            // null instead of a viewer; rules find layers by their names
            noViewer = new TGIS_SpatialRulesValidator(rules, null);
            noViewer.AddLayer(countries);
            noViewer.AddLayer(cities   );
            report = noViewer.ValidateAll();

            addText("");
            addText("WITHOUT A VIEWER");
            addText("Layers city and country were opened from files and " +
                    "checked without the map, see btnNoViewerActionPerformed:");
            for (int i = 0; i < rules.getCount(); i++)
                addText("- " + rules.getItems(i).getDescription());
            addText(String.format("Errors: %d, warnings: %d",
                                  report.getErrorCount(), report.getWarningCount()
                                 ));
            addText(report.AsText());
            memText.setCaretPosition(memText.getDocument().getLength());
            showStatus("The result is at the end of the text on the left");
        }
        finally {
            if (report    != null) report.Dispose();
            if (noViewer  != null) noViewer.Dispose();
            if (rules     != null) rules.Dispose();
            if (cities    != null) cities.Dispose();
            if (countries != null) countries.Dispose();
        }
    }//GEN-LAST:event_btnNoViewerActionPerformed

    /**
     * Enabled = false switches the automatic checks off, for example for an
     * import of many shapes. The rules stay, and checks called by your code
     * still work.
     */
    private void chkEnabledActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkEnabledActionPerformed
        validator().setEnabled(chkEnabled.isSelected());
        if (chkEnabled.isSelected())
            showStatus("Edits and saves are checked");
        else
            showStatus("Edits and saves are not checked");
    }//GEN-LAST:event_chkEnabledActionPerformed

    /**
     * Fired when an edit ends and before data is saved.
     * Without this event, changes with errors are refused and changes with
     * warnings are accepted: _e.getAccept() already has this value. The
     * application can show the problems and decide otherwise.
     */
    private void doValidate(Object _sender, TGIS_SpatialRulesEventArgs _e) {
        String title;

        if (_e.getMoment() == TGIS_SpatialRulesMoment.Edit)
            title = "End of edit";
        else
            title = "Before saving";
        showReport(_e.getReport(), title);

        if (!_e.getAccept())
            _e.setAccept(JOptionPane.showConfirmDialog(
                           this,
                           String.format("%s: the changes have errors (%d). Accept them?",
                                         title, _e.getReport().getErrorCount()
                                        ),
                           "Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE
                         ) == JOptionPane.YES_OPTION);
    }

    /**
     * Fired during long checks.
     */
    private void doBusy(Object _sender, TGIS_BusyEventArgs _e) {
        // a check that was stopped gives a report with getCompleted() = false
        if (User32.INSTANCE.GetAsyncKeyState(KeyEvent.VK_ESCAPE) < 0)
            _e.setAbort(true);

        // the last call has Pos < 0
        if (_e.getPos() < 0)
            showStatus(" ");
        else
        if (_e.getEndPos() > 0)
            showStatus(String.format("Checking %d %%, press Esc to stop",
                                     Math.round(100.0 * _e.getPos() / _e.getEndPos())
                                    ));
        // the check runs in the thread of the window, so the status is painted now
        lblStatus.paintImmediately(0, 0, lblStatus.getWidth(), lblStatus.getHeight());
    }

    // -------------------------------------------------------------------------
    // results
    // -------------------------------------------------------------------------

    /**
     * Lists the rules.
     */
    private void showRules() {
        DefaultTableModel model;
        TGIS_SpatialRule  rule;

        model = (DefaultTableModel)tblRules.getModel();
        model.removeTableModelListener(rulesListener);
        try {
            model.setRowCount(0);
            for (int i = 0; i < validator().getRules().getCount(); i++) {
                rule = validator().getRules().getItems(i);
                // the rule as one sentence, in the language of DK
                model.addRow(new Object[] {
                    rule.getEnabled(),
                    rule.getDescription(),
                    rule.getSeverity() == TGIS_SpatialRuleSeverity.Error ? "Error" : "Warning",
                    ""
                });
            }
        }
        finally {
            model.addTableModelListener(rulesListener);
        }
        fitColumns(tblRules);
        updateButtons();
    }

    private void rulesTableChanged(TableModelEvent _e) {
        int row;

        if (_e.getType() != TableModelEvent.UPDATE) return;
        if (_e.getColumn() != COL_RULE_ENABLED) return;

        row = _e.getFirstRow();
        validator().getRules().getItems(row).setEnabled(
          (Boolean)tblRules.getModel().getValueAt(row, COL_RULE_ENABLED)
        );
    }

    /**
     * Lists the problems and shows them on the map.
     */
    private void showReport(TGIS_SpatialRulesReport _report, String _title) {
        DefaultTableModel      model;
        TGIS_SpatialRulesIssue issue;
        TGIS_LayerVector       layer;
        String                 names;
        String                 txt;
        int                    cnt;

        clearProblems();

        model = (DefaultTableModel)tblProblems.getModel();
        for (int i = 0; i < _report.getCount(); i++) {
            issue = _report.getItems(i);
            names = shapeName(issue.SourceLayer, issue.SourceUid);
            for (int k = 0; k < issue.getTargetUids().size(); k++)
                names = names + ", " +
                        shapeName(issue.TargetLayer, issue.getTargetUids().get(k));
            model.addRow(new Object[] {
                issue.Message,
                issue.SourceLayer,
                names,
                issue.Size > 0 ? formatSize(issue.Size) : "",
                issue.Severity == TGIS_SpatialRuleSeverity.Error ? "Error" : "Warning"
            });
        }

        // a rule is skipped when its layer is not open or its query is wrong;
        // getSkipped() has lines RuleId=reason
        for (int i = 0; i < _report.getSkipped().getCount(); i++)
            model.addRow(new Object[] {
                _report.getSkipped().getValueFromIndex(i),
                "",
                _report.getSkipped().getNames(i),
                "",
                "Not checked"
            });

        // number of problems of each rule
        for (int i = 0; i < tblRules.getRowCount(); i++) {
            cnt = 0;
            for (int k = 0; k < _report.getCount(); k++)
                if (_report.getItems(k).RuleId.equals(validator().getRules().getItems(i).getId()))
                    cnt++;
            tblRules.getModel().setValueAt(String.valueOf(cnt), i, COL_RULE_PROBLEMS);
        }
        fitColumns(tblRules   );
        fitColumns(tblProblems);

        // CreateLayer makes one shape for each problem, in the same order, with the
        // common area, the gap or the place. The layer exists only in memory.
        if (_report.getCount() > 0) {
            layer = _report.CreateLayer();
            layer.setCaption("Problems");
            layer.getParams().getArea().setPattern(TGIS_BrushStyle.Clear);
            layer.getParams().getArea().setOutlineColor(TGIS_Color.getRed());
            layer.getParams().getArea().setOutlineWidth(-3);
            layer.getParams().getLine().setColor(TGIS_Color.getRed());
            layer.getParams().getLine().setWidth(-4);
            layer.getParams().getMarker().setStyle(TGIS_MarkerStyle.Circle);
            layer.getParams().getMarker().setPattern(TGIS_BrushStyle.Clear);
            layer.getParams().getMarker().setOutlineColor(TGIS_Color.getRed());
            layer.getParams().getMarker().setOutlineWidth(-3);
            layer.getParams().getMarker().setSize(-18);
            GIS.Add(layer);
            GIS.InvalidateWholeMap();
        }

        txt = String.format("%s: errors %d, warnings %d",
                            _title, _report.getErrorCount(), _report.getWarningCount()
                           );
        if (_report.getSkipped().getCount() > 0)
            txt = txt + String.format(", rules not checked %d", _report.getSkipped().getCount());
        if (!_report.getCompleted())
            txt = txt + ". The check was stopped";
        showStatus(txt);
    }

    /**
     * Removes the results of the last check.
     */
    private void clearProblems() {
        endFix();
        ((DefaultTableModel)tblProblems.getModel()).setRowCount(0);
        for (int i = 0; i < tblRules.getRowCount(); i++)
            tblRules.getModel().setValueAt("", i, COL_RULE_PROBLEMS);
        deleteLayer(LAYER_PROBLEMS);
    }

    /**
     * Makes columns as wide as their texts.
     */
    private void fitColumns(JTable _table) {
        TableColumn       column;
        TableCellRenderer renderer;
        int               width;

        for (int i = 0; i < _table.getColumnCount(); i++) {
            column   = _table.getColumnModel().getColumn(i);
            renderer = column.getHeaderRenderer();
            if (renderer == null)
                renderer = _table.getTableHeader().getDefaultRenderer();
            width = cellWidth(_table.getTableHeader(),
                              renderer.getTableCellRendererComponent(
                                _table, column.getHeaderValue(), false, false, -1, i
                              ));
            for (int k = 0; k < _table.getRowCount(); k++)
                width = Math.max(width,
                                 cellWidth(_table,
                                           _table.prepareRenderer(_table.getCellRenderer(k, i), k, i)
                                          ));
            column.setPreferredWidth(width + 2 * _table.getIntercellSpacing().width + 8);
        }
    }

    /**
     * Width of a cell of a list. A renderer measures its text without a screen,
     * but on a screen with a scale, like 150 %, the text is drawn a little
     * wider: the difference is added, so that the text is not cut.
     */
    private static int cellWidth(JComponent _list, Component _cell) {
        JLabel label;
        String text;
        int    result;

        result = _cell.getPreferredSize().width;
        if (!(_cell instanceof JLabel))
            return result;
        label = (JLabel) _cell;
        text  = label.getText();
        if (text == null || text.isEmpty())
            return result;
        return result + Math.max(0,
                                 _list.getFontMetrics(label.getFont()).stringWidth(text)
                                 - label.getFontMetrics(label.getFont()).stringWidth(text));
    }

    /**
     * A problem was chosen in the list: shows its place on the map.
     */
    private void problemSelected() {
        TGIS_LayerVector layer;
        TGIS_Shape       shp;
        int              row;

        endFix();
        updateButtons();
        row = tblProblems.getSelectedRow();
        if (row < 0) return;

        layer = vectorLayer(LAYER_PROBLEMS);
        if (layer == null) return;

        // rules that were not checked are at the end of the list
        shp = layer.GetShape(row + 1);
        if (shp == null) return;

        zoomTo(shp.getProjectedExtent());
        shp.Flash();
    }

    /**
     * Name of a shape for the list, or its number if there is no name.
     */
    private String shapeName(String _layer, long _uid) {
        TGIS_LayerVector layer;
        TGIS_Shape       shp;
        String           result;

        result = "";
        // a gap between shapes has no shape
        if (_uid < 0) return result;

        result = String.valueOf(_uid);
        layer = vectorLayer(_layer);
        if (layer == null) return result;
        if (layer.FindField(FIELD_NAME) < 0) return result;

        shp = layer.GetShape(_uid);
        if (shp != null && shp.GetField(FIELD_NAME) != null)
            result = shp.GetField(FIELD_NAME).toString();
        return result;
    }

    // -------------------------------------------------------------------------
    // correct a shape automatically
    // -------------------------------------------------------------------------

    /**
     * Shape of the selected problem, or null.
     */
    private TGIS_Shape problemShape() {
        TGIS_LayerVector layer;
        TGIS_Shape       problem;
        Object           uid;

        if (tblProblems.getSelectedRow() < 0) return null;
        layer = vectorLayer(LAYER_PROBLEMS);
        if (layer == null) return null;
        problem = layer.GetShape(tblProblems.getSelectedRow() + 1);
        if (problem == null) return null;

        // fields of the layer of problems tell which shape is wrong
        layer = vectorLayer(String.valueOf(problem.GetField("SRC_LAYER")));
        if (layer == null) return null;
        uid = problem.GetField("SRC_UID");
        if (uid instanceof Number)
            return layer.GetShape(((Number)uid).longValue());
        try {
            return layer.GetShape(Long.parseLong(String.valueOf(uid).trim()));
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Shows what is wrong with the shape of the selected problem, and a
     * corrected shape. The data is not changed before Accept is clicked.
     */
    private void btnFixActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFixActionPerformed
        TGIS_Shape            shp;
        TGIS_Shape            fixedShp;
        TGIS_Shape            mark;
        TGIS_ShapeValidator   checker;
        TGIS_Topology         topology;
        TGIS_LayerVector      wrong;
        TGIS_LayerVector      right;
        VarParameter<Boolean> changed;

        endFix();
        shp = problemShape();
        if (shp == null) {
            showStatus("Choose a problem first");
            return;
        }

        checker  = new TGIS_ShapeValidator();
        topology = new TGIS_Topology();
        try {
            // step 1: what is wrong and where?
            if (checker.Check(shp)) {
                showStatus("The geometry of this shape is right. Only a person can " +
                           "decide how to correct it: click Edit");
                return;
            }
            wrong = addShowLayer(LAYER_WRONG, shp.getLayer(), TGIS_Color.getRed());
            for (int i = 0; i < checker.getDefects().getCount(); i++)
                if (checker.getDefects().getItems(i).IsError()) {
                    mark = wrong.CreateShape(TGIS_ShapeType.Point);
                    mark.Lock(TGIS_Lock.Projection);
                    mark.AddPart();
                    mark.AddPoint(checker.getDefects().getItems(i).Location);
                    mark.Unlock();
                    mark.SetField(FIELD_NAME, checker.getDefects().getItems(i).Description());
                }

            // step 2: make a right shape; true means a new one, the old one is not
            // changed
            changed  = new VarParameter<Boolean>(false);
            fixedShp = topology.FixShapeEx(shp, true, true, changed);
            if (fixedShp == null) {
                showStatus("This shape cannot be corrected automatically");
                return;
            }

            // step 3: some shapes cannot be corrected, for example a polygon without
            // an area
            if (fixedShp.getIsEmpty() || !checker.Check(fixedShp)) {
                showStatus("This shape cannot be corrected automatically");
                return;
            }
            right = addShowLayer(LAYER_FIXED, shp.getLayer(), TGIS_Color.getGreen());
            right.AddShape(fixedShp);
            fixedLayer = shp.getLayer().getName();
            fixedUid   = shp.getUid();
            showStatus(String.format("Red: what is wrong. Green: the corrected shape, " +
                                     "parts %d -> %d. Accept or discard it",
                                     shp.GetNumParts(), fixedShp.GetNumParts()
                                    ));
        }
        finally {
            topology.Dispose();
            checker.Dispose();
            GIS.InvalidateWholeMap();
            updateButtons();
        }
        zoomTo(shp.getProjectedExtent());
    }//GEN-LAST:event_btnFixActionPerformed

    private void btnAcceptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAcceptActionPerformed
        TGIS_LayerVector        layer;
        TGIS_LayerVector        right;
        TGIS_Shape              shp;
        TGIS_SpatialRulesReport report;

        layer = vectorLayer(fixedLayer);
        right = vectorLayer(LAYER_FIXED);
        if (layer == null || right == null) return;

        shp = layer.GetShape(fixedUid).MakeEditable();
        shp.CopyGeometry(right.GetShape(1));
        endFix();

        // The editor checks shapes by itself. Changes made by code are checked when
        // they are saved, or at once like here.
        report = validator().ValidateShape(shp);
        try {
            showReport(report, "The corrected shape");
        }
        finally {
            report.Dispose();
        }
        GIS.InvalidateWholeMap();
    }//GEN-LAST:event_btnAcceptActionPerformed

    private void btnDiscardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiscardActionPerformed
        endFix();
        showStatus("The shape is not changed");
    }//GEN-LAST:event_btnDiscardActionPerformed

    /**
     * Ends a correction which was not accepted.
     */
    private void endFix() {
        fixedLayer = "";
        deleteLayer(LAYER_WRONG);
        deleteLayer(LAYER_FIXED);
        updateButtons();
    }

    // -------------------------------------------------------------------------
    // edit by hand
    // -------------------------------------------------------------------------

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        endFix();
        GIS.setMode(TGIS_ViewerMode.Select);
        showStatus("Click a shape on the map");
    }//GEN-LAST:event_btnEditActionPerformed

    private void GISMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_GISMouseReleased
        TGIS_Point               ptg;
        TGIS_LayerVector         layer;
        TGIS_Shape               shp;
        VarParameter<Double>     dist;
        VarParameter<Integer>    part;
        VarParameter<TGIS_Point> proj;

        if (GIS.getIsEmpty() || GIS.getInPaint()) return;
        if (!javax.swing.SwingUtilities.isLeftMouseButton(evt)) return;
        if (GIS.getMode() != TGIS_ViewerMode.Select) return;

        // the shape at the top, not further than 5 pixels
        shp  = null;
        dist = new VarParameter<Double>(0.0);
        part = new VarParameter<Integer>(0);
        proj = new VarParameter<TGIS_Point>(new TGIS_Point());
        ptg  = GIS.ScreenToMap(new TPoint(evt.getX(), evt.getY()));
        for (int i = GIS.getItems().getCount() - 1; i >= 0; i--) {
            if (!isMapLayer(GIS.getItems().getItems(i))) continue;
            layer = (TGIS_LayerVector)GIS.getItems().getItems(i);
            if (!layer.getActive()) continue;
            shp = layer.LocateEx(ptg, 5 / GIS.getZoom(), -1, dist, part, proj);
            if (shp != null) break;
        }
        if (shp == null) return;

        // points which are dragged snap to points of other shapes
        GIS.getEditor().ClearSnapLayers();
        for (int i = 0; i < GIS.getItems().getCount(); i++)
            if (isMapLayer(GIS.getItems().getItems(i)))
                GIS.getEditor().AddSnapLayer(GIS.getItems().getItems(i));

        GIS.getEditor().EditShape(shp, part.Value);
        GIS.setMode(TGIS_ViewerMode.Edit);
        showStatus(String.format("Drag the points of %s in layer %s, then click End edit",
                                 shapeName(shp.getLayer().getName(), shp.getUid()),
                                 shp.getLayer().getName()
                                ));
        updateButtons();
    }//GEN-LAST:event_GISMouseReleased

    /**
     * Ends the edit if the rules allow it.
     * TryEndEdit checks the rules. If the shape is refused, the edit goes on and
     * the user can correct it. EndEdit would end the edit in any case.
     */
    private boolean endEdit() {
        boolean result;

        result = true;
        if (GIS.getEditor().getInEdit()) {
            clearProblems();
            result = GIS.getEditor().TryEndEdit();
            if (result) {
                if (tblProblems.getRowCount() == 0)
                    showStatus("The shape is changed");
            }
            else
                showStatus("Correct the shape, or click Undo or Cancel");
        }

        if (result) {
            GIS.setMode(TGIS_ViewerMode.Drag);
            GIS.InvalidateWholeMap();
        }
        updateButtons();
        return result;
    }

    private void btnEndEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEndEditActionPerformed
        endEdit();
    }//GEN-LAST:event_btnEndEditActionPerformed

    private void btnUndoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUndoActionPerformed
        GIS.getEditor().Undo();
        updateButtons();
    }//GEN-LAST:event_btnUndoActionPerformed

    private void btnCancelEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelEditActionPerformed
        if (GIS.getEditor().getInEdit()) {
            GIS.getEditor().RevertShape();
            GIS.getEditor().EndEdit();
        }
        clearProblems();
        GIS.setMode(TGIS_ViewerMode.Drag);
        GIS.InvalidateWholeMap();
        showStatus("The shape is not changed");
        updateButtons();
    }//GEN-LAST:event_btnCancelEditActionPerformed

    // -------------------------------------------------------------------------
    // zoom with the wheel
    // -------------------------------------------------------------------------

    /**
     * Zooms with the wheel at the position of the mouse.
     */
    private void GISMouseWheelMoved(java.awt.event.MouseWheelEvent evt) {//GEN-FIRST:event_GISMouseWheelMoved
        if (GIS.getIsEmpty()) return;

        // the wheel turned towards the user zooms out
        if (evt.getWheelRotation() > 0)
            GIS.ZoomBy(4 / 5.0, evt.getX(), evt.getY());
        else
            GIS.ZoomBy(5 / 4.0, evt.getX(), evt.getY());
    }//GEN-LAST:event_GISMouseWheelMoved

    // -------------------------------------------------------------------------
    // rules
    // -------------------------------------------------------------------------

    /**
     * Opens the window for rules. The given rule is selected, -1 for none.
     * The window works with a copy of the rules. OK puts the changed rules into
     * the validator, Cancel changes nothing.
     */
    private void showRulesForm(int _active) {
        TGIS_SpatialRulesForm frm;

        if (!endEdit()) return;

        frm = new TGIS_SpatialRulesForm(getContentPane(), GIS);
        try {
            frm.setActiveRule(_active);
            if (frm.Execute() != TGIS_PvlModalResult.OK) return;
        }
        finally {
            frm.Dispose();
        }

        clearProblems();
        showRules();
        showStatus("The rules are changed. They are saved with the project");
    }

    private void btnRulesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRulesActionPerformed
        showRulesForm(tblRules.getSelectedRow());
    }//GEN-LAST:event_btnRulesActionPerformed

    private void tblRulesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblRulesMouseClicked
        // a double click on the check box only switches the rule
        if (evt.getClickCount() != 2) return;
        if (tblRules.columnAtPoint(evt.getPoint()) == COL_RULE_ENABLED) return;

        showRulesForm(tblRules.getSelectedRow());
    }//GEN-LAST:event_tblRulesMouseClicked

    /**
     * A file with rules can be used in many projects. The rules of the file
     * replace the present ones.
     */
    private void btnLoadRulesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoadRulesActionPerformed
        JFileChooser dlg;

        dlg = fileDialog("Spatial rules (*.ttkrules)", "ttkrules");
        if (dlg.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            validator().getRules().LoadFromFile(dlg.getSelectedFile().getPath());
            clearProblems();
            showRules();
            showStatus(String.format("Rules in the file: %d", validator().getRules().getCount()));
        }
        catch (Exception e) {
            // DK raises EGIS_Exception, which its methods do not declare in Java
            if (!(e instanceof EGIS_Exception)) throw e;
            showStatus(e.getMessage());
        }
    }//GEN-LAST:event_btnLoadRulesActionPerformed

    private void btnSaveRulesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveRulesActionPerformed
        JFileChooser dlg;
        String       path;

        dlg = fileDialog("Spatial rules (*.ttkrules)", "ttkrules");
        if (dlg.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        path = dlg.getSelectedFile().getPath();
        if (!path.toLowerCase().endsWith(".ttkrules"))
            path = path + ".ttkrules";
        validator().getRules().SaveToFile(path);
        showStatus("Saved: " + path);
    }//GEN-LAST:event_btnSaveRulesActionPerformed

    /**
     * Rules of TGIS_TopoRules are added to the present ones.
     */
    private void btnImportRulesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnImportRulesActionPerformed
        JFileChooser dlg;
        TStringList  wrong;
        int          cnt;

        dlg = fileDialog("Rules of TGIS_TopoRules (*.rules)", "rules");
        if (dlg.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        wrong = new TStringList();
        cnt = validator().getRules().ImportTopoRules(dlg.getSelectedFile().getPath(), wrong);
        clearProblems();
        showRules();
        showStatus(String.format("Added rules: %d, lines that cannot be used: %d",
                                 cnt, wrong.getCount()
                                ));
        if (wrong.getCount() > 0)
            JOptionPane.showMessageDialog(this, wrong.getText(), "Warning",
                                          JOptionPane.WARNING_MESSAGE);
    }//GEN-LAST:event_btnImportRulesActionPerformed

    // -------------------------------------------------------------------------
    // project
    // -------------------------------------------------------------------------

    /**
     * SaveAll checks all changes first. If they are refused, an exception is
     * raised before anything is written.
     */
    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        if (!endEdit()) return;

        try {
            GIS.SaveAll();
            showStatus("Saved: " + GIS.getProjectName());
        }
        catch (Exception e) {
            // DK raises EGIS_Exception, which its methods do not declare in Java
            if (!(e instanceof EGIS_Exception)) throw e;
            showStatus(e.getMessage());
        }
    }//GEN-LAST:event_btnSaveActionPerformed

    /**
     * The rules are a part of the project file.
     */
    private void btnOpenAgainActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOpenAgainActionPerformed
        String path;

        if (!endEdit()) return;
        if (GIS.MustSave())
            if (JOptionPane.showConfirmDialog(
                  this, "Changes that are not saved will be lost. Open again?",
                  "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE
                ) != JOptionPane.YES_OPTION) return;

        clearProblems();
        path = GIS.getProjectName();
        GIS.Close();
        GIS.Open(path);
        showRules();
        showStatus(String.format("Rules in the project: %d", validator().getRules().getCount()));
    }//GEN-LAST:event_btnOpenAgainActionPerformed

    private void btnFullExtentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFullExtentActionPerformed
        GIS.FullExtent();
    }//GEN-LAST:event_btnFullExtentActionPerformed

    // -------------------------------------------------------------------------
    // helpers
    // -------------------------------------------------------------------------

    /**
     * Is it a layer of the map? Others only show problems and corrections.
     */
    private boolean isMapLayer(TGIS_LayerAbstract _layer) {
        String name;

        if (!(_layer instanceof TGIS_LayerVector)) return false;

        name = ((TGIS_LayerVector)_layer).getName();
        return !name.equals(LAYER_PROBLEMS) &&
               !name.equals(LAYER_WRONG   ) &&
               !name.equals(LAYER_FIXED   );
    }

    /**
     * Vector layer of the map with the given name, or null.
     */
    private TGIS_LayerVector vectorLayer(String _name) {
        TGIS_LayerAbstract layer;

        layer = GIS.Get(_name);
        if (layer instanceof TGIS_LayerVector)
            return (TGIS_LayerVector)layer;
        return null;
    }

    /**
     * Adds a layer for shapes which are only shown. It is never saved.
     */
    private TGIS_LayerVector addShowLayer(String _name, TGIS_LayerVector _layer, TGIS_Color _color) {
        TGIS_LayerVector result;

        result = new TGIS_LayerVector();
        result.setName(_name);
        result.setCS(_layer.getCS());
        GIS.Add(result);
        result.AddField(FIELD_NAME, TGIS_FieldType.String, 100, 0);

        result.getParams().getArea().setColor(_color);
        result.getParams().getArea().setPattern(TGIS_BrushStyle.DiagCross);
        result.getParams().getArea().setOutlineColor(_color);
        result.getParams().getArea().setOutlineWidth(-3);
        result.getParams().getLine().setColor(_color);
        result.getParams().getLine().setWidth(-4);
        result.getParams().getMarker().setStyle(TGIS_MarkerStyle.Circle);
        result.getParams().getMarker().setColor(_color);
        result.getParams().getMarker().setOutlineWidth(0);
        result.getParams().getMarker().setSize(-10);
        result.getParams().getLabels().setField(FIELD_NAME);
        result.getParams().getLabels().setColor(_color);
        return result;
    }

    private void deleteLayer(String _name) {
        if (GIS.Get(_name) == null) return;

        GIS.Delete(_name);
        GIS.InvalidateWholeMap();
    }

    /**
     * Shows a place of the map with its surroundings.
     */
    private void zoomTo(TGIS_Extent _extent) {
        double margin;

        margin = Math.max((_extent.XMax - _extent.XMin +
                           _extent.YMax - _extent.YMin) / 2,
                          (GIS.getExtent().XMax - GIS.getExtent().XMin) / 20
                         );
        GIS.setVisibleExtent(TGIS_Utils.GisExtent(_extent.XMin - margin, _extent.YMin - margin,
                                                  _extent.XMax + margin, _extent.YMax + margin
                                                 ));
    }

    /**
     * Dialog for a file of the given kind, in the folder of the sample.
     */
    private JFileChooser fileDialog(String _description, String _extension) {
        JFileChooser result;

        result = new JFileChooser(scenarios.getFolder());
        result.setFileFilter(new FileNameExtensionFilter(_description, _extension));
        return result;
    }

    /**
     * Number with 4 significant digits, like 0.25, 1500 or 1.5e-08.
     */
    private static String formatSize(double _value) {
        String[] parts;
        String   mantissa;

        // %g keeps zeros at the end: 0.25 would be 0.2500
        parts    = String.format("%.4g", _value).split("e");
        mantissa = parts[0];
        if (mantissa.contains(".") || mantissa.contains(","))
            mantissa = mantissa.replaceAll("0+$", "").replaceAll("[.,]$", "");
        if (parts.length > 1)
            return mantissa + "e" + parts[1];
        return mantissa;
    }

    private static DefaultTableCellRenderer rightAligned() {
        DefaultTableCellRenderer result;

        result = new DefaultTableCellRenderer();
        result.setHorizontalAlignment(SwingConstants.RIGHT);
        return result;
    }

    /**
     * Adds a line at the end of the text of the scenario.
     */
    private void addText(String _text) {
        // lines of DK can end with CR LF, a JTextArea needs LF only
        memText.append("\n" + _text.replace("\r\n", "\n"));
    }

    private void showStatus(String _text) {
        lblStatus.setText(_text);
    }

    /**
     * Enables buttons that can be used now.
     */
    private void updateButtons() {
        boolean inEdit;
        boolean inFix;

        inEdit = GIS.getEditor().getInEdit();
        inFix  = !fixedLayer.isEmpty();

        btnEdit.setEnabled(!inEdit);
        btnEndEdit.setEnabled(inEdit);
        btnUndo.setEnabled(inEdit && GIS.getEditor().getCanUndo());
        btnCancelEdit.setEnabled(inEdit);
        btnFix.setEnabled(!inEdit && tblProblems.getSelectedRow() >= 0);
        btnAccept.setEnabled(inFix);
        btnDiscard.setEnabled(inFix);

        // only a map made of files has something to save
        btnSave.setEnabled(GIS.getProjectName() != null && !GIS.getProjectName().isEmpty());
        btnOpenAgain.setEnabled(GIS.getProjectName() != null && !GIS.getProjectName().isEmpty());
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private tatukgis.jdk.TGIS_ViewerWnd GIS;
    private tatukgis.jdk.TGIS_ControlLegend GIS_Legend;
    private javax.swing.JButton btnAccept;
    private javax.swing.JButton btnCancelEdit;
    private javax.swing.JButton btnCheckAll;
    private javax.swing.JButton btnCheckVisible;
    private javax.swing.JButton btnDiscard;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnEndEdit;
    private javax.swing.JButton btnFix;
    private javax.swing.JButton btnFullExtent;
    private javax.swing.JButton btnImportRules;
    private javax.swing.JButton btnLoadRules;
    private javax.swing.JButton btnNoViewer;
    private javax.swing.JButton btnOpenAgain;
    private javax.swing.JButton btnRules;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnSaveRules;
    private javax.swing.JButton btnUndo;
    private javax.swing.JCheckBox chkEnabled;
    private javax.swing.JComboBox<String> cmbScenario;
    private javax.swing.JPanel grpCheck;
    private javax.swing.JPanel grpCorrect;
    private javax.swing.JPanel grpProject;
    private javax.swing.JPanel grpRules;
    private javax.swing.JLabel lblScenario;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JTextArea memText;
    private javax.swing.JPanel pnlCheck;
    private javax.swing.JPanel pnlEdit;
    private javax.swing.JPanel pnlFix;
    private javax.swing.JPanel pnlGroups;
    private javax.swing.JPanel pnlLeft;
    private javax.swing.JPanel pnlScenario;
    private javax.swing.JScrollPane scrProblems;
    private javax.swing.JScrollPane scrRules;
    private javax.swing.JScrollPane scrText;
    private javax.swing.JSplitPane splLists;
    private javax.swing.JSplitPane splMain;
    private javax.swing.JSplitPane splMap;
    private javax.swing.JTable tblProblems;
    private javax.swing.JTable tblRules;
    // End of variables declaration//GEN-END:variables
}
