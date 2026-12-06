package app;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import java.awt.Color;

public class Main {
    private static final Color PRIMARY_GOLD = new Color(244, 202, 22);
    private static final Color DEEP_GOLD = new Color(214, 170, 12);
    private static final Color CANVAS_BG = new Color(253, 250, 240);
    private static final Color SHADED_SURFACE = new Color(248, 240, 214);
    private static final Color CARD_BG = new Color(255, 254, 250);
    private static final Color TEXT_DARK = new Color(45, 36, 18);

    private Main() {
        // Entry point only; never instantiated.
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            applyTheme();

            final JFrame application = new AppBuilder("pantry.csv")
                    .addDashboardView()
                    .addLoadPantryUseCase()
                    .addAddItemUseCase()
                    .addEditItemUseCase()
                    .addMarkItemUseCase()
                    .addDeleteItemUseCase()
                    .build();

            application.setVisible(true);
        });
    }

    private static void applyTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Look & Feel if unavailable.
        }

        final ColorUIResource canvas = new ColorUIResource(CANVAS_BG);
        final ColorUIResource shaded = new ColorUIResource(SHADED_SURFACE);
        final ColorUIResource card = new ColorUIResource(CARD_BG);
        final ColorUIResource gold = new ColorUIResource(PRIMARY_GOLD);
        final ColorUIResource deepGold = new ColorUIResource(DEEP_GOLD);
        final ColorUIResource text = new ColorUIResource(TEXT_DARK);

        UIManager.put("Panel.background", canvas);
        UIManager.put("OptionPane.background", canvas);
        UIManager.put("ScrollPane.background", canvas);
        UIManager.put("Viewport.background", card);

        UIManager.put("Label.foreground", text);
        UIManager.put("TitledBorder.titleColor", text);
        UIManager.put("TitledBorder.border", BorderFactory.createLineBorder(deepGold, 1));

        UIManager.put("Button.background", shaded);
        UIManager.put("Button.foreground", text);
        UIManager.put("Button.select", gold);
        UIManager.put("Button.focus", deepGold);

        UIManager.put("TextField.background", card);
        UIManager.put("TextField.foreground", text);
        UIManager.put("TextField.caretForeground", text);
        UIManager.put("ComboBox.background", card);
        UIManager.put("ComboBox.foreground", text);
        UIManager.put("ComboBox.selectionBackground", gold);
        UIManager.put("ComboBox.selectionForeground", text);

        UIManager.put("Table.background", card);
        UIManager.put("Table.foreground", text);
        UIManager.put("Table.gridColor", shaded);
        UIManager.put("Table.selectionBackground", gold);
        UIManager.put("Table.selectionForeground", text);
        UIManager.put("TableHeader.background", shaded);
        UIManager.put("TableHeader.foreground", text);
    }
}
