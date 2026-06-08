package smantry.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import smantry.model.ShoppingListItem;
import smantry.service.ShoppingListService;

/**
 * Shopping list panel.
 *
 * Shows all shopping list items in a table with a checkbox column.
 * Checked items appear with strikethrough text. Supports removing
 * individual items and clearing the entire list.
 */
public class ShoppingPanel extends JPanel implements Refreshable {

    private final ShoppingListService shoppingService;
    private final MainFrame mainFrame;

    private final ShopTableModel tableModel = new ShopTableModel();
    private final JTable table;

    private final JButton removeBtn = GuiUtils.dangerButton("🗑  Remove");

    public ShoppingPanel(ShoppingListService shoppingService, MainFrame mainFrame) {
        this.shoppingService = shoppingService;
        this.mainFrame       = mainFrame;
        setBackground(AppColors.CONTENT_BG);
        setLayout(new BorderLayout());

        table = buildTable();
        buildLayout();
        wireButtons();
    }

    private void buildLayout() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(AppColors.CONTENT_BG);
        top.add(GuiUtils.headerPanel("Shopping List",
            "Ingredients you need to pick up"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setBackground(AppColors.CONTENT_BG);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 24, 12, 24));
        JButton clearBtn = GuiUtils.dangerButton("🗑  Clear All");
        clearBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Clear the entire shopping list?",
                "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                shoppingService.clearAll();
                refresh();
            }
        });
        toolbar.add(clearBtn);
        top.add(toolbar, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 24, 0, 24, AppColors.CONTENT_BG));
        add(scroll, BorderLayout.CENTER);

        removeBtn.setEnabled(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        actions.setBackground(AppColors.CONTENT_BG);
        actions.setBorder(BorderFactory.createEmptyBorder(0, 16, 8, 16));
        actions.add(removeBtn);
        add(actions, BorderLayout.SOUTH);
    }

    private JTable buildTable() {
        JTable t = new JTable(tableModel);
        t.setBackground(AppColors.CARD_BG);
        t.setGridColor(AppColors.BORDER);
        t.setRowHeight(36);
        t.setFont(t.getFont().deriveFont(13f));
        t.setSelectionBackground(AppColors.GREEN_BG);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setBackground(AppColors.CONTENT_BG);

        // Checkbox column
        t.getColumnModel().getColumn(0).setMaxWidth(50);
        t.getColumnModel().getColumn(0).setMinWidth(40);
        t.getColumnModel().getColumn(1).setPreferredWidth(220);
        t.getColumnModel().getColumn(2).setPreferredWidth(80);
        t.getColumnModel().getColumn(3).setPreferredWidth(80);

        // Strikethrough renderer for checked items
        t.getColumnModel().getColumn(1).setCellRenderer(new StrikethroughRenderer());

        return t;
    }

    private void wireButtons() {
        table.getSelectionModel().addListSelectionListener(e ->
            removeBtn.setEnabled(table.getSelectedRow() >= 0)
        );

        // Toggle checked on checkbox click
        tableModel.addTableModelListener(e -> {
            if (e.getColumn() == 0) {
                int row = e.getFirstRow();
                ShoppingListItem item = tableModel.getItemAt(row);
                shoppingService.toggleChecked(item.getId());
                updateBadge();
                tableModel.setItems(shoppingService.getAll());
            }
        });

        removeBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { return; }
            ShoppingListItem item = tableModel.getItemAt(row);
            shoppingService.removeItem(item.getId());
            refresh();
        });
    }

    @Override
    public void refresh() {
        tableModel.setItems(shoppingService.getAll());
        removeBtn.setEnabled(false);
        updateBadge();
    }

    private void updateBadge() {
        long unchecked = shoppingService.getAll().stream()
            .filter(i -> !i.isChecked()).count();
        mainFrame.updateShopBadge((int) unchecked);
    }

    // ── Table model ───────────────────────────────────────────────────────────

    private static class ShopTableModel extends AbstractTableModel {

        private static final String[] COLS = {"✓", "Item", "Quantity", "Unit"};
        private List<ShoppingListItem> items = new ArrayList<>();

        void setItems(List<ShoppingListItem> items) {
            this.items = new ArrayList<>(items);
            fireTableDataChanged();
        }

        ShoppingListItem getItemAt(int row) { return items.get(row); }

        @Override public int getRowCount()    { return items.size(); }
        @Override public int getColumnCount() { return COLS.length; }
        @Override public String getColumnName(int col) { return COLS[col]; }
        @Override public Class<?> getColumnClass(int col) {
            return col == 0 ? Boolean.class : String.class;
        }
        @Override public boolean isCellEditable(int row, int col) { return col == 0; }

        @Override
        public Object getValueAt(int row, int col) {
            ShoppingListItem item = items.get(row);
            switch (col) {
                case 0: return item.isChecked();
                case 1: return item.getName();
                case 2: return item.getQuantity();
                case 3: return item.getUnit() != null ? item.getUnit() : "";
                default: return "";
            }
        }

        @Override
        public void setValueAt(Object value, int row, int col) {
            if (col == 0) {
                fireTableCellUpdated(row, col);
            }
        }
    }

    // ── Strikethrough renderer for checked items ──────────────────────────────

    private static class StrikethroughRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, col
            );
            lbl.setHorizontalAlignment(SwingConstants.LEFT);
            boolean checked = (Boolean) table.getValueAt(row, 0);
            if (checked && !isSelected) {
                lbl.setForeground(AppColors.MUTED);
                // Simulate strikethrough with HTML
                lbl.setText("<html><strike>" + value + "</strike></html>");
            } else {
                lbl.setText(String.valueOf(value));
            }
            return lbl;
        }
    }
}
