/*
 * =============================================================================
 * This source code is a part of TatukGIS Developer Kernel.
 * =============================================================================
 *
 * BIMViewer sample - nodes of the tree, with check boxes.
 */
package bimviewer;

import java.awt.Component;
import javax.swing.JCheckBox;
import javax.swing.JTree;
import javax.swing.UIManager;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeCellRenderer;

/**
 * Node of the tree: an element of the building or a group of elements.
 */
class ElementNode extends DefaultMutableTreeNode {

    /**
     * Draws nodes as check boxes; clicks are handled by the frame.
     */
    static class Renderer extends JCheckBox implements TreeCellRenderer {

        @Override
        public Component getTreeCellRendererComponent(
            JTree _tree, Object _value, boolean _selected, boolean _expanded, boolean _leaf, int _row, boolean _focus
        ) {
            setText(_value.toString());
            setSelected(_value instanceof ElementNode && ((ElementNode) _value).checked);
            setOpaque(_selected);
            setBackground(UIManager.getColor("Tree.selectionBackground"));
            setForeground(UIManager.getColor(_selected ? "Tree.selectionForeground" : "Tree.textForeground"));
            return this;
        }

        /**
         * Width of the part of a node which is the check box.
         */
        int getBoxWidth() {
            return getInsets().left + UIManager.getIcon("CheckBox.icon").getIconWidth();
        }
    }

    final BimElement element; // null for a group
    boolean          checked = true;

    ElementNode(BimElement _element, String _text) {
        super(_text);
        element = _element;
    }

    /**
     * Finds the node of an element in this node and its children.
     */
    ElementNode find(int _id) {
        ElementNode res;

        if (element != null && element.id == _id) return this;
        for (int i = 0; i < getChildCount(); i++) {
            res = ((ElementNode) getChildAt(i)).find(_id);
            if (res != null) return res;
        }
        return null;
    }
}
