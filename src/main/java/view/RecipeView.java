package view;

import interface_adapter.suggest_recipes.SuggestRecipesController;
import interface_adapter.suggest_recipes.SuggestRecipesState;
import interface_adapter.suggest_recipes.SuggestRecipesViewModel;
import interface_adapter.suggest_recipes.SuggestRecipesViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

public class RecipeView extends JPanel implements SuggestRecipesViewModelListener {

    private final SuggestRecipesController controller;
    private final SuggestRecipesViewModel viewModel;

    private final JLabel errorLabel = new JLabel(" ");

    private final DefaultTableModel recipeTableModel = createTableModel(
            new String[]{"Recipe", "You have", "You need", "Link"});

    public RecipeView(SuggestRecipesController controller,
                      SuggestRecipesViewModel viewModel) {

        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        viewModel.addListener(this);

        final JLabel title = new JLabel("Suggested Recipes");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        final JButton refreshButton = new JButton("Suggest Again");
        refreshButton.addActionListener(event -> refresh());

        final JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(refreshButton);

        errorLabel.setForeground(Color.RED);

        final JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(controls, BorderLayout.CENTER);
        topPanel.add(errorLabel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        final JTable table = new JTable(recipeTableModel);
        table.setFillsViewportHeight(true);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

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

        for (SuggestRecipesState.RecipeRow row : state.getRecipeRows()) {
            recipeTableModel.addRow(new Object[]{
                    row.getTitle(),
                    row.getUsedIngredients(),
                    row.getMissingIngredients(),
                    row.getSourceUrl()
            });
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