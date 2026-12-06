package view;

import entity.Unit;
import interface_adapter.shopping_list.ShoppingListState;
import interface_adapter.shopping_list.ShoppingListViewModel;
import interface_adapter.shopping_list.ShoppingListViewModelListener;
import interface_adapter.shopping_list.add_entry.AddEntryController;
import interface_adapter.shopping_list.create_list.CreateListController;
import interface_adapter.shopping_list.load_list.LoadListController;
import interface_adapter.shopping_list.purchase_list.PurchaseListController;
import interface_adapter.shopping_list.remove_entry.RemoveEntryController;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

/** A card in the shared application window; all changes go through use cases. */
public class ShoppingListView extends JPanel implements ShoppingListViewModelListener {
    private final ShoppingListViewModel viewModel;
    private final CreateListController createController;
    private final LoadListController loadController;
    private final AddEntryController addController;
    private final RemoveEntryController removeController;
    private final PurchaseListController purchaseController;
    private final JTextField listNameField = new JTextField(20);
    private final JTextField itemNameField = new JTextField(18);
    private final JTextField amountField = new JTextField(5);
    private final JComboBox<Unit> unitDropdown = new JComboBox<>(Unit.values());
    private final JLabel activeListLabel = new JLabel();
    private final JLabel messageLabel = new JLabel(" ");
    private final JButton addButton = new JButton("Add Item");
    private final JButton removeButton = new JButton("Remove Selected");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton purchaseButton = new JButton("Purchase Entire List");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Item", "Amount", "Unit", "Purchased"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            if (column == 1) {
                return Integer.class;
            }
            return String.class;
        }
    };
    private final JTable table = new JTable(tableModel);

    public ShoppingListView(ShoppingListViewModel viewModel,
                            CreateListController createController,
                            LoadListController loadController,
                            AddEntryController addController,
                            RemoveEntryController removeController,
                            PurchaseListController purchaseController) {
        this.viewModel = viewModel;
        this.createController = createController;
        this.loadController = loadController;
        this.addController = addController;
        this.removeController = removeController;
        this.purchaseController = purchaseController;

        setLayout(new BorderLayout(10, 12));
        setBackground(AppTheme.CANVAS_BG);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        final JLabel title = new JLabel("Shopping Lists");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(AppTheme.TEXT_DARK);

        final JLabel subtitle = new JLabel("Enter a name to create a list or reopen a saved list.");
        subtitle.setForeground(AppTheme.TEXT_MUTED);

        activeListLabel.setFont(activeListLabel.getFont().deriveFont(Font.BOLD, 13f));
        activeListLabel.setForeground(AppTheme.TEXT_DARK);

        final JPanel titleBlock = new JPanel(new GridLayout(0, 1, 0, 4));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(subtitle);

        final JPanel header = new JPanel(new BorderLayout(0, 8));
        header.setOpaque(false);
        header.add(titleBlock, BorderLayout.NORTH);
        header.add(createListPanel(), BorderLayout.CENTER);
        header.add(activeListLabel, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        styleTable(table);
        table.setFillsViewportHeight(true);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        final JScrollPane scrollPane = new JScrollPane(table);
        AppTheme.styleScrollPane(scrollPane);
        scrollPane.setColumnHeaderView(table.getTableHeader());
        add(scrollPane, BorderLayout.CENTER);

        AppTheme.styleDangerButton(removeButton);
        AppTheme.styleSecondaryButton(refreshButton);
        AppTheme.stylePrimaryButton(purchaseButton);

        final JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        footer.add(createEntryPanel(), BorderLayout.NORTH);

        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(removeButton);
        actions.add(refreshButton);
        actions.add(purchaseButton);
        footer.add(actions, BorderLayout.CENTER);
        footer.add(messageLabel, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);

        listNameField.setName("listName");
        itemNameField.setName("itemName");
        amountField.setName("amount");
        unitDropdown.setName("unit");
        table.setName("entries");
        removeButton.addActionListener(event -> removeSelected());
        refreshButton.addActionListener(event -> refresh());
        purchaseButton.addActionListener(event -> purchaseList());
        table.getSelectionModel().addListSelectionListener(event ->
                removeButton.setEnabled(table.getSelectedRow() >= 0));
        viewModel.addListener(this);
        stateChanged();
    }

    private JPanel createListPanel() {
        final JPanel panel = AppTheme.createCardPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 2), 8, 10, 8, 10);

        final JButton createButton = new JButton("Create List");
        final JButton openButton = new JButton("Open List");
        AppTheme.stylePrimaryButton(createButton);
        AppTheme.styleSecondaryButton(openButton);

        panel.add(new JLabel("List name:"));
        panel.add(listNameField);
        panel.add(createButton);
        panel.add(openButton);

        createButton.addActionListener(event -> createController.execute(listNameField.getText()));
        openButton.addActionListener(event -> loadController.execute(listNameField.getText()));
        listNameField.addActionListener(event -> loadController.execute(listNameField.getText()));
        return panel;
    }

    private JPanel createEntryPanel() {
        final JPanel card = AppTheme.createCardPanel(new BorderLayout(0, 6), 8, 12, 8, 12);

        final JLabel sectionTitle = new JLabel("Add to the opened list");
        sectionTitle.setFont(sectionTitle.getFont().deriveFont(Font.BOLD, 12f));
        sectionTitle.setForeground(AppTheme.TEXT_MUTED);
        card.add(sectionTitle, BorderLayout.NORTH);

        final JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setOpaque(false);
        AppTheme.stylePrimaryButton(addButton);

        controls.add(new JLabel("Item:"));
        controls.add(itemNameField);
        controls.add(new JLabel("Amount:"));
        controls.add(amountField);
        controls.add(unitDropdown);
        controls.add(addButton);
        addButton.addActionListener(event -> addEntry());

        card.add(controls, BorderLayout.CENTER);
        return card;
    }

    private static void styleTable(JTable table) {
        table.setBackground(AppTheme.CARD_BG);
        table.setForeground(AppTheme.TEXT_DARK);
        table.setGridColor(AppTheme.SIDEBAR_BG);
        table.setSelectionBackground(AppTheme.PRIMARY_GOLD);
        table.setSelectionForeground(AppTheme.TEXT_DARK);

        final JTableHeader header = table.getTableHeader();
        header.setBackground(AppTheme.SIDEBAR_BG);
        header.setForeground(AppTheme.TEXT_DARK);
        header.setFont(header.getFont().deriveFont(Font.BOLD));
    }

    private void addEntry() {
        final int amount;
        try {
            amount = Integer.parseInt(amountField.getText().trim());
        } catch (NumberFormatException exception) {
            viewModel.showError("Amount must be a positive whole number.");
            return;
        }
        addController.execute(viewModel.getState().getListName(), itemNameField.getText(),
                amount, (Unit) unitDropdown.getSelectedItem());
    }

    private void removeSelected() {
        final int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        final int modelRow = table.convertRowIndexToModel(selectedRow);
        final String itemName = (String) tableModel.getValueAt(modelRow, 0);
        removeController.execute(viewModel.getState().getListName(), itemName);
    }

    private void purchaseList() {
        final String listName = viewModel.getState().getListName();
        final int answer = JOptionPane.showConfirmDialog(
                this,
                "Purchase every item in \"" + listName + "\"?\n"
                        + "Items will be added to the pantry and this list will be cleared.",
                "Confirm Purchase",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (answer == JOptionPane.YES_OPTION) {
            purchaseController.execute(listName);
        }
    }

    /** Reload when the sidebar opens this card, keeping the current list selected. */
    public void refresh() {
        final String listName = viewModel.getState().getListName();
        if (!listName.isEmpty()) {
            loadController.execute(listName);
        }
    }

    @Override
    public void stateChanged() {
        final ShoppingListState state = viewModel.getState();
        final boolean opened = !state.getListName().isEmpty();
        activeListLabel.setText(opened
                ? "Opened list: " + state.getListName() : "No list opened.");
        tableModel.setRowCount(0);
        for (ShoppingListState.EntryRow entry : state.getEntries()) {
            tableModel.addRow(new Object[]{entry.getItemName(), entry.getAmount(),
                    entry.getUnit(), entry.isPurchased() ? "Yes" : "No"});
        }
        itemNameField.setEnabled(opened);
        amountField.setEnabled(opened);
        unitDropdown.setEnabled(opened);
        addButton.setEnabled(opened);
        refreshButton.setEnabled(opened);
        purchaseButton.setEnabled(opened && !state.getEntries().isEmpty());
        removeButton.setEnabled(false);

        final boolean failed = !state.getErrorMessage().isEmpty();
        messageLabel.setForeground(failed ? AppTheme.DANGER_TEXT : AppTheme.TEXT_MUTED);
        messageLabel.setText(failed ? state.getErrorMessage()
                : opened ? state.getEntries().size() + " item(s). Changes are saved automatically."
                : "Create or open a list to get started.");
    }
}
