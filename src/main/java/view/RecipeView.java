package view;

import interface_adapter.suggest_recipes.SuggestRecipesController;
import interface_adapter.suggest_recipes.SuggestRecipesState;
import interface_adapter.suggest_recipes.SuggestRecipesViewModel;
import interface_adapter.suggest_recipes.SuggestRecipesViewModelListener;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class RecipeView extends JPanel implements SuggestRecipesViewModelListener {

    private final SuggestRecipesController controller;
    private final SuggestRecipesViewModel viewModel;

    private static final int LINK_COLUMN = 3;
    private static final String OPEN_LINK_TEXT = "Open ↗";
    private static final int CELL_PADDING = 18;
    private static final int MAX_COLUMN_WIDTH = 520;

    private static final String HEADING = "Suggested Recipes";
    private static final Color MAKEABLE_ROW = new Color(222, 247, 225);

    private static final List<String> KONAMI = List.of(
            "UP", "UP", "DOWN", "DOWN", "LEFT", "RIGHT", "LEFT", "RIGHT", "B", "A");

    private final JLabel headingLabel = new JLabel(HEADING);
    private final JLabel errorLabel = new JLabel(" ");

    private final DefaultTableModel recipeTableModel = createTableModel(
            new String[]{"Recipe", "You have", "You need", "Link"});

    // The table shows "Open" rather than the address, so the recipe columns get
    // the width instead; the addresses are kept here, one per row, for the click.
    private final List<String> recipeUrls = new ArrayList<>();

    // Which rows the pantry covers outright, so they can be picked out at a glance.
    private final List<Boolean> makeableRows = new ArrayList<>();

    private JTable recipeTable;
    private int konamiProgress;

    public RecipeView(SuggestRecipesController controller,
                      SuggestRecipesViewModel viewModel) {

        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout(10, 12));
        setBackground(AppTheme.CANVAS_BG);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        viewModel.addListener(this);

        headingLabel.setFont(headingLabel.getFont().deriveFont(Font.BOLD, 22f));
        headingLabel.setForeground(AppTheme.TEXT_DARK);

        final JButton refreshButton = new JButton("Suggest Again");
        AppTheme.stylePrimaryButton(refreshButton);
        refreshButton.addActionListener(event -> refresh());

        errorLabel.setForeground(AppTheme.DANGER_TEXT);

        final JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(headingLabel, BorderLayout.WEST);
        headerRow.add(refreshButton, BorderLayout.EAST);

        final JPanel topPanel = new JPanel(new BorderLayout(0, 6));
        topPanel.setOpaque(false);
        topPanel.add(headerRow, BorderLayout.NORTH);
        topPanel.add(errorLabel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        recipeTable = createRecipeTable();
        final JScrollPane scrollPane = new JScrollPane(recipeTable);
        AppTheme.styleScrollPane(scrollPane);

        final JPanel tableCard = AppTheme.createCardPanel(new BorderLayout(), 10, 10, 10, 10);
        tableCard.add(scrollPane, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        installKonamiCode();

        stateChanged();
    }

    // The lookup reaches the network, so it runs off the event thread to keep
    // the window responsive while recipes are being fetched.
    public void refresh() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controller.execute();
                return null;
            }
        }.execute();
    }

    // The presenter now runs on the worker thread, and Swing components may only
    // be touched on the event thread, so the repaint is handed back to it.
    @Override
    public void stateChanged() {
        SwingUtilities.invokeLater(this::render);
    }

    private void render() {
        final SuggestRecipesState state = viewModel.getState();

        errorLabel.setText(state.getErrorMessage().isEmpty()
                ? " " : state.getErrorMessage());

        recipeTableModel.setRowCount(0);
        recipeUrls.clear();
        makeableRows.clear();

        for (SuggestRecipesState.RecipeRow row : state.getRecipeRows()) {
            recipeUrls.add(row.getSourceUrl());
            makeableRows.add(row.canMakeNow());
            recipeTableModel.addRow(new Object[]{
                    row.getTitle(),
                    row.getUsedIngredients(),
                    row.getMissingIngredients(),
                    OPEN_LINK_TEXT
            });
        }

        sizeColumnsToContent();
    }

    // Each column is measured against every value now in it, so "You have" takes
    // only what one word needs and the ingredient lists get the rest. Anything
    // past the cap stays truncated, and its tooltip still carries the full text.
    private void sizeColumnsToContent() {
        if (recipeTable == null) {
            return;
        }

        for (int column = 0; column < recipeTable.getColumnCount(); column++) {
            int widest = headerWidth(column);

            for (int row = 0; row < recipeTable.getRowCount(); row++) {
                final Component cell = recipeTable.prepareRenderer(
                        recipeTable.getCellRenderer(row, column), row, column);
                widest = Math.max(widest, cell.getPreferredSize().width);
            }

            recipeTable.getColumnModel().getColumn(column).setPreferredWidth(
                    Math.min(widest + CELL_PADDING, MAX_COLUMN_WIDTH));
        }
    }

    private int headerWidth(int column) {
        final TableColumn tableColumn = recipeTable.getColumnModel().getColumn(column);
        final TableCellRenderer renderer = recipeTable.getTableHeader().getDefaultRenderer();

        return renderer.getTableCellRendererComponent(
                        recipeTable, tableColumn.getHeaderValue(), false, false, -1, column)
                .getPreferredSize().width;
    }

    // Columns are narrower than their contents, so every cell carries its own
    // full text as a tooltip and nothing is readable only by guesswork.
    private JTable createRecipeTable() {
        final JTable table = new JTable(recipeTableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                final Component component = super.prepareRenderer(renderer, row, column);
                if (component instanceof JComponent) {
                    ((JComponent) component).setToolTipText(tooltipFor(row, column));
                }
                if (!isRowSelected(row)) {
                    component.setBackground(isMakeable(row) ? MAKEABLE_ROW : AppTheme.CARD_BG);
                }
                return component;
            }
        };

        table.setFillsViewportHeight(true);
        table.setRowHeight(26);
        table.setBackground(AppTheme.CARD_BG);
        table.setForeground(AppTheme.TEXT_DARK);
        table.setGridColor(AppTheme.SIDEBAR_BG);
        table.setSelectionBackground(AppTheme.PRIMARY_GOLD);
        table.setSelectionForeground(AppTheme.TEXT_DARK);

        final JTableHeader header = table.getTableHeader();
        header.setBackground(AppTheme.SIDEBAR_BG);
        header.setForeground(AppTheme.TEXT_DARK);
        header.setFont(header.getFont().deriveFont(Font.BOLD));

        // Columns keep the width their contents need rather than being squeezed
        // into the window, so the scroll pane scrolls sideways when they don't fit.
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                final int row = table.rowAtPoint(event.getPoint());
                final int column = table.columnAtPoint(event.getPoint());

                if (row >= 0 && row < recipeUrls.size() && column == LINK_COLUMN) {
                    openInBrowser(recipeUrls.get(row));
                }
            }
        });

        table.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                final boolean overLink =
                        table.columnAtPoint(event.getPoint()) == LINK_COLUMN
                                && table.rowAtPoint(event.getPoint()) >= 0;
                table.setCursor(Cursor.getPredefinedCursor(
                        overLink ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });

        return table;
    }

    private boolean isMakeable(int row) {
        return row >= 0 && row < makeableRows.size() && makeableRows.get(row);
    }

    // Easter egg. Lives entirely in the view: it changes a label and nothing
    // else, so no other layer can observe it and no test depends on it.
    private void installKonamiCode() {
        final InputMap inputMap = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        final ActionMap actionMap = getActionMap();

        final Set<String> distinctKeys = new LinkedHashSet<>(KONAMI);

        for (String key : distinctKeys) {
            final String actionName = "konami." + key;

            inputMap.put(KeyStroke.getKeyStroke(key), actionName);
            actionMap.put(actionName, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    advanceKonami(key);
                }
            });
        }
    }

    private void advanceKonami(String key) {
        if (!isShowing()) {
            konamiProgress = 0;
            return;
        }

        if (key.equals(KONAMI.get(konamiProgress))) {
            konamiProgress++;
        } else {
            konamiProgress = key.equals(KONAMI.get(0)) ? 1 : 0;
        }

        if (konamiProgress == KONAMI.size()) {
            konamiProgress = 0;
            headingLabel.setText("🍳 " + HEADING + " 🍳");
        }
    }

    private String tooltipFor(int row, int column) {
        if (column == LINK_COLUMN && row < recipeUrls.size()) {
            return recipeUrls.get(row);
        }
        return String.valueOf(recipeTableModel.getValueAt(row, column));
    }

    private void openInBrowser(String url) {
        if (!Desktop.isDesktopSupported()
                || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            errorLabel.setText("This system cannot open a browser. The address is " + url);
            return;
        }

        try {
            Desktop.getDesktop().browse(URI.create(url));
        } catch (IOException | IllegalArgumentException exception) {
            errorLabel.setText("Could not open " + url);
        }
    }

    private static DefaultTableModel createTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
