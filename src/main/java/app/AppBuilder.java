package app;

import data_access.history.FileHistoryDataAccessObject;
import data_access.pantry_access.PantryDataAccessObject;
import data_access.recipe.ApiKeyLoader;
import data_access.recipe.CachedRecipeDataAccess;
import data_access.recipe.SpoonacularRecipeDataAccess;
import data_access.shopping_list.FileShoppingListDataAccessObject;
import entity.PantryItemFactory;
import interface_adapter.add_item.AddItemController;
import interface_adapter.add_item.AddItemPresenter;
import interface_adapter.add_item.AddItemViewModel;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.delete_item.DeleteItemController;
import interface_adapter.delete_item.DeleteItemPresenter;
import interface_adapter.edit_item.EditItemController;
import interface_adapter.edit_item.EditItemPresenter;
import interface_adapter.edit_item.EditItemViewModel;
import interface_adapter.expiring.ExpiringController;
import interface_adapter.expiring.ExpiringPresenter;
import interface_adapter.expiring.ExpiringViewModel;
import interface_adapter.history.HistoryController;
import interface_adapter.history.HistoryPresenter;
import interface_adapter.history.HistoryViewModel;
import interface_adapter.load_pantry.LoadPantryController;
import interface_adapter.load_pantry.LoadPantryPresenter;
import interface_adapter.mark_item.MarkItemController;
import interface_adapter.mark_item.MarkItemPresenter;
import interface_adapter.shopping_list.ShoppingListViewModel;
import interface_adapter.shopping_list.add_entry.AddEntryController;
import interface_adapter.shopping_list.add_entry.AddEntryPresenter;
import interface_adapter.shopping_list.create_list.CreateListController;
import interface_adapter.shopping_list.create_list.CreateListPresenter;
import interface_adapter.shopping_list.load_list.LoadListController;
import interface_adapter.shopping_list.load_list.LoadListPresenter;
import interface_adapter.shopping_list.purchase_list.PurchaseListController;
import interface_adapter.shopping_list.purchase_list.PurchaseListPresenter;
import interface_adapter.shopping_list.remove_entry.RemoveEntryController;
import interface_adapter.shopping_list.remove_entry.RemoveEntryPresenter;
import interface_adapter.suggest_recipes.SuggestRecipesController;
import interface_adapter.suggest_recipes.SuggestRecipesPresenter;
import interface_adapter.suggest_recipes.SuggestRecipesViewModel;
import use_case.HistoryDataAccessInterface;
import use_case.PantryDataAccessInterface;
import use_case.add_item.AddItemInteractor;
import use_case.delete_item.DeleteItemInteractor;
import use_case.edit_item.EditItemInteractor;
import use_case.expiring.AlertQueue;
import use_case.expiring.ExpiringDataAccessInterface;
import use_case.expiring.ExpiringInteractor;
import use_case.history.HistoryInteractor;
import use_case.load_pantry.LoadPantryInteractor;
import use_case.mark_item.MarkItemInteractor;
import use_case.shopping_list.ShoppingListDataAccessInterface;
import use_case.shopping_list.add_entry.AddEntryInteractor;
import use_case.shopping_list.create_list.CreateListInteractor;
import use_case.shopping_list.load_list.LoadListInteractor;
import use_case.shopping_list.purchase_list.PurchaseListInteractor;
import use_case.shopping_list.remove_entry.RemoveEntryInteractor;
import use_case.suggest_recipes.PantryIngredientsDataAccessInterface;
import use_case.suggest_recipes.RecipeDataAccessInterface;
import use_case.suggest_recipes.SuggestRecipesInteractor;
import view.AddItemDialog;
import view.AppTheme;
import view.DashboardView;
import view.EditItemDialog;
import view.ExpiringView;
import view.HistoryView;
import view.RecipeView;
import view.ShoppingListView;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class AppBuilder {
    private static final String EXPIRED_AND_EXPIRING = "expired and expiring";
    private static final String SHOPPING_LISTS = "shopping lists";
    private static final String RECIPES = "recipes";
    private static final String PANTRY_HISTORY = "pantry history";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final PantryItemFactory pantryItemFactory = new PantryItemFactory();
    private final PantryDataAccessInterface pantryDataAccessObject;
    private final HistoryDataAccessInterface historyDataAccessObject;
    private final PantryIngredientsDataAccessInterface pantryIngredientsDataAccessObject;
    private final ExpiringDataAccessInterface expiringDataAccessObject;
    private final ShoppingListDataAccessInterface shoppingListDataAccessObject;

    private final AlertQueue alertQueue = new AlertQueue();

    private HistoryView historyView;
    private ExpiringView expiringView;
    private RecipeView recipeView;
    private ShoppingListView shoppingListView;

    private DashboardViewModel dashboardViewModel;
    private DashboardView dashboardView;
    private LoadPantryController loadPantryController;

    private AddItemViewModel addItemViewModel;
    private AddItemController addItemController;

    private EditItemViewModel editItemViewModel;
    private EditItemController editItemController;

    private String activeCardName = DashboardViewModel.VIEW_NAME;

    public AppBuilder(String csvPath) {
        final PantryDataAccessObject pantryDao =
                new PantryDataAccessObject(csvPath, pantryItemFactory);

        pantryDataAccessObject = pantryDao;
        pantryIngredientsDataAccessObject = pantryDao;
        expiringDataAccessObject = pantryDao;

        shoppingListDataAccessObject = new FileShoppingListDataAccessObject(
                Path.of(csvPath).resolveSibling("shopping_lists.csv").toString());
        historyDataAccessObject = new FileHistoryDataAccessObject(
                Path.of(csvPath).resolveSibling("history.csv").toString()
        );

        cardPanel.setBackground(AppTheme.CANVAS_BG);
    }

    public AppBuilder addDashboardView() {
        dashboardViewModel = new DashboardViewModel();
        dashboardView = new DashboardView(dashboardViewModel);
        cardPanel.add(dashboardView, DashboardViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoadPantryUseCase() {
        final LoadPantryPresenter presenter = new LoadPantryPresenter(dashboardViewModel);
        final LoadPantryInteractor interactor =
                new LoadPantryInteractor(pantryDataAccessObject, presenter);
        loadPantryController = new LoadPantryController(interactor);
        return this;
    }

    public AppBuilder addAddItemUseCase() {
        addItemViewModel = new AddItemViewModel();

        final AddItemPresenter presenter =
                new AddItemPresenter(addItemViewModel, loadPantryController::execute);
        final AddItemInteractor interactor = new AddItemInteractor(
                pantryDataAccessObject, presenter, pantryItemFactory, historyDataAccessObject);
        addItemController = new AddItemController(interactor);
        return this;
    }

    public AppBuilder addEditItemUseCase() {
        editItemViewModel = new EditItemViewModel();

        final EditItemPresenter presenter =
                new EditItemPresenter(editItemViewModel, loadPantryController::execute);
        final EditItemInteractor interactor = new EditItemInteractor(
                pantryDataAccessObject, presenter, historyDataAccessObject);

        editItemController = new EditItemController(interactor);
        return this;
    }

    public AppBuilder addMarkItemUseCase() {
        final MarkItemPresenter presenter = new MarkItemPresenter(
                loadPantryController::execute,
                dashboardView::showMarkItemSuccess,
                dashboardView::showMarkItemError);
        final MarkItemInteractor interactor = new MarkItemInteractor(
                pantryDataAccessObject, presenter, historyDataAccessObject);
        final MarkItemController controller = new MarkItemController(interactor);

        dashboardView.setMarkItemAction(controller::execute);
        return this;
    }

    public AppBuilder addDeleteItemUseCase() {
        final DeleteItemPresenter presenter = new DeleteItemPresenter(
                loadPantryController::execute,
                dashboardView::showDeleteItemSuccess,
                dashboardView::showDeleteItemError);

        final DeleteItemInteractor interactor =
                new DeleteItemInteractor(
                        pantryDataAccessObject,
                        presenter,
                        historyDataAccessObject
                );

        final DeleteItemController controller = new DeleteItemController(interactor);

        dashboardView.setDeleteItemAction(controller::execute);
        return this;
    }

    private void addExpiringView() {
        final ExpiringViewModel viewModel = new ExpiringViewModel();
        final ExpiringPresenter presenter = new ExpiringPresenter(viewModel);
        final ExpiringInteractor interactor = new ExpiringInteractor(
                expiringDataAccessObject,
                presenter,
                alertQueue
        );
        final ExpiringController controller = new ExpiringController(interactor);

        expiringView = new ExpiringView(viewModel, controller);

        final MarkItemPresenter markPresenter = new MarkItemPresenter(
                () -> {
                    expiringView.refresh();
                    loadPantryController.execute();
                },
                expiringView::showMarkItemSuccess,
                expiringView::showMarkItemError);
        final MarkItemInteractor markInteractor = new MarkItemInteractor(
                pantryDataAccessObject, markPresenter, historyDataAccessObject);
        final MarkItemController markController = new MarkItemController(markInteractor);
        expiringView.setMarkItemAction(markController::execute);

        cardPanel.add(expiringView, EXPIRED_AND_EXPIRING);
    }

    private void addHistoryView() {
        final HistoryViewModel historyViewModel =
                new HistoryViewModel();

        final HistoryPresenter presenter =
                new HistoryPresenter(historyViewModel);

        final HistoryInteractor interactor =
                new HistoryInteractor(
                        historyDataAccessObject,
                        presenter
                );

        final HistoryController controller =
                new HistoryController(interactor);

        historyView = new HistoryView(
                controller,
                historyViewModel
        );

        cardPanel.add(historyView, PANTRY_HISTORY);
    }

    private void addRecipeView() {
        final SuggestRecipesViewModel viewModel = new SuggestRecipesViewModel();

        final SuggestRecipesPresenter presenter =
                new SuggestRecipesPresenter(viewModel);

        final RecipeDataAccessInterface recipeDataAccess =
                new CachedRecipeDataAccess(
                        new SpoonacularRecipeDataAccess(ApiKeyLoader.spoonacularKey()));

        final SuggestRecipesInteractor interactor =
                new SuggestRecipesInteractor(
                        pantryIngredientsDataAccessObject,
                        recipeDataAccess,
                        presenter);

        final SuggestRecipesController controller =
                new SuggestRecipesController(interactor);

        recipeView = new RecipeView(
                controller,
                viewModel
        );

        cardPanel.add(recipeView, RECIPES);
    }

    private void addShoppingListView() {
        final ShoppingListViewModel viewModel = new ShoppingListViewModel();
        final LoadListController loadController = new LoadListController(
                new LoadListInteractor(shoppingListDataAccessObject, new LoadListPresenter(viewModel)));
        final CreateListController createController = new CreateListController(
                new CreateListInteractor(shoppingListDataAccessObject,
                        new CreateListPresenter(viewModel, loadController::execute)));
        final AddEntryController addController = new AddEntryController(
                new AddEntryInteractor(shoppingListDataAccessObject,
                        new AddEntryPresenter(viewModel, loadController::execute)));
        final RemoveEntryController removeController = new RemoveEntryController(
                new RemoveEntryInteractor(shoppingListDataAccessObject,
                        new RemoveEntryPresenter(viewModel, loadController::execute)));
        final PurchaseListPresenter purchasePresenter = new PurchaseListPresenter(
                viewModel, loadController::execute, loadPantryController::execute);
        final PurchaseListController purchaseController = new PurchaseListController(
                new PurchaseListInteractor(shoppingListDataAccessObject,
                        pantryDataAccessObject, historyDataAccessObject,
                        pantryItemFactory, purchasePresenter));
        shoppingListView = new ShoppingListView(viewModel, createController,
                loadController, addController, removeController, purchaseController);
        cardPanel.add(shoppingListView, SHOPPING_LISTS);
    }

    public JFrame build() {
        addExpiringView();
        addShoppingListView();
        addHistoryView();
        addRecipeView();

        final JLabel title = new JLabel("Pantry Tracker");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setForeground(AppTheme.TEXT_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        final JPanel headerBanner = AppTheme.createHeaderBanner(new BorderLayout());
        headerBanner.add(title, BorderLayout.WEST);

        final JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(AppTheme.CANVAS_BG);
        shell.add(headerBanner, BorderLayout.NORTH);
        shell.add(createSidebar(), BorderLayout.WEST);
        shell.add(cardPanel, BorderLayout.CENTER);
        shell.setPreferredSize(new Dimension(1020, 660));

        openView(DashboardViewModel.VIEW_NAME, loadPantryController::execute);

        final JFrame application = new JFrame("Pantry Tracker");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.setContentPane(shell);

        final AddItemDialog addItemDialog =
                new AddItemDialog(application, addItemController, addItemViewModel);
        dashboardView.setAddItemAction(addItemDialog::open);

        final EditItemDialog editItemDialog =
                new EditItemDialog(application, editItemController, editItemViewModel);
        dashboardView.setEditItemAction(editItemDialog::open);

        application.pack();
        application.setLocationRelativeTo(null);
        return application;
    }

    private JPanel createSidebar() {
        final JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 8));
        buttons.setOpaque(false);

        buttons.add(createNavigationButton(
                "Dashboard", DashboardViewModel.VIEW_NAME, loadPantryController::execute));
        buttons.add(createNavigationButton(
                "Expired and Expiring", EXPIRED_AND_EXPIRING, expiringView::refresh));
        buttons.add(createNavigationButton(
                "Add/View Shopping Lists", SHOPPING_LISTS, shoppingListView::refresh));
        buttons.add(createNavigationButton("Suggest Recipes", RECIPES, recipeView::refresh));
        buttons.add(createNavigationButton("View Pantry History", PANTRY_HISTORY, historyView::refresh));

        final JLabel brandFooter = new JLabel("PantryTracker");
        brandFooter.setForeground(AppTheme.TEXT_MUTED);
        brandFooter.setFont(brandFooter.getFont().deriveFont(Font.BOLD, 12f));

        final JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(AppTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(215, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, AppTheme.CARD_BORDER),
                BorderFactory.createEmptyBorder(14, 12, 12, 12)));
        sidebar.add(buttons, BorderLayout.NORTH);
        sidebar.add(brandFooter, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createNavigationButton(String label, String cardName) {
        return createNavigationButton(label, cardName, () -> { });
    }

    private JButton createNavigationButton(String label, String cardName, Runnable onOpen) {
        final JButton button = new JButton(label);
        AppTheme.styleNavButton(button, cardName.equals(activeCardName));
        button.addActionListener(event -> openView(cardName, onOpen));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                if (!cardName.equals(activeCardName)) {
                    button.setBackground(AppTheme.SECONDARY_BTN_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {
                if (!cardName.equals(activeCardName)) {
                    button.setBackground(AppTheme.CARD_BG);
                }
            }
        });
        navButtons.put(cardName, button);
        return button;
    }

    private void openView(String cardName, Runnable onOpen) {
        activeCardName = cardName;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            AppTheme.styleNavButton(entry.getValue(), entry.getKey().equals(cardName));
        }
        cardLayout.show(cardPanel, cardName);
        onOpen.run();
    }
}
