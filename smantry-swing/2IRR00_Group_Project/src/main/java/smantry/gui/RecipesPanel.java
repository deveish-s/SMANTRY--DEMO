package smantry.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import smantry.model.Recipe;
import smantry.model.RecipeSuggestion;
import smantry.service.RecipeMatchingService;
import smantry.service.RecipeService;
import smantry.service.ShoppingListService;

/**
 * Recipe library panel.
 *
 * Displays all recipes in a sortable table. Supports search by keyword,
 * filtering by category, adding new recipes, viewing details, and deleting.
 */
public class RecipesPanel extends JPanel implements Refreshable {

    private final RecipeService recipeService;
    private final RecipeMatchingService matchingService;
    private final ShoppingListService shoppingService;
    private final MainFrame mainFrame;

    private final RecipeTableModel tableModel = new RecipeTableModel();
    private final JTable table;
    private final TableRowSorter<RecipeTableModel> sorter;
    private final JPanel categoryBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));

    private String activeCategory = "";
    private final JButton viewBtn   = GuiUtils.secondaryButton("👁  View");
    private final JButton deleteBtn = GuiUtils.dangerButton("🗑  Delete");

    public RecipesPanel(RecipeService recipeService,
                        RecipeMatchingService matchingService,
                        ShoppingListService shoppingService,
                        MainFrame mainFrame) {
        this.recipeService  = recipeService;
        this.matchingService = matchingService;
        this.shoppingService = shoppingService;
        this.mainFrame      = mainFrame;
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
        top.add(GuiUtils.headerPanel("Recipe Library",
            "Browse, search, and add your own recipes"), BorderLayout.NORTH);

        // Search + add toolbar
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(AppColors.CONTENT_BG);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 24, 8, 24));

        JTextField search = new JTextField();
        search.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filterTable(search.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filterTable(search.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterTable(search.getText()); }
        });

        JButton addBtn = GuiUtils.primaryButton("＋  Add Recipe");
        addBtn.addActionListener(e -> openAdd());
        toolbar.add(search, BorderLayout.CENTER);
        toolbar.add(addBtn, BorderLayout.EAST);
        top.add(toolbar, BorderLayout.CENTER);

        // Category tabs
        categoryBar.setBackground(AppColors.CONTENT_BG);
        categoryBar.setBorder(BorderFactory.createEmptyBorder(0, 24, 10, 24));
        top.add(categoryBar, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 24, 0, 24, AppColors.CONTENT_BG));
        add(scroll, BorderLayout.CENTER);

        viewBtn.setEnabled(false);
        deleteBtn.setEnabled(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        actions.setBackground(AppColors.CONTENT_BG);
        actions.setBorder(BorderFactory.createEmptyBorder(0, 16, 8, 16));
        actions.add(viewBtn);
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
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getColumnModel().getColumn(0).setPreferredWidth(220);
        t.getColumnModel().getColumn(1).setPreferredWidth(110);
        t.getColumnModel().getColumn(2).setPreferredWidth(80);
        t.getColumnModel().getColumn(3).setPreferredWidth(90);
        return t;
    }

    private void wireButtons() {
        table.getSelectionModel().addListSelectionListener(e -> {
            boolean sel = table.getSelectedRow() >= 0;
            viewBtn.setEnabled(sel);
            deleteBtn.setEnabled(sel);
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) { openView(); }
            }
        });
        viewBtn.addActionListener(e -> openView());
        deleteBtn.addActionListener(e -> deleteSelected());
    }

    private void openView() {
        int row = table.getSelectedRow();
        if (row < 0) { return; }
        int modelRow = table.convertRowIndexToModel(row);
        Recipe recipe = tableModel.getRecipeAt(modelRow);

        // Build a suggestion for the detail dialog using current pantry
        RecipeMatchingService.SuggestionResult result = matchingService.getSuggestions();
        RecipeSuggestion suggestion = result.suggestions.stream()
            .filter(s -> s.getRecipe().getId().equals(recipe.getId()))
            .findFirst()
            .orElse(new RecipeSuggestion(recipe, 0.0,
                recipe.getIngredients(), false));

        new RecipeDetailDialog(mainFrame, suggestion, shoppingService).setVisible(true);
        refresh();
    }

    private void openAdd() {
        AddRecipeDialog dlg = new AddRecipeDialog(mainFrame);
        dlg.setVisible(true);
        if (dlg.getResult() != null) {
            try {
                recipeService.addRecipe(dlg.getResult());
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
        Recipe recipe = tableModel.getRecipeAt(modelRow);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete recipe \"" + recipe.getName() + "\"?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            recipeService.removeRecipe(recipe.getId());
            refresh();
        }
    }

    private void filterTable(String text) {
        if (text == null || text.isBlank()) {
            if (activeCategory.isEmpty()) { sorter.setRowFilter(null); }
            else { sorter.setRowFilter(RowFilter.regexFilter("(?i)" + activeCategory, 1)); }
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }

    private void filterByCategory(String cat) {
        activeCategory = cat;
        filterTable("");
    }

    @Override
    public void refresh() {
        tableModel.setRecipes(recipeService.getAllRecipes());
        buildCategoryTabs();
        viewBtn.setEnabled(false);
        deleteBtn.setEnabled(false);
    }

    private void buildCategoryTabs() {
        categoryBar.removeAll();
        Set<String> cats = recipeService.allCategories();

        JButton allBtn = categoryTab("All", "");
        categoryBar.add(allBtn);

        for (String cat : cats) {
            categoryBar.add(categoryTab(cat, cat));
        }
        categoryBar.revalidate();
        categoryBar.repaint();
    }

    private JButton categoryTab(String label, String catKey) {
        JButton btn = new JButton(label);
        btn.setFocusPainted(false);
        btn.setFont(btn.getFont().deriveFont(12f));
        if (catKey.equals(activeCategory)) {
            btn.setBackground(AppColors.ACCENT);
            btn.setForeground(java.awt.Color.WHITE);
            btn.setBorderPainted(false);
            btn.setOpaque(true);
        } else {
            btn.setBackground(AppColors.CARD_BG);
            btn.setForeground(AppColors.MUTED);
            btn.setBorder(BorderFactory.createLineBorder(AppColors.BORDER));
        }
        btn.addActionListener(e -> {
            filterByCategory(catKey);
            buildCategoryTabs();
        });
        return btn;
    }

    // ── Table model ───────────────────────────────────────────────────────────

    private static class RecipeTableModel extends AbstractTableModel {

        private static final String[] COLS = {"Name", "Category", "Prep (min)", "Ingredients"};
        private List<Recipe> recipes = new ArrayList<>();

        void setRecipes(List<Recipe> recipes) {
            this.recipes = new ArrayList<>(recipes);
            fireTableDataChanged();
        }

        Recipe getRecipeAt(int row) { return recipes.get(row); }

        @Override public int getRowCount()    { return recipes.size(); }
        @Override public int getColumnCount() { return COLS.length; }
        @Override public String getColumnName(int col) { return COLS[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            Recipe r = recipes.get(row);
            switch (col) {
                case 0: return r.getName();
                case 1: return r.getCategory() != null ? r.getCategory() : "—";
                case 2: return r.getPrepTimeMinutes() > 0 ? r.getPrepTimeMinutes() : "—";
                case 3: return r.getIngredients().size();
                default: return "";
            }
        }
    }
}
