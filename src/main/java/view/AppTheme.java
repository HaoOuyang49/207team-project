package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Dimension;
import java.awt.Rectangle;

/**
 * Shared warm saffron-gold color palette, drop-shadowed card containers,
 * and button styles for the application UI.
 */
public final class AppTheme {
    // Core saffron-gold palette anchored on sRGB(244, 202, 22)
    public static final Color PRIMARY_GOLD = new Color(244, 202, 22);
    public static final Color PRIMARY_GOLD_LIGHT = new Color(250, 221, 96);
    public static final Color PRIMARY_GOLD_HOVER = new Color(232, 188, 14);
    public static final Color DEEP_GOLD = new Color(196, 152, 10);

    // Warm canvas, sidebar, and tinted card surfaces
    public static final Color CANVAS_BG = new Color(253, 250, 240);
    public static final Color SIDEBAR_BG = new Color(247, 238, 208);
    public static final Color CARD_BG = new Color(255, 251, 235);
    public static final Color CARD_BORDER = new Color(224, 198, 120);

    // Translucent warm umber drop-shadow layers
    public static final Color SHADOW_DARK = new Color(168, 140, 64, 68);
    public static final Color SHADOW_LIGHT = new Color(168, 140, 64, 26);

    // Typography colors
    public static final Color TEXT_DARK = new Color(45, 36, 18);
    public static final Color TEXT_MUTED = new Color(110, 92, 54);

    // Semantic button / status colors
    public static final Color SECONDARY_BTN_BG = new Color(249, 241, 214);
    public static final Color SECONDARY_BTN_HOVER = new Color(243, 230, 186);
    public static final Color DANGER_BG = new Color(254, 236, 234);
    public static final Color DANGER_HOVER = new Color(250, 218, 214);
    public static final Color DANGER_BORDER = new Color(222, 138, 132);
    public static final Color DANGER_TEXT = new Color(172, 32, 32);

    private static final int CARD_RADIUS = 12;
    private static final int SHADOW_OFFSET = 4;

    private AppTheme() {
    }

    /** Creates a rounded, tinted card panel with a soft multi-layer drop shadow. */
    public static JPanel createCardPanel(LayoutManager layout,
                                         int topPadding, int leftPadding,
                                         int bottomPadding, int rightPadding) {
        return createTintedCardPanel(
                layout, CARD_BG, CARD_BORDER,
                topPadding, leftPadding, bottomPadding, rightPadding);
    }

    /** Creates a rounded card panel with custom fill and border colors plus drop shadow. */
    public static JPanel createTintedCardPanel(LayoutManager layout,
                                               Color fillColor, Color borderColor,
                                               int topPadding, int leftPadding,
                                               int bottomPadding, int rightPadding) {
        final JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics graphics) {
                final Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                final int cardWidth = getWidth() - SHADOW_OFFSET;
                final int cardHeight = getHeight() - SHADOW_OFFSET;

                if (cardWidth > 0 && cardHeight > 0) {
                    // Outer penumbra and inner drop shadow
                    g2.setColor(SHADOW_LIGHT);
                    g2.fillRoundRect(3, 4, cardWidth, cardHeight, CARD_RADIUS, CARD_RADIUS);

                    g2.setColor(SHADOW_DARK);
                    g2.fillRoundRect(2, 2, cardWidth, cardHeight, CARD_RADIUS, CARD_RADIUS);

                    // Tinted card surface
                    g2.setColor(fillColor);
                    g2.fillRoundRect(0, 0, cardWidth - 1, cardHeight - 1, CARD_RADIUS, CARD_RADIUS);

                    // Crisp card outline
                    g2.setColor(borderColor);
                    g2.drawRoundRect(0, 0, cardWidth - 1, cardHeight - 1, CARD_RADIUS, CARD_RADIUS);
                }

                g2.dispose();
                super.paintComponent(graphics);
            }
        };

        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(
                topPadding,
                leftPadding,
                bottomPadding + SHADOW_OFFSET,
                rightPadding + SHADOW_OFFSET));
        return panel;
    }

    /** Creates the shaded saffron-gold top header banner. */
    public static JPanel createHeaderBanner(LayoutManager layout) {
        final JPanel banner = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics graphics) {
                final Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setPaint(new GradientPaint(
                        0, 0, PRIMARY_GOLD,
                        getWidth(), 0, PRIMARY_GOLD_LIGHT));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        banner.setOpaque(false);
        banner.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, DEEP_GOLD));
        return banner;
    }

    /** Styles primary call-to-action buttons with solid saffron gold. */
    public static void stylePrimaryButton(JButton button) {
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.setForeground(TEXT_DARK);
        button.setBackground(PRIMARY_GOLD);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DEEP_GOLD, 1),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        installHover(button, PRIMARY_GOLD, PRIMARY_GOLD_HOVER);
    }

    /** Styles standard action buttons with a warm cream-gold tint. */
    public static void styleSecondaryButton(JButton button) {
        button.setForeground(TEXT_DARK);
        button.setBackground(SECONDARY_BTN_BG);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(5, 11, 5, 11)));
        installHover(button, SECONDARY_BTN_BG, SECONDARY_BTN_HOVER);
    }

    /** Styles destructive/waste buttons (Discarded, Delete) with a soft rose tint. */
    public static void styleDangerButton(JButton button) {
        button.setForeground(DANGER_TEXT);
        button.setBackground(DANGER_BG);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DANGER_BORDER, 1),
                BorderFactory.createEmptyBorder(5, 11, 5, 11)));
        installHover(button, DANGER_BG, DANGER_HOVER);
    }

    /** Styles left-sidebar navigation buttons and updates active state visuals. */
    public static void styleNavButton(JButton button, boolean active) {
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        if (active) {
            button.setFont(button.getFont().deriveFont(Font.BOLD));
            button.setForeground(TEXT_DARK);
            button.setBackground(PRIMARY_GOLD);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 4, 1, 1, DEEP_GOLD),
                    BorderFactory.createEmptyBorder(8, 10, 8, 12)));
        } else {
            button.setFont(button.getFont().deriveFont(Font.PLAIN));
            button.setForeground(TEXT_DARK);
            button.setBackground(CARD_BG);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(CARD_BORDER, 1),
                    BorderFactory.createEmptyBorder(8, 13, 8, 12)));
        }
    }

    private static void installHover(JButton button, Color normal, Color hover) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                if (button.isEnabled()) {
                    button.setBackground(hover);
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {
                button.setBackground(normal);
            }
        });
    }

    private static final int SCROLL_UNIT_INCREMENT = 24;
    private static final int SCROLL_BLOCK_INCREMENT = 144;

    /** Styles scrollbars and increases wheel scroll speed on a scroll pane. */
    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1));
        scrollPane.getViewport().setBackground(CARD_BG);
        scrollPane.setBackground(SIDEBAR_BG);

        styleScrollBar(scrollPane.getVerticalScrollBar());
        styleScrollBar(scrollPane.getHorizontalScrollBar());
    }

    private static void styleScrollBar(JScrollBar scrollBar) {
        if (scrollBar == null) {
            return;
        }
        scrollBar.setBackground(SIDEBAR_BG);
        scrollBar.setForeground(PRIMARY_GOLD);
        scrollBar.setPreferredSize(new Dimension(11, 11));
        scrollBar.setUnitIncrement(SCROLL_UNIT_INCREMENT);
        scrollBar.setBlockIncrement(SCROLL_BLOCK_INCREMENT);
        scrollBar.setUI(new SaffronScrollBarUI());
    }

    private static final class SaffronScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void paintTrack(Graphics graphics, JComponent component, Rectangle trackBounds) {
            final Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setColor(SIDEBAR_BG);
            g2.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            g2.dispose();
        }

        @Override
        protected void paintThumb(Graphics graphics, JComponent component, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }

            final Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            final Color fill = isDragging
                    ? DEEP_GOLD
                    : isThumbRollover()
                    ? PRIMARY_GOLD_HOVER
                    : PRIMARY_GOLD;

            final int x = thumbBounds.x + 2;
            final int y = thumbBounds.y + 2;
            final int width = Math.max(4, thumbBounds.width - 4);
            final int height = Math.max(8, thumbBounds.height - 4);
            final int arc = Math.min(width, height);

            g2.setColor(fill);
            g2.fillRoundRect(x, y, width, height, arc, arc);

            g2.setColor(DEEP_GOLD);
            g2.drawRoundRect(x, y, width - 1, height - 1, arc, arc);

            g2.dispose();
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createThemedArrowButton(orientation);
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createThemedArrowButton(orientation);
        }

        private JButton createThemedArrowButton(int orientation) {
            final JButton button = super.createDecreaseButton(orientation);
            button.setBackground(SECONDARY_BTN_BG);
            button.setForeground(TEXT_DARK);
            button.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1));
            return button;
        }
    }
}
