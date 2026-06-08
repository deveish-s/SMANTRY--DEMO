package smantry.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import smantry.model.PantryItem;
import smantry.model.RecipeSuggestion;
import smantry.service.PantryService;
import smantry.service.RecipeMatchingService;

/**
 * Dashboard panel — shows live stats, expiring items, and top suggestions.
 * Refreshed every time the user navigates to it.
 */
public class DashboardPanel extends JPanel implements Refreshable {

    private final PantryService pantryService;
    private final RecipeMatchingService matchingService;
    private final MainFrame mainFrame;

    private final JLabel statItems    = bigStat("–");
    private final JLabel statExpiring = bigStat("–");
    private final JLabel statReady    = bigStat("–");

    private final JPanel expirySection  = new JPanel();
    private final JPanel suggestSection = new JPanel();

    public DashboardPanel(PantryService pantryService,
                          RecipeMatchingService matchingService,
                          MainFrame mainFrame) {
        this.pantryService   = pantryService;
        this.matchingService = matchingService;
        this.mainFrame       = mainFrame;
        setBackground(AppColors.CONTENT_BG);
        setLayout(new BorderLayout());
        buildLayout();
    }

    private void buildLayout() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBackground(AppColors.CONTENT_BG);

        wrapper.add(GuiUtils.headerPanel("Good morning \uD83D\uDC4B",
            "Here's what's going on in your pantry"));

        // Stat cards
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 12, 0));
        statsRow.setBackground(AppColors.CONTENT_BG);
        statsRow.setBorder(BorderFactory.createEmptyBorder(0, 24, 18, 24));
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        statExpiring.setForeground(AppColors.AMBER);
        statsRow.add(statCard(statItems,   "Pantry Items"));
        statsRow.add(statCard(statExpiring, "Expiring Soon"));
        statsRow.add(statCard(statReady,   "Ready to Cook"));
        wrapper.add(statsRow);

        // Expiry section
        expirySection.setLayout(new BoxLayout(expirySection, BoxLayout.Y_AXIS));
        expirySection.setBackground(AppColors.CONTENT_BG);
        expirySection.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));
        wrapper.add(expirySection);
        wrapper.add(Box.createVerticalStrut(12));

        // Suggestions section
        suggestSection.setLayout(new BoxLayout(suggestSection, BoxLayout.Y_AXIS));
        suggestSection.setBackground(AppColors.CONTENT_BG);
        suggestSection.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));
        wrapper.add(suggestSection);
        wrapper.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        List<PantryItem> all      = pantryService.getAllItems();
        List<PantryItem> expiring = pantryService.getNearExpiryItems(3);
        statItems.setText(String.valueOf(all.size()));
        statExpiring.setText(String.valueOf(expiring.size()));

        RecipeMatchingService.SuggestionResult result = matchingService.getSuggestions(3);
        long readyCount = result.suggestions.stream()
            .filter(s -> s.getMatchPercent() == 100).count();
        statReady.setText(String.valueOf(readyCount));

        // Expiry section
        expirySection.removeAll();
        if (!expiring.isEmpty()) {
            expirySection.add(sectionTitle("\u26A0  Expiring Soon"));
            JPanel card = GuiUtils.card();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
            for (PantryItem item : expiring) {
                String days = item.daysUntilExpiry() == 0 ? "today"
                    : "in " + item.daysUntilExpiry() + " day(s)";
                JLabel row = new JLabel("  \u2022 " + item.getName()
                    + "  \u00B7  " + item.getQuantity() + " " + item.getUnit()
                    + "  \u00B7  expires " + days);
                row.setFont(row.getFont().deriveFont(13f));
                row.setForeground(AppColors.AMBER_FG);
                card.add(row);
                card.add(Box.createVerticalStrut(4));
            }
            card.setAlignmentX(JPanel.LEFT_ALIGNMENT);
            expirySection.add(card);
        }

        // Suggestions section
        suggestSection.removeAll();
        List<RecipeSuggestion> top = result.suggestions.subList(
            0, Math.min(3, result.suggestions.size())
        );
        if (!top.isEmpty()) {
            suggestSection.add(Box.createVerticalStrut(12));
            suggestSection.add(sectionTitle("Top Suggestions"));
            JPanel card = GuiUtils.card();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
            for (RecipeSuggestion s : top) {
                JPanel row = new JPanel(new BorderLayout());
                row.setBackground(AppColors.CARD_BG);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
                JLabel name = new JLabel(s.getRecipe().getName());
                name.setFont(name.getFont().deriveFont(13f));
                Color pctBg = s.getMatchPercent() == 100
                    ? AppColors.GREEN_BG : AppColors.BLUE_BG;
                Color pctFg = s.getMatchPercent() == 100
                    ? AppColors.GREEN_FG : AppColors.BLUE_FG;
                JLabel pct = GuiUtils.tagLabel(s.getMatchPercent() + "%", pctBg, pctFg);
                row.add(name, BorderLayout.WEST);
                row.add(pct, BorderLayout.EAST);
                card.add(row);
                card.add(Box.createVerticalStrut(6));
            }
            card.setAlignmentX(JPanel.LEFT_ALIGNMENT);
            suggestSection.add(card);
        }

        revalidate();
        repaint();
    }

    private static JLabel bigStat(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 36f));
        lbl.setForeground(AppColors.ACCENT);
        lbl.setHorizontalAlignment(JLabel.CENTER);
        return lbl;
    }

    private static JPanel statCard(JLabel numLabel, String caption) {
        JPanel card = GuiUtils.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        numLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        JLabel capLbl = new JLabel(caption.toUpperCase());
        capLbl.setFont(capLbl.getFont().deriveFont(Font.PLAIN, 11f));
        capLbl.setForeground(AppColors.MUTED);
        capLbl.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        card.add(Box.createVerticalStrut(8));
        card.add(numLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(capLbl);
        card.add(Box.createVerticalStrut(8));
        return card;
    }

    private JLabel sectionTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 13f));
        lbl.setForeground(AppColors.MUTED);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        lbl.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        return lbl;
    }
}
