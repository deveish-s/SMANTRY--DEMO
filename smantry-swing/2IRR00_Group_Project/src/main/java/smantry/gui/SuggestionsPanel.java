package smantry.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import smantry.model.RecipeSuggestion;
import smantry.service.PantryService;
import smantry.service.RecipeMatchingService;
import smantry.service.ShoppingListService;

/**
 * Recipe suggestions panel.
 *
 * Shows a scrollable list of suggestion cards. Each card displays the recipe
 * name, match percentage bar, and status tags. Clicking a card opens the
 * detail dialog where missing ingredients can be added to the shopping list.
 */
public class SuggestionsPanel extends JPanel implements Refreshable {

    private static final int[] THRESHOLDS = {1, 3, 5, 7};

    private final RecipeMatchingService matchingService;
    private final ShoppingListService shoppingService;
    private final PantryService pantryService;
    private final MainFrame mainFrame;

    private final JComboBox<String> daysCombo = new JComboBox<>(
        new String[]{"1 day", "3 days", "5 days", "7 days"}
    );
    private final JPanel listArea = new JPanel();
    private final JPanel bannerPanel = new JPanel(new BorderLayout());

    public SuggestionsPanel(RecipeMatchingService matchingService,
                             ShoppingListService shoppingService,
                             PantryService pantryService,
                             MainFrame mainFrame) {
        this.matchingService = matchingService;
        this.shoppingService = shoppingService;
        this.pantryService   = pantryService;
        this.mainFrame       = mainFrame;
        setBackground(AppColors.CONTENT_BG);
        setLayout(new BorderLayout());
        buildLayout();
        daysCombo.setSelectedIndex(1); // default 3 days
    }

    private void buildLayout() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(AppColors.CONTENT_BG);
        top.add(GuiUtils.headerPanel("Recipe Suggestions",
            "Based on what's in your pantry right now"), BorderLayout.NORTH);

        // Controls bar
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setBackground(AppColors.CONTENT_BG);
        controls.setBorder(BorderFactory.createEmptyBorder(0, 24, 12, 24));
        JLabel lbl = new JLabel("Near-expiry threshold:");
        lbl.setForeground(AppColors.MUTED);
        lbl.setFont(lbl.getFont().deriveFont(13f));
        daysCombo.setPreferredSize(new Dimension(100, 30));
        JButton refreshBtn = GuiUtils.secondaryButton("🔄  Refresh");
        refreshBtn.addActionListener(e -> refresh());
        controls.add(lbl);
        controls.add(daysCombo);
        controls.add(Box.createHorizontalStrut(8));
        controls.add(refreshBtn);
        top.add(controls, BorderLayout.CENTER);

        // Notification banner
        bannerPanel.setVisible(false);
        bannerPanel.setBackground(new Color(0xFEF3C7));
        bannerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 24, 8, 24, AppColors.CONTENT_BG),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xF59E0B)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
            )
        ));
        top.add(bannerPanel, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        // Cards list
        listArea.setLayout(new BoxLayout(listArea, BoxLayout.Y_AXIS));
        listArea.setBackground(AppColors.CONTENT_BG);
        listArea.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        JScrollPane scroll = new JScrollPane(listArea);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        int days = THRESHOLDS[daysCombo.getSelectedIndex()];
        RecipeMatchingService.SuggestionResult result = matchingService.getSuggestions(days);

        // Update notification banner
        bannerPanel.removeAll();
        if (result.broadenedSearch && result.notification != null) {
            JLabel msg = new JLabel("ℹ  " + result.notification);
            msg.setFont(msg.getFont().deriveFont(13f));
            msg.setForeground(new Color(0x78350F));
            bannerPanel.add(msg, BorderLayout.CENTER);
            bannerPanel.setVisible(true);
        } else {
            bannerPanel.setVisible(false);
        }

        // Rebuild suggestion cards
        listArea.removeAll();

        List<RecipeSuggestion> suggestions = result.suggestions;
        if (suggestions.isEmpty()) {
            JLabel empty = new JLabel("No suggestions yet. Try adding more items to your pantry.");
            empty.setForeground(AppColors.MUTED);
            empty.setFont(empty.getFont().deriveFont(13f));
            listArea.add(Box.createVerticalStrut(40));
            listArea.add(empty);
        } else {
            for (RecipeSuggestion s : suggestions) {
                listArea.add(buildCard(s));
                listArea.add(Box.createVerticalStrut(10));
            }
        }

        listArea.revalidate();
        listArea.repaint();
        revalidate();
        repaint();
    }

    private JPanel buildCard(RecipeSuggestion suggestion) {
        JPanel card = GuiUtils.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        card.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        card.setAlignmentX(JPanel.LEFT_ALIGNMENT);

        // Recipe name
        JLabel name = new JLabel(suggestion.getRecipe().getName());
        name.setFont(name.getFont().deriveFont(Font.BOLD, 15f));
        name.setForeground(AppColors.TEXT);
        name.setAlignmentX(JLabel.LEFT_ALIGNMENT);

        // Metadata: category + prep time
        String meta = "";
        if (suggestion.getRecipe().getCategory() != null) {
            meta += suggestion.getRecipe().getCategory();
        }
        if (suggestion.getRecipe().getPrepTimeMinutes() > 0) {
            meta += (meta.isEmpty() ? "" : "  ·  ")
                + suggestion.getRecipe().getPrepTimeMinutes() + " min";
        }
        JLabel metaLbl = new JLabel(meta.isEmpty() ? " " : meta);
        metaLbl.setFont(metaLbl.getFont().deriveFont(12f));
        metaLbl.setForeground(AppColors.MUTED);
        metaLbl.setAlignmentX(JLabel.LEFT_ALIGNMENT);

        // Tag row
        JPanel tags = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tags.setBackground(AppColors.CARD_BG);
        tags.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        if (suggestion.getMatchPercent() == 100) {
            tags.add(GuiUtils.tagLabel("✓ Ready to cook", AppColors.GREEN_BG, AppColors.GREEN_FG));
        }
        if (suggestion.isUsesExpiringItems()) {
            tags.add(GuiUtils.tagLabel("⚠ Uses expiring items", AppColors.AMBER_BG, AppColors.AMBER_FG));
        }
        if (suggestion.hasMissingIngredients()) {
            tags.add(GuiUtils.tagLabel(
                "Missing " + suggestion.getMissingIngredients().size() + " ingredient(s)",
                AppColors.RED_BG, AppColors.RED_FG
            ));
        }

        // Progress bar
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(suggestion.getMatchPercent());
        bar.setStringPainted(true);
        bar.setString(suggestion.getMatchPercent() + "%");
        bar.setForeground(AppColors.ACCENT);
        bar.setBackground(AppColors.BORDER);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
        bar.setAlignmentX(JProgressBar.LEFT_ALIGNMENT);

        card.add(name);
        card.add(Box.createVerticalStrut(2));
        card.add(metaLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(tags);
        card.add(Box.createVerticalStrut(8));
        card.add(bar);

        // Click to open detail
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                new RecipeDetailDialog(mainFrame, suggestion, shoppingService).setVisible(true);
                refresh();
            }
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(0xF0FAF4));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(AppColors.CARD_BG);
            }
        });

        return card;
    }
}
