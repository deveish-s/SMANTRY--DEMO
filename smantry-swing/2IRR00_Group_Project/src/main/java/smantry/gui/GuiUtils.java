package smantry.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.Border;

/**
 * Factory methods that produce consistently styled Swing components.
 * Used by all GUI panels to keep the visual design uniform.
 */
public final class GuiUtils {

    private GuiUtils() { }

    // ── Buttons ──────────────────────────────────────────────────────────────

    /** Green primary action button. */
    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(AppColors.ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(btn.getFont().deriveFont(Font.BOLD, 13f));
        return btn;
    }

    /** Light secondary button (gray outline style). */
    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(0xF3F4F6));
        btn.setForeground(AppColors.TEXT);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(AppColors.BORDER));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** Red danger button (delete / clear). */
    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(AppColors.RED_BG);
        btn.setForeground(AppColors.RED);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── Labels ────────────────────────────────────────────────────────────────

    /** Bold page title label. */
    public static JLabel titleLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 22f));
        lbl.setForeground(AppColors.TEXT);
        return lbl;
    }

    /** Muted subtitle label. */
    public static JLabel subtitleLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(lbl.getFont().deriveFont(13f));
        lbl.setForeground(AppColors.MUTED);
        return lbl;
    }

    /** Small coloured tag label (e.g. status badges). */
    public static JLabel tagLabel(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel("  " + text + "  ");
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setForeground(fg);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 11f));
        lbl.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        return lbl;
    }

    /** Coloured tag for pantry item status. */
    public static JLabel statusTag(String status) {
        switch (status) {
            case "EXPIRED":
                return tagLabel(status, AppColors.RED_BG, AppColors.RED_FG);
            case "NEAR EXPIRY":
                return tagLabel(status, AppColors.AMBER_BG, AppColors.AMBER_FG);
            default:
                return tagLabel(status, AppColors.GREEN_BG, AppColors.GREEN_FG);
        }
    }

    // ── Panels / Cards ────────────────────────────────────────────────────────

    /**
     * Creates a white card JPanel with a border and padding.
     * Used as a visual container matching the web app's card style.
     */
    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(AppColors.CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        return panel;
    }

    /**
     * Creates a page header panel with a title and subtitle line.
     * Added at the top of every content panel.
     */
    public static JPanel headerPanel(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setLayout(new javax.swing.BoxLayout(panel, javax.swing.BoxLayout.Y_AXIS));
        panel.setBackground(AppColors.CONTENT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 12, 24));
        JLabel titleLbl = titleLabel(title);
        titleLbl.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        JLabel subLbl = subtitleLabel(subtitle);
        subLbl.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        panel.add(titleLbl);
        panel.add(javax.swing.Box.createVerticalStrut(4));
        panel.add(subLbl);
        return panel;
    }

    // ── Text fields ───────────────────────────────────────────────────────────

    /** Standard form text field with consistent height. */
    public static JTextField formField() {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(200, 32));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return field;
    }

    /** Returns a horizontal separator panel. */
    public static JPanel separator() {
        JPanel sep = new JPanel();
        sep.setBackground(AppColors.BORDER);
        sep.setPreferredSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }
}
