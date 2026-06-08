package smantry.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import smantry.model.Ingredient;
import smantry.model.RecipeSuggestion;
import smantry.service.ShoppingListService;

/**
 * Dialog showing full recipe details with match information.
 *
 * When opened from the Suggestions panel it shows which ingredients are
 * present (green tick) or missing (red cross), and offers a button to
 * add the missing ones to the shopping list (Scenario B).
 * When opened from the Recipe Library, only the basic details are shown.
 */
public class RecipeDetailDialog extends JDialog {

    private final RecipeSuggestion suggestion;
    private final ShoppingListService shoppingService;

    public RecipeDetailDialog(Frame owner, RecipeSuggestion suggestion,
                              ShoppingListService shoppingService) {
        super(owner, suggestion.getRecipe().getName(), true);
        this.suggestion     = suggestion;
        this.shoppingService = shoppingService;
        setSize(500, 580);
        setResizable(true);
        setLocationRelativeTo(owner);
        buildLayout();
    }

    private void buildLayout() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppColors.CARD_BG);

        // Scrollable content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(AppColors.CARD_BG);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));

        // Header
        JLabel category = new JLabel(
            suggestion.getRecipe().getCategory() != null
                ? suggestion.getRecipe().getCategory().toUpperCase() : ""
        );
        category.setFont(category.getFont().deriveFont(10f));
        category.setForeground(AppColors.MUTED);
        category.setAlignmentX(JLabel.LEFT_ALIGNMENT);

        JLabel titleLbl = new JLabel(suggestion.getRecipe().getName());
        titleLbl.setFont(titleLbl.getFont().deriveFont(Font.BOLD, 20f));
        titleLbl.setForeground(AppColors.TEXT);
        titleLbl.setAlignmentX(JLabel.LEFT_ALIGNMENT);

        // Tags row
        JPanel tags = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tags.setBackground(AppColors.CARD_BG);
        tags.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        Color pctBg = suggestion.getMatchPercent() == 100
            ? AppColors.GREEN_BG : AppColors.BLUE_BG;
        Color pctFg = suggestion.getMatchPercent() == 100
            ? AppColors.GREEN_FG : AppColors.BLUE_FG;
        tags.add(GuiUtils.tagLabel(suggestion.getMatchPercent() + "% match", pctBg, pctFg));
        if (suggestion.isUsesExpiringItems()) {
            tags.add(GuiUtils.tagLabel("⚠ Uses expiring items",
                AppColors.AMBER_BG, AppColors.AMBER_FG));
        }
        if (suggestion.getRecipe().getPrepTimeMinutes() > 0) {
            tags.add(GuiUtils.tagLabel("⏱ " + suggestion.getRecipe().getPrepTimeMinutes() + " min",
                new java.awt.Color(0xF3F4F6), AppColors.MUTED));
        }

        content.add(category);
        content.add(Box.createVerticalStrut(4));
        content.add(titleLbl);
        content.add(Box.createVerticalStrut(10));
        content.add(tags);
        content.add(Box.createVerticalStrut(18));

        // Ingredients section
        content.add(sectionLabel("INGREDIENTS"));
        content.add(Box.createVerticalStrut(6));

        for (Ingredient ing : suggestion.getRecipe().getIngredients()) {
            boolean missing = suggestion.getMissingIngredients().stream()
                .anyMatch(m -> m.getName().equalsIgnoreCase(ing.getName()));
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setBackground(AppColors.CARD_BG);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
            JLabel icon = new JLabel(missing ? "✗" : "✓");
            icon.setForeground(missing ? AppColors.RED_FG : AppColors.GREEN_FG);
            icon.setFont(icon.getFont().deriveFont(Font.BOLD, 13f));
            JLabel nameLbl = new JLabel(ing.getName());
            nameLbl.setFont(nameLbl.getFont().deriveFont(13f));
            JLabel qtyLbl = new JLabel(ing.getRequiredQuantity() + " " + ing.getUnit());
            qtyLbl.setFont(qtyLbl.getFont().deriveFont(12f));
            qtyLbl.setForeground(AppColors.MUTED);
            if (missing) {
                nameLbl.setForeground(AppColors.RED_FG);
            }
            row.add(icon, BorderLayout.WEST);
            row.add(nameLbl, BorderLayout.CENTER);
            row.add(qtyLbl, BorderLayout.EAST);
            row.setAlignmentX(JPanel.LEFT_ALIGNMENT);
            content.add(row);
            content.add(Box.createVerticalStrut(4));
        }

        content.add(Box.createVerticalStrut(14));

        // Instructions
        content.add(sectionLabel("INSTRUCTIONS"));
        content.add(Box.createVerticalStrut(6));
        JTextArea instructions = new JTextArea(
            suggestion.getRecipe().getInstructions() != null
                ? suggestion.getRecipe().getInstructions() : "No instructions provided."
        );
        instructions.setEditable(false);
        instructions.setLineWrap(true);
        instructions.setWrapStyleWord(true);
        instructions.setFont(instructions.getFont().deriveFont(13f));
        instructions.setBackground(AppColors.CARD_BG);
        instructions.setForeground(AppColors.TEXT);
        instructions.setBorder(null);
        instructions.setAlignmentX(JTextArea.LEFT_ALIGNMENT);
        content.add(instructions);
        content.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        // Bottom buttons
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        bottom.setBackground(AppColors.CARD_BG);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BORDER));

        if (suggestion.hasMissingIngredients()) {
            JButton shopBtn = GuiUtils.primaryButton(
                "🛒  Add " + suggestion.getMissingIngredients().size()
                + " missing to shopping list"
            );
            shopBtn.addActionListener(e -> {
                shoppingService.addFromMissingIngredients(suggestion.getMissingIngredients());
                JOptionPane.showMessageDialog(this,
                    "Missing ingredients added to your shopping list.",
                    "Done", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            });
            bottom.add(shopBtn);
        }

        JButton close = GuiUtils.secondaryButton("Close");
        close.addActionListener(e -> dispose());
        bottom.add(close);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 11f));
        lbl.setForeground(AppColors.MUTED);
        lbl.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        return lbl;
    }
}
