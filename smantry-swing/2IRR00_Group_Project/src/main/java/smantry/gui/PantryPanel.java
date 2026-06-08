package smantry.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableRowSorter;
import smantry.model.PantryItem;
import smantry.service.PantryService;

/**
 * Pantry management panel.
 *
 * Displays all pantry items in a sortable table with colour-coded status.
 * Supports adding, editing, and deleting items.
 */
public class PantryPanel extends JPanel implements Refreshable {

    private final PantryService pantryService;
    private final MainFrame mainFrame;

    private final PantryTableModel tableModel = new PantryTableModel();
    private final JTable table;
    private final TableRowSorter<PantryTableModel> sorter;

    private final JButton editBtn   = GuiUtils.secondaryButton("✏  Edit");
    private final JButton deleteBtn = GuiUtils.dangerButton("🗑  Delete");

    public PantryPanel(PantryService pantryService, MainFrame mainFrame) {
        this.pantryService = pantryService;
        this.mainFrame     = mainFrame;
        setBackground(AppColors.CONTENT_BG);
        setLayout(new BorderLayout());

        table  = buildTable();
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        buildLayout();
        wireButtons();
    }

    private void buildLayout() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(AppColors.CONTENT_BG);

        // Header
        top.add(GuiUtils.headerPanel("My Pantry",
            "Manage what's in your fridge and cupboards"), BorderLayout.NORTH);

        // Toolbar: search + add
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(AppColors.CONTENT_BG);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 24, 12, 24));

        JTextField search = new JTextField();
        search.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filter(search.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filter(search.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(search.getText()); }
        });

        JButton addBtn = GuiUtils.primaryButton("＋  Add Item");
        addBtn.addActionListener(e -> openAdd());

        toolbar.add(search, BorderLayout.CENTER);
        toolbar.add(addBtn, BorderLayout.EAST);
        top.add(toolbar, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);

        // Table
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 24, 0, 24, AppColors.CONTENT_BG));
        add(scroll, BorderLayout.CENTER);

        // Bottom action bar
        editBtn.setEnabled(false);
        deleteBtn.setEnabled(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        actions.setBackground(AppColors.CONTENT_BG);
        actions.setBorder(BorderFactory.createEmptyBorder(0, 16, 8, 16));
        actions.add(editBtn);
        actions.add(deleteBtn);
        add(actions, BorderLayout.SOUTH);
    }

    private JTable buildTable() {
        JTable t = new JTable(tableModel);
        t.setBackground(AppColors.CARD_BG);
        t.setGridColor(AppColors.BORDER);
        t.setRowHeight(32);
        t.setFont(t.getFont().deriveFont(13f));
        t.setSelectionBackground(AppColors.GREEN_BG);
        t.setSelectionForeground(AppColors.TEXT);
        t.getTableHeader().setBackground(AppColors.CONTENT_BG);
        t.getTableHeader().setFont(t.getFont().deriveFont(12f));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Status column renderer
        t.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());

        // Column widths
        t.getColumnModel().getColumn(0).setPreferredWidth(200);
        t.getColumnModel().getColumn(1).setPreferredWidth(80);
        t.getColumnModel().getColumn(2).setPreferredWidth(80);
        t.getColumnModel().getColumn(3).setPreferredWidth(130);
        t.getColumnModel().getColumn(4).setPreferredWidth(100);

        return t;
    }

    private void wireButtons() {
        table.getSelectionModel().addListSelectionListener(e -> {
            boolean selected = table.getSelectedRow() >= 0;
            editBtn.setEnabled(selected);
            deleteBtn.setEnabled(selected);
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) { openEdit(); }
            }
        });

        editBtn.addActionListener(e -> openEdit());
        deleteBtn.addActionListener(e -> deleteSelected());
    }

    private void openAdd() {
        PantryItemDialog dlg = new PantryItemDialog(mainFrame, null);
        dlg.setVisible(true);
        if (dlg.getResult() != null) {
            try {
                pantryService.addItem(dlg.getResult());
                refresh();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openEdit() {
        int row = table.getSelectedRow();
        if (row < 0) { return; }
        int modelRow = table.convertRowIndexToModel(row);
        PantryItem item = tableModel.getItemAt(modelRow);
        PantryItemDialog dlg = new PantryItemDialog(mainFrame, item);
        dlg.setVisible(true);
        if (dlg.getResult() != null) {
            try {
                pantryService.editItem(dlg.getResult());
                refresh();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { return; }
        int modelRow = table.convertRowIndexToModel(row);
        PantryItem item = tableModel.getItemAt(modelRow);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Remove \"" + item.getName() + "\" from the pantry?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            pantryService.removeItem(item.getId());
            refresh();
        }
    }

    private void filter(String text) {
        if (text == null || text.isBlank()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }

    @Override
    public void refresh() {
        tableModel.setItems(pantryService.getAllItems());
        editBtn.setEnabled(false);
        deleteBtn.setEnabled(false);
    }

    // ── Table model ───────────────────────────────────────────────────────────

    private static class PantryTableModel extends AbstractTableModel {

        private static final String[] COLS =
            {"Name", "Quantity", "Unit", "Expires", "Status"};
        private List<PantryItem> items = new ArrayList<>();

        void setItems(List<PantryItem> items) {
            this.items = new ArrayList<>(items);
            fireTableDataChanged();
        }

        PantryItem getItemAt(int row) { return items.get(row); }

        @Override public int getRowCount()    { return items.size(); }
        @Override public int getColumnCount() { return COLS.length; }
        @Override public String getColumnName(int col) { return COLS[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            PantryItem item = items.get(row);
            switch (col) {
                case 0: return item.getName();
                case 1: return item.getQuantity();
                case 2: return item.getUnit() != null ? item.getUnit() : "";
                case 3: return item.getExpirationDate() != null
                    ? item.getExpirationDate().toString() : "—";
                case 4: return item.getStatus();
                default: return "";
            }
        }
    }

    // ── Status cell renderer ──────────────────────────────────────────────────

    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, col
            );
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            if (!isSelected) {
                String status = String.valueOf(value);
                if ("EXPIRED".equals(status)) {
                    lbl.setBackground(AppColors.RED_BG);
                    lbl.setForeground(AppColors.RED_FG);
                } else if ("NEAR EXPIRY".equals(status)) {
                    lbl.setBackground(AppColors.AMBER_BG);
                    lbl.setForeground(AppColors.AMBER_FG);
                } else {
                    lbl.setBackground(AppColors.GREEN_BG);
                    lbl.setForeground(AppColors.GREEN_FG);
                }
                lbl.setOpaque(true);
            }
            return lbl;
        }
    }
}
