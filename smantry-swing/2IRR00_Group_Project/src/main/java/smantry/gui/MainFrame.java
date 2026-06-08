package smantry.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import smantry.service.PantryService;
import smantry.service.RecipeMatchingService;
import smantry.service.RecipeService;
import smantry.service.ShoppingListService;

/**
 * Main application window.
 *
 * Layout: a fixed-width sidebar on the left with navigation buttons,
 * and a CardLayout content area on the right that swaps between panels.
 * Switching a panel calls its refresh() method to reload live data.
 */
public class MainFrame extends JFrame {

    private static final int SIDEBAR_WIDTH = 210;
    private static final int WIN_WIDTH     = 1100;
    private static final int WIN_HEIGHT    = 700;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea    = new JPanel(cardLayout);

    private final Map<String, JPanel> panels       = new LinkedHashMap<>();
    private final Map<String, JButton> navButtons  = new LinkedHashMap<>();
    private String activePanel = "dashboard";

    // Badge label for shopping list count
    private final JLabel shopBadge = new JLabel("");

    public MainFrame(PantryService pantryService,
                     RecipeService recipeService,
                     RecipeMatchingService matchingService,
                     ShoppingListService shoppingService) {
        super("SMANTRY – Smart Pantry Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(WIN_WIDTH, WIN_HEIGHT);
        setMinimumSize(new Dimension(800, 550));
        setLocationRelativeTo(null);

        // Build panels
        DashboardPanel dashboard = new DashboardPanel(
            pantryService, matchingService, this
        );
        PantryPanel pantry = new PantryPanel(pantryService, this);
        SuggestionsPanel suggestions = new SuggestionsPanel(
            matchingService, shoppingService, pantryService, this
        );
        RecipesPanel recipes = new RecipesPanel(
            recipeService, matchingService, shoppingService, this
        );
        ShoppingPanel shopping = new ShoppingPanel(shoppingService, this);

        panels.put("dashboard",  dashboard);
        panels.put("pantry",     pantry);
        panels.put("suggestions", suggestions);
        panels.put("recipes",    recipes);
        panels.put("shopping",   shopping);

        contentArea.setBackground(AppColors.CONTENT_BG);
        panels.forEach(contentArea::add);

        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(contentArea, BorderLayout.CENTER);

        showPanel("dashboard");
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(AppColors.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));

        // Brand area
        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBackground(AppColors.SIDEBAR_BG);
        brand.setBorder(BorderFactory.createEmptyBorder(24, 18, 18, 18));
        brand.setMaximumSize(new Dimension(SIDEBAR_WIDTH, 80));
        JLabel title = new JLabel("SMANTRY");
        title.setForeground(AppColors.SIDEBAR_TEXT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        JLabel sub = new JLabel("Smart Pantry Manager");
        sub.setForeground(new Color(255, 255, 255, 140));
        sub.setFont(sub.getFont().deriveFont(11f));
        brand.add(title);
        brand.add(Box.createVerticalStrut(2));
        brand.add(sub);

        sidebar.add(brand);
        sidebar.add(separator());

        // Nav buttons
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(AppColors.SIDEBAR_BG);
        nav.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        addNavButton(nav, "dashboard",   "🏠  Dashboard");
        addNavButton(nav, "pantry",      "🥕  My Pantry");
        addNavButton(nav, "suggestions", "✨  Suggestions");
        addNavButton(nav, "recipes",     "📖  Recipe Library");
        addNavButtonWithBadge(nav, "shopping", "🛒  Shopping List");

        sidebar.add(nav);
        sidebar.add(Box.createVerticalGlue());

        // Footer
        JPanel footer = new JPanel();
        footer.setBackground(AppColors.SIDEBAR_BG);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 18, 16, 18));
        JLabel footerLbl = new JLabel("SMANTRY v2.0 · Group 5");
        footerLbl.setForeground(new Color(255, 255, 255, 80));
        footerLbl.setFont(footerLbl.getFont().deriveFont(10f));
        footer.add(footerLbl);
        footer.setMaximumSize(new Dimension(SIDEBAR_WIDTH, 40));
        sidebar.add(footer);

        return sidebar;
    }

    private JPanel separator() {
        JPanel sep = new JPanel();
        sep.setBackground(new Color(255, 255, 255, 25));
        sep.setMaximumSize(new Dimension(SIDEBAR_WIDTH, 1));
        sep.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 1));
        return sep;
    }

    private void addNavButton(JPanel nav, String key, String label) {
        JButton btn = navButton(label);
        btn.addActionListener(e -> showPanel(key));
        navButtons.put(key, btn);
        nav.add(btn);
        nav.add(Box.createVerticalStrut(3));
    }

    private void addNavButtonWithBadge(JPanel nav, String key, String label) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(AppColors.SIDEBAR_BG);
        row.setMaximumSize(new Dimension(SIDEBAR_WIDTH - 20, 38));
        JButton btn = navButton(label);
        btn.addActionListener(e -> showPanel(key));
        navButtons.put(key, btn);
        shopBadge.setForeground(Color.WHITE);
        shopBadge.setFont(shopBadge.getFont().deriveFont(Font.BOLD, 10f));
        shopBadge.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        shopBadge.setVisible(false);
        row.add(btn, BorderLayout.CENTER);
        row.add(shopBadge, BorderLayout.EAST);
        nav.add(row);
        nav.add(Box.createVerticalStrut(3));
    }

    private JButton navButton(String label) {
        JButton btn = new JButton(label);
        btn.setForeground(new Color(255, 255, 255, 180));
        btn.setBackground(AppColors.SIDEBAR_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setHorizontalAlignment(JButton.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        btn.setMaximumSize(new Dimension(SIDEBAR_WIDTH - 20, 38));
        btn.setFont(btn.getFont().deriveFont(Font.PLAIN, 13f));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (!btn.getBackground().equals(AppColors.SIDEBAR_ACTIVE)) {
                    btn.setBackground(AppColors.SIDEBAR_HOVER);
                }
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (!btn.getBackground().equals(AppColors.SIDEBAR_ACTIVE)) {
                    btn.setBackground(AppColors.SIDEBAR_BG);
                }
            }
        });
        return btn;
    }

    // ── Panel switching ───────────────────────────────────────────────────────

    /**
     * Switches the visible content panel and refreshes its data.
     *
     * @param name panel key (dashboard, pantry, suggestions, recipes, shopping)
     */
    public void showPanel(String name) {
        // Deactivate old button
        JButton old = navButtons.get(activePanel);
        if (old != null) {
            old.setBackground(AppColors.SIDEBAR_BG);
            old.setForeground(new Color(255, 255, 255, 180));
        }
        // Activate new button
        JButton next = navButtons.get(name);
        if (next != null) {
            next.setBackground(AppColors.SIDEBAR_ACTIVE);
            next.setForeground(Color.WHITE);
        }
        activePanel = name;
        cardLayout.show(contentArea, name);

        // Refresh data in the newly visible panel
        JPanel panel = panels.get(name);
        if (panel instanceof Refreshable) {
            ((Refreshable) panel).refresh();
        }
    }

    /**
     * Updates the shopping list badge count in the sidebar.
     *
     * @param count number of unchecked items
     */
    public void updateShopBadge(int count) {
        if (count > 0) {
            shopBadge.setText(String.valueOf(count));
            shopBadge.setVisible(true);
        } else {
            shopBadge.setVisible(false);
        }
    }
}
