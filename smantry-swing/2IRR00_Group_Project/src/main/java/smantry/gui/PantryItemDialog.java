package smantry.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import smantry.model.PantryItem;

/**
 * Modal dialog for adding a new pantry item or editing an existing one.
 * After the dialog closes, call getResult() to retrieve the populated item.
 * Returns null if the user cancelled.
 */
public class PantryItemDialog extends JDialog {

    private final JTextField nameField   = GuiUtils.formField();
    private final JTextField qtyField    = GuiUtils.formField();
    private final JTextField unitField   = GuiUtils.formField();
    private final JTextField expiryField = GuiUtils.formField();

    private PantryItem result = null;
    private final PantryItem existing;

    public PantryItemDialog(Frame owner, PantryItem existing) {
        super(owner, existing == null ? "Add Pantry Item" : "Edit Item", true);
        this.existing = existing;
        setSize(400, 320);
        setResizable(false);
        setLocationRelativeTo(owner);
        buildLayout();
        if (existing != null) { populate(); }
    }

    private void buildLayout() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(AppColors.CARD_BG);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppColors.CARD_BG);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 8, 24));

        GridBagConstraints lc = new GridBagConstraints();
        lc.gridx = 0; lc.anchor = GridBagConstraints.WEST;
        lc.insets = new Insets(6, 0, 6, 12);

        GridBagConstraints fc = new GridBagConstraints();
        fc.gridx = 1; fc.fill = GridBagConstraints.HORIZONTAL;
        fc.weightx = 1.0; fc.insets = new Insets(6, 0, 6, 0);

        expiryField.setToolTipText("Format: YYYY-MM-DD  (leave blank for no expiry)");
        expiryField.setPreferredSize(new Dimension(200, 32));

        addRow(form, "Name *",            nameField,   lc, fc, 0);
        addRow(form, "Quantity *",        qtyField,    lc, fc, 1);
        addRow(form, "Unit",              unitField,   lc, fc, 2);
        addRow(form, "Expiry (YYYY-MM-DD)", expiryField, lc, fc, 3);

        root.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        buttons.setBackground(AppColors.CARD_BG);
        buttons.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BORDER));

        JButton cancel = GuiUtils.secondaryButton("Cancel");
        JButton save   = GuiUtils.primaryButton("Save");

        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> save());

        buttons.add(cancel);
        buttons.add(save);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(save);
    }

    private void addRow(JPanel form, String label, JTextField field,
            GridBagConstraints lc, GridBagConstraints fc, int row) {
        lc.gridy = row;
        fc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setForeground(AppColors.MUTED);
        lbl.setFont(lbl.getFont().deriveFont(12f));
        form.add(lbl, lc);
        form.add(field, fc);
    }

    private void populate() {
        nameField.setText(existing.getName());
        qtyField.setText(String.valueOf(existing.getQuantity()));
        unitField.setText(existing.getUnit() != null ? existing.getUnit() : "");
        if (existing.getExpirationDate() != null) {
            expiryField.setText(existing.getExpirationDate().toString());
        }
    }

    private void save() {
        String name = nameField.getText().trim();
        String qtyStr = qtyField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required.", "Validation",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        double qty;
        try {
            qty = Double.parseDouble(qtyStr);
            if (qty < 0) { throw new NumberFormatException("negative"); }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantity must be a positive number.",
                "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String expStr = expiryField.getText().trim();
        LocalDate expiry = null;
        if (!expStr.isEmpty()) {
            try {
                expiry = LocalDate.parse(expStr);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this,
                    "Expiry must be in YYYY-MM-DD format (e.g. 2026-12-31).",
                    "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        String id = existing != null ? existing.getId() : null;
        result = new PantryItem(id, name, qty, unitField.getText().trim(), expiry);
        dispose();
    }

    /** Returns the created/updated item, or null if the user cancelled. */
    public PantryItem getResult() { return result; }
}
