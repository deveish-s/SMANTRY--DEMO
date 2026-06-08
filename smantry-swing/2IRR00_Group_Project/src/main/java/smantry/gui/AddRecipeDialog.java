package smantry.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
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
import javax.swing.JTextField;
import smantry.model.Ingredient;
import smantry.model.Recipe;

/**
 * Dialog for adding a new recipe with a dynamic ingredient list.
 * Rows can be added or removed individually before saving.
 */
public class AddRecipeDialog extends JDialog {

    private final JTextField nameField     = GuiUtils.formField();
    private final JTextField categoryField = GuiUtils.formField();
    private final JTextField timeField     = GuiUtils.formField();
    private final JTextArea  instrArea     = new JTextArea(5, 30);
    private final JPanel     ingPanel      = new JPanel();
    private Recipe result = null;

    public AddRecipeDialog(Frame owner) {
        super(owner, "Add New Recipe", true);
        setSize(540, 600);
        setResizable(true);
        setLocationRelativeTo(owner);
        buildLayout();
        addIngredientRow(); // start with one empty row
    }

    private void buildLayout() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppColors.CARD_BG);

        // Scrollable form area
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppColors.CARD_BG);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));

        GridBagConstraints lc = new GridBagConstraints();
        lc.gridx = 0; lc.anchor = GridBagConstraints.NORTHWEST;
        lc.insets = new Insets(8, 0, 8, 12);

        GridBagConstraints fc = new GridBagConstraints();
        fc.gridx = 1; fc.fill = GridBagConstraints.HORIZONTAL;
        fc.weightx = 1.0; fc.insets = new Insets(8, 0, 8, 0);

        addRow(form, "Name *",          nameField,     lc, fc, 0);
        addRow(form, "Category",        categoryField, lc, fc, 1);
        addRow(form, "Prep time (min)", timeField,     lc, fc, 2);

        // Instructions
        lc.gridy = 3; fc.gridy = 3;
        lc.anchor = GridBagConstraints.NORTHWEST;
        form.add(fieldLabel("Instructions"), lc);
        instrArea.setLineWrap(true);
        instrArea.setWrapStyleWord(true);
        instrArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        fc.fill = GridBagConstraints.BOTH;
        fc.weighty = 0.3;
        form.add(new JScrollPane(instrArea), fc);

        // Ingredients section
        lc.gridy = 4; fc.gridy = 4;
        fc.fill = GridBagConstraints.HORIZONTAL; fc.weighty = 0;
        form.add(fieldLabel("Ingredients"), lc);

        ingPanel.setLayout(new BoxLayout(ingPanel, BoxLayout.Y_AXIS));
        ingPanel.setBackground(AppColors.CARD_BG);

        JPanel ingWrapper = new JPanel(new BorderLayout(0, 4));
        ingWrapper.setBackground(AppColors.CARD_BG);
        ingWrapper.add(ingPanel, BorderLayout.CENTER);

        JButton addRow = GuiUtils.secondaryButton("＋  Add ingredient");
        addRow.addActionListener(e -> addIngredientRow());
        ingWrapper.add(addRow, BorderLayout.SOUTH);
        form.add(ingWrapper, fc);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        root.add(scroll, BorderLayout.CENTER);

        // Footer buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(AppColors.CARD_BG);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BORDER));
        JButton cancel = GuiUtils.secondaryButton("Cancel");
        JButton save   = GuiUtils.primaryButton("Add Recipe");
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> save());
        footer.add(cancel);
        footer.add(save);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(save);
    }

    private void addIngredientRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        row.setBackground(AppColors.CARD_BG);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JTextField nameF = new JTextField(12);
        nameF.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
        JTextField qtyF = new JTextField(5);
        qtyF.setBorder(nameF.getBorder());
        JTextField unitF = new JTextField(6);
        unitF.setBorder(nameF.getBorder());

        JButton rem = new JButton("✕");
        rem.setFocusPainted(false);
        rem.setBorderPainted(false);
        rem.setBackground(AppColors.CARD_BG);
        rem.setForeground(AppColors.MUTED);
        rem.setFont(rem.getFont().deriveFont(11f));
        rem.addActionListener(e -> {
            ingPanel.remove(row);
            ingPanel.revalidate();
            ingPanel.repaint();
        });

        row.add(new JLabel("Name:"));
        row.add(nameF);
        row.add(new JLabel("Qty:"));
        row.add(qtyF);
        row.add(new JLabel("Unit:"));
        row.add(unitF);
        row.add(rem);

        row.putClientProperty("nameField", nameF);
        row.putClientProperty("qtyField",  qtyF);
        row.putClientProperty("unitField", unitF);

        ingPanel.add(row);
        ingPanel.revalidate();
        ingPanel.repaint();
    }

    private void save() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Recipe name is required.",
                "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int prepTime = 0;
        if (!timeField.getText().trim().isEmpty()) {
            try {
                prepTime = Integer.parseInt(timeField.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Prep time must be a number.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        List<Ingredient> ingredients = new ArrayList<>();
        for (java.awt.Component comp : ingPanel.getComponents()) {
            if (comp instanceof JPanel) {
                JPanel row = (JPanel) comp;
                JTextField nf = (JTextField) row.getClientProperty("nameField");
                JTextField qf = (JTextField) row.getClientProperty("qtyField");
                JTextField uf = (JTextField) row.getClientProperty("unitField");
                if (nf != null && !nf.getText().trim().isEmpty()) {
                    double qty = 0;
                    try {
                        qty = Double.parseDouble(qf.getText().trim());
                    } catch (NumberFormatException ignored) { }
                    ingredients.add(new Ingredient(
                        nf.getText().trim(), qty,
                        uf.getText().trim()
                    ));
                }
            }
        }

        result = new Recipe(null, name,
            categoryField.getText().trim(),
            prepTime,
            instrArea.getText().trim(),
            ingredients
        );
        dispose();
    }

    private void addRow(JPanel form, String label, JTextField field,
            GridBagConstraints lc, GridBagConstraints fc, int row) {
        lc.gridy = row; fc.gridy = row;
        form.add(fieldLabel(label), lc);
        form.add(field, fc);
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(AppColors.MUTED);
        lbl.setFont(lbl.getFont().deriveFont(12f));
        return lbl;
    }

    /** Returns the new Recipe, or null if the user cancelled. */
    public Recipe getResult() { return result; }
}
