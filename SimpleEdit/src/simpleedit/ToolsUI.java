package simpleedit;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import tatukgis.jdk.TGIS_EditorDirectionMode;
import tatukgis.jdk.TGIS_EditorHelper;
import tatukgis.jdk.TGIS_EditorModeEx;
import tatukgis.jdk.TGIS_EditorToolAbstract;
import tatukgis.jdk.TGIS_EditorToolArc;
import tatukgis.jdk.TGIS_EditorToolBezier;
import tatukgis.jdk.TGIS_EditorToolCircle;
import tatukgis.jdk.TGIS_EditorToolCircle2P;
import tatukgis.jdk.TGIS_EditorToolCircle3P;
import tatukgis.jdk.TGIS_EditorToolEllipse;
import tatukgis.jdk.TGIS_EditorToolLine;
import tatukgis.jdk.TGIS_EditorToolRectangle;
import tatukgis.jdk.TGIS_EditorToolRectangle90;
import tatukgis.jdk.TGIS_EditorToolReshape;
import tatukgis.jdk.TGIS_EditorToolSpline;
import tatukgis.jdk.TGIS_EditorToolSplit;
import tatukgis.jdk.TGIS_EditorToolTrimExtend;
import tatukgis.jdk.__Global;

/**
 * Editor Tools window of the SimpleEdit sample.
 *
 * Key TatukGIS API concepts shown here:
 *   TGIS_EditorHelper.setDrawingTool - tools for lines, rectangles, circles, arcs, Bezier curves and NURBS paths
 *   TGIS_EditorToolReshape, Split, TrimExtend - tools which change an existing shape
 *   setMode - variants of the arc, Bezier and NURBS tools
 *   TGIS_EditorToolAbstract.getLockedParams - next point at a locked distance, angle, X, Y or direction
 *   TGIS_EditorHelper.PickDirection - next segment parallel or perpendicular to a segment of the map
 *   TGIS_EditorHelper.DoFinish, DoCancel - end or drop an unfinished curve
 */
public class ToolsUI extends javax.swing.JFrame {

    // the same order as in cbEditingTool
    private static final String[] TOOL_HINTS = {
        "Drag vertices to move them. Click a segment to add a vertex.",
        "Click to add vertices one by one.",
        "Click two opposite corners.",
        "Click both ends of one side, then the width.",
        "Click the center, then a point on the circle.",
        "Click both ends of the diameter.",
        "Click three points on the circle.",
        "Click the center, then the ends of both axes.",
        "Select a mode, then click the points in this order. Hold Ctrl to " +
        "change the side.",
        "Click the ends and the control points. Hold Shift to join segments " +
        "smoothly.",
        "Click any number of points, then press Enter.",
        "Draw a line which crosses the shape twice, then press Enter. The part " +
        "between the crossings is replaced.",
        "Draw a line across the shape, then press Enter. The largest part " +
        "stays in edit, other parts are new shapes.",
        "Click a limit segment, then the edited line. The clicked side is cut " +
        "off, or the nearer end is extended."
    };

    private TGIS_EditorHelper editorHelper;

    public ToolsUI() {
        initComponents();

        getRootPane().setDefaultButton(btnFinish);
        getRootPane().registerKeyboardAction(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                cancelTool();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        for (JTextField edt : new JTextField[] { edtDistance, edtAngle, edtX, edtY }) {
            edt.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent de) {
                    locksChanged();
                }

                @Override
                public void removeUpdate(DocumentEvent de) {
                    locksChanged();
                }

                @Override
                public void changedUpdate(DocumentEvent de) {
                }
            });
        }

        selectTool();
    }

    /** Drawing tools of the main form. */
    public void setEditorHelper(TGIS_EditorHelper _helper) {
        editorHelper = _helper;
    }

    /** Shows the next step of the tool. */
    public void notifyAction(String _prompt) {
        lblStep.setText(_prompt);
    }

    /** Position locks are for one point only. */
    public void releasePosition() {
        edtX.setText("");
        edtY.setText("");
        cbRelativeXY.setSelected(false);
        locksChanged();
        // the direction is selected on the map, so there is no control to clear
        if (activeTool() != null) {
            activeTool().getLockedParams().setDirection(__Global.GIS_MAX_DOUBLE);
        }
    }

    /** Returns to the default editing. */
    public void resetTool() {
        cbEditingTool.setSelectedIndex(0);
    }

    /** Ends an unfinished curve. */
    public void finishTool() {
        if (editorHelper != null) {
            editorHelper.DoFinish();
        }
        repaintEditor();
    }

    /** Drops an unfinished curve first, then leaves the tool. */
    public void cancelTool() {
        if (editorHelper != null && !editorHelper.DoCancel()) {
            resetTool();
        }
        repaintEditor();
    }

    private TGIS_EditorToolAbstract activeTool() {
        return editorHelper != null ? editorHelper.getDrawingTool() : null;
    }

    private void repaintEditor() {
        if (editorHelper != null) {
            editorHelper.getViewer().InvalidateEditor(true);
        }
    }

    // lists modes of the selected tool
    private void fillModes() {
        cbMode.removeAllItems();
        switch (cbEditingTool.getSelectedIndex()) {
            case 8:
                // the same order as in TGIS_EditorToolArcMode
                cbMode.addItem("Start End Second");
                cbMode.addItem("Start Second End");
                cbMode.addItem("Start Center End");
                cbMode.addItem("Start Center Angle");
                cbMode.addItem("Start Center Chord");
                cbMode.addItem("Start End Angle");
                cbMode.addItem("Start End Radius");
                cbMode.addItem("Center Start End");
                cbMode.addItem("Center Start Angle");
                cbMode.addItem("Center Start Chord");
                break;
            case 9:
                // the same order as in TGIS_EditorToolBezierMode
                cbMode.addItem("Start Controls End");
                cbMode.addItem("Start End Controls");
                cbMode.addItem("Start Control End (quadratic)");
                break;
            case 10:
                // the same order as in TGIS_EditorToolSplineMode
                cbMode.addItem("Fit Points");
                cbMode.addItem("Control Vertices");
                break;
        }
        cbMode.setEnabled(cbMode.getItemCount() > 0);
    }

    // passes the selected mode to the tool
    private void setMode(TGIS_EditorToolAbstract _tool) {
        int mode = cbMode.getSelectedIndex();

        if (mode < 0) {
            return;
        }

        if (_tool instanceof TGIS_EditorToolArc) {
            ((TGIS_EditorToolArc)_tool).setMode(mode);
        } else if (_tool instanceof TGIS_EditorToolBezier) {
            ((TGIS_EditorToolBezier)_tool).setMode(mode);
        } else if (_tool instanceof TGIS_EditorToolSpline) {
            ((TGIS_EditorToolSpline)_tool).setMode(mode);
        }
    }

    // an empty edit box means that the parameter is not locked
    private static double lockValue(JTextField _edit) {
        try {
            return Double.parseDouble(_edit.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            return __Global.GIS_MAX_DOUBLE;
        }
    }

    // passes locked parameters to the tool
    private void setLocks(TGIS_EditorToolAbstract _tool) {
        if (_tool == null) {
            return;
        }

        _tool.getLockedParams().setDistance(lockValue(edtDistance));
        _tool.getLockedParams().setAngle(lockValue(edtAngle));
        _tool.getLockedParams().setRelativeAngle(cbRelativeAngle.isSelected());
        _tool.getLockedParams().setX(lockValue(edtX));
        _tool.getLockedParams().setY(lockValue(edtY));
        _tool.getLockedParams().setRelativeXY(cbRelativeXY.isSelected());
    }

    private void locksChanged() {
        setLocks(activeTool());
        repaintEditor();
    }

    private void selectTool() {
        TGIS_EditorToolAbstract tool = null;

        fillModes();
        lblStep.setText("");
        lblHint.setText("<html>" + TOOL_HINTS[cbEditingTool.getSelectedIndex()] + "</html>");

        if (editorHelper == null) {
            return;
        }

        switch (cbEditingTool.getSelectedIndex()) {
            case 1: tool = new TGIS_EditorToolLine(); break;
            case 2: tool = new TGIS_EditorToolRectangle(); break;
            case 3: tool = new TGIS_EditorToolRectangle90(); break;
            case 4: tool = new TGIS_EditorToolCircle(); break;
            case 5: tool = new TGIS_EditorToolCircle2P(); break;
            case 6: tool = new TGIS_EditorToolCircle3P(); break;
            case 7: tool = new TGIS_EditorToolEllipse(); break;
            case 8: tool = new TGIS_EditorToolArc(); break;
            case 9: tool = new TGIS_EditorToolBezier(); break;
            case 10: tool = new TGIS_EditorToolSpline(); break;
            case 11: tool = new TGIS_EditorToolReshape(); break;
            case 12: tool = new TGIS_EditorToolSplit(); break;
            case 13: tool = new TGIS_EditorToolTrimExtend(); break;
        }

        setMode(tool);
        setLocks(tool);

        editorHelper.setDrawingTool(tool);
        editorHelper.getViewer().getEditor().setEditorMode(
            tool != null ? TGIS_EditorModeEx.Extended : TGIS_EditorModeEx.Normal
        );
        repaintEditor();
    }

    private void setPolarTracking() {
        if (editorHelper == null) {
            return;
        }

        editorHelper.setPolarSnapTracing(cbPolarTracking.isSelected());
        editorHelper.setPolarAngle(Math.toRadians((Integer)spPolarAngle.getValue()));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        label3 = new javax.swing.JLabel();
        lblStep = new javax.swing.JLabel();
        lblHint = new javax.swing.JLabel();
        pnlLockedParams = new javax.swing.JPanel();
        label1 = new javax.swing.JLabel();
        label2 = new javax.swing.JLabel();
        label4 = new javax.swing.JLabel();
        label5 = new javax.swing.JLabel();
        edtDistance = new javax.swing.JTextField();
        edtAngle = new javax.swing.JTextField();
        cbRelativeAngle = new javax.swing.JCheckBox();
        edtX = new javax.swing.JTextField();
        edtY = new javax.swing.JTextField();
        cbRelativeXY = new javax.swing.JCheckBox();
        btnParallel = new javax.swing.JButton();
        btnPerpendicular = new javax.swing.JButton();
        cbEditingTool = new javax.swing.JComboBox<>();
        cbMode = new javax.swing.JComboBox<>();
        cbTracing = new javax.swing.JCheckBox();
        cbPolarTracking = new javax.swing.JCheckBox();
        spPolarAngle = new javax.swing.JSpinner();
        btnFinish = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.HIDE_ON_CLOSE);
        setTitle("Editor Tools");
        setAlwaysOnTop(true);
        setMinimumSize(new java.awt.Dimension(250, 486));
        setResizable(false);
        setType(java.awt.Window.Type.UTILITY);
        getContentPane().setLayout(null);

        label3.setText("Select tool");
        getContentPane().add(label3);
        label3.setBounds(8, 6, 218, 13);

        lblStep.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        getContentPane().add(lblStep);
        lblStep.setBounds(8, 369, 218, 13);

        lblHint.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        getContentPane().add(lblHint);
        lblHint.setBounds(8, 386, 218, 54);

        pnlLockedParams.setBorder(javax.swing.BorderFactory.createTitledBorder("Locked parameters"));
        pnlLockedParams.setLayout(null);

        label1.setText("Distance");
        pnlLockedParams.add(label1);
        label1.setBounds(16, 20, 89, 13);

        label2.setText("Angle");
        pnlLockedParams.add(label2);
        label2.setBounds(115, 20, 89, 13);

        label4.setText("X");
        pnlLockedParams.add(label4);
        label4.setBounds(16, 85, 89, 13);

        label5.setText("Y");
        pnlLockedParams.add(label5);
        label5.setBounds(115, 85, 89, 13);

        pnlLockedParams.add(edtDistance);
        edtDistance.setBounds(16, 37, 89, 21);

        pnlLockedParams.add(edtAngle);
        edtAngle.setBounds(115, 37, 89, 21);

        cbRelativeAngle.setText("Relative");
        cbRelativeAngle.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                locksActionPerformed(evt);
            }
        });
        pnlLockedParams.add(cbRelativeAngle);
        cbRelativeAngle.setBounds(115, 63, 89, 17);

        pnlLockedParams.add(edtX);
        edtX.setBounds(16, 102, 89, 21);

        pnlLockedParams.add(edtY);
        edtY.setBounds(115, 102, 89, 21);

        cbRelativeXY.setText("X, Y from the last point");
        cbRelativeXY.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                locksActionPerformed(evt);
            }
        });
        pnlLockedParams.add(cbRelativeXY);
        cbRelativeXY.setBounds(16, 128, 188, 17);

        btnParallel.setMargin(new java.awt.Insets(2, 2, 2, 2));
        btnParallel.setText("Parallel");
        btnParallel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnParallelActionPerformed(evt);
            }
        });
        pnlLockedParams.add(btnParallel);
        btnParallel.setBounds(16, 152, 89, 25);

        btnPerpendicular.setMargin(new java.awt.Insets(2, 2, 2, 2));
        btnPerpendicular.setText("Perpendicular");
        btnPerpendicular.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPerpendicularActionPerformed(evt);
            }
        });
        pnlLockedParams.add(btnPerpendicular);
        btnPerpendicular.setBounds(115, 152, 89, 25);

        getContentPane().add(pnlLockedParams);
        pnlLockedParams.setBounds(8, 80, 217, 188);

        cbEditingTool.setMaximumRowCount(14);
        cbEditingTool.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Default editing", "Line", "Rectangle", "Rectangle 90", "Circle", "Circle 2P", "Circle 3P", "Ellipse", "Arc", "Bezier", "NURBS path", "Reshape", "Split", "Trim / Extend" }));
        cbEditingTool.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbEditingToolActionPerformed(evt);
            }
        });
        getContentPane().add(cbEditingTool);
        cbEditingTool.setBounds(8, 25, 218, 21);

        cbMode.setMaximumRowCount(10);
        cbMode.setEnabled(false);
        cbMode.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbModeActionPerformed(evt);
            }
        });
        getContentPane().add(cbMode);
        cbMode.setBounds(8, 52, 218, 21);

        cbTracing.setText("Snap Tracing");
        cbTracing.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbTracingActionPerformed(evt);
            }
        });
        getContentPane().add(cbTracing);
        cbTracing.setBounds(8, 276, 128, 22);

        cbPolarTracking.setText("Polar Tracking");
        cbPolarTracking.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbPolarTrackingActionPerformed(evt);
            }
        });
        getContentPane().add(cbPolarTracking);
        cbPolarTracking.setBounds(24, 302, 111, 16);

        spPolarAngle.setModel(new javax.swing.SpinnerNumberModel(90, 1, 180, 1));
        spPolarAngle.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                spPolarAngleStateChanged(evt);
            }
        });
        getContentPane().add(spPolarAngle);
        spPolarAngle.setBounds(139, 298, 55, 22);

        btnFinish.setMargin(new java.awt.Insets(2, 2, 2, 2));
        btnFinish.setText("Finish (Enter)");
        btnFinish.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFinishActionPerformed(evt);
            }
        });
        getContentPane().add(btnFinish);
        btnFinish.setBounds(8, 334, 105, 25);

        btnCancel.setMargin(new java.awt.Insets(2, 2, 2, 2));
        btnCancel.setText("Cancel (Esc)");
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });
        getContentPane().add(btnCancel);
        btnCancel.setBounds(121, 334, 105, 25);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cbEditingToolActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbEditingToolActionPerformed
        selectTool();
    }//GEN-LAST:event_cbEditingToolActionPerformed

    private void cbModeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbModeActionPerformed
        setMode(activeTool());
        repaintEditor();
    }//GEN-LAST:event_cbModeActionPerformed

    private void locksActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_locksActionPerformed
        locksChanged();
    }//GEN-LAST:event_locksActionPerformed

    private void cbTracingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbTracingActionPerformed
        if (editorHelper != null) {
            editorHelper.setSnapTracing(cbTracing.isSelected());
        }
    }//GEN-LAST:event_cbTracingActionPerformed

    private void cbPolarTrackingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbPolarTrackingActionPerformed
        setPolarTracking();
    }//GEN-LAST:event_cbPolarTrackingActionPerformed

    private void spPolarAngleStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_spPolarAngleStateChanged
        setPolarTracking();
    }//GEN-LAST:event_spPolarAngleStateChanged

    private void btnParallelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnParallelActionPerformed
        // the next click on the map selects a segment
        if (editorHelper != null) {
            editorHelper.PickDirection(TGIS_EditorDirectionMode.DmParallel);
        }
    }//GEN-LAST:event_btnParallelActionPerformed

    private void btnPerpendicularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPerpendicularActionPerformed
        if (editorHelper != null) {
            editorHelper.PickDirection(TGIS_EditorDirectionMode.DmPerpendicular);
        }
    }//GEN-LAST:event_btnPerpendicularActionPerformed

    private void btnFinishActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFinishActionPerformed
        finishTool();
    }//GEN-LAST:event_btnFinishActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        cancelTool();
    }//GEN-LAST:event_btnCancelActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnFinish;
    private javax.swing.JButton btnParallel;
    private javax.swing.JButton btnPerpendicular;
    private javax.swing.JComboBox<String> cbEditingTool;
    private javax.swing.JComboBox<String> cbMode;
    private javax.swing.JCheckBox cbPolarTracking;
    private javax.swing.JCheckBox cbRelativeAngle;
    private javax.swing.JCheckBox cbRelativeXY;
    private javax.swing.JCheckBox cbTracing;
    private javax.swing.JTextField edtAngle;
    private javax.swing.JTextField edtDistance;
    private javax.swing.JTextField edtX;
    private javax.swing.JTextField edtY;
    private javax.swing.JLabel label1;
    private javax.swing.JLabel label2;
    private javax.swing.JLabel label3;
    private javax.swing.JLabel label4;
    private javax.swing.JLabel label5;
    private javax.swing.JLabel lblHint;
    private javax.swing.JLabel lblStep;
    private javax.swing.JPanel pnlLockedParams;
    private javax.swing.JSpinner spPolarAngle;
    // End of variables declaration//GEN-END:variables
}
