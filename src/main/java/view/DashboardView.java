package view;

import entity.EventType;
import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.dashboard.DashboardViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class DashboardView extends JPanel implements DashboardViewModelListener {
    private final DashboardViewModel dashboardViewModel;
    private final JPanel cardGrid = new JPanel(new GridLayout(0, 2, 12, 12));
    private final JButton addItemButton = new JButton("Add Item");
    private Consumer<DashboardState.PantryRow> openEditItemDialog;
    private BiConsumer<String, EventType> markItemAction;
    private Consumer<String> deleteItemAction;

    public DashboardView(DashboardViewModel dashboardViewModel) {
        this.dashboardViewModel = dashboardViewModel;

        setLayout(new BorderLayout(0, 14));
        setBackground(AppTheme.CANVAS_BG);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        final JLabel headingTitle = new JLabel("In-Pantry");
        headingTitle.setFont(headingTitle.getFont().deriveFont(Font.BOLD, 22f));
        headingTitle.setForeground(AppTheme.TEXT_DARK);

        AppTheme.stylePrimaryButton(addItemButton);
        addItemButton.setEnabled(false);

        final JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(headingTitle, BorderLayout.WEST);
        heading.add(addItemButton, BorderLayout.EAST);
        add(heading, BorderLayout.NORTH);

        cardGrid.setBackground(AppTheme.CANVAS_BG);
        cardGrid.setBorder(BorderFactory.createEmptyBorder(2, 2, 6, 6));

        final JPanel scrollContent = new JPanel(new BorderLayout());
        scrollContent.setBackground(AppTheme.CANVAS_BG);
        scrollContent.add(cardGrid, BorderLayout.NORTH);

        final JScrollPane scrollPane = new JScrollPane(scrollContent);
        AppTheme.styleScrollPane(scrollPane);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(AppTheme.CANVAS_BG);
        add(scrollPane, BorderLayout.CENTER);

        dashboardViewModel.addListener(this);
        stateChanged();
    }

    public void setAddItemAction(Runnable openAddItemDialog) {
        addItemButton.addActionListener(event -> openAddItemDialog.run());
        addItemButton.setEnabled(true);
    }

    public void setEditItemAction(Consumer<DashboardState.PantryRow> openEditItemDialog) {
        this.openEditItemDialog = openEditItemDialog;
        stateChanged();
    }

    public void setMarkItemAction(BiConsumer<String, EventType> markItemAction) {
        this.markItemAction = markItemAction;
        stateChanged();
    }

    public void showMarkItemError(String errorMessage) {
        JOptionPane.showMessageDialog(
                this, errorMessage, "Could Not Update Pantry", JOptionPane.ERROR_MESSAGE);
    }

    public void setDeleteItemAction(Consumer<String> deleteItemAction) {
        this.deleteItemAction = deleteItemAction;
        stateChanged();
    }

    public void showDeleteItemSuccess() {
        showSuccessPopup("Item successfully deleted.");
    }

    public void showMarkItemSuccess(EventType eventType) {
        showSuccessPopup("<html>Item successfully removed from pantry.<br>"
                + "REMOVAL REASON: " + eventType.name() + "</html>");
    }

    private void showSuccessPopup(String messageText) {
        final Color darkGreen = new Color(20, 100, 55);
        final Color lightGreen = new Color(232, 247, 237);
        final Color borderGreen = new Color(105, 173, 126);

        final JLabel checkmark = new JLabel("\u2713");
        checkmark.setForeground(darkGreen);
        checkmark.setFont(checkmark.getFont().deriveFont(Font.BOLD, 26f));

        final JLabel message = new JLabel(messageText);
        message.setForeground(darkGreen);

        final JPanel messagePanel = new JPanel(new BorderLayout(10, 0));
        messagePanel.setBackground(lightGreen);
        messagePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderGreen),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        messagePanel.add(checkmark, BorderLayout.WEST);
        messagePanel.add(message, BorderLayout.CENTER);

        final JButton okButton = new JButton("OK");
        AppTheme.styleSecondaryButton(okButton);

        final JOptionPane popup = new JOptionPane(
                messagePanel,
                JOptionPane.INFORMATION_MESSAGE,
                JOptionPane.DEFAULT_OPTION,
                null,
                new Object[] {okButton});

        final JDialog dialog = popup.createDialog(this, "Success");
        okButton.addActionListener(event -> dialog.dispose());
        dialog.getRootPane().setDefaultButton(okButton);
        dialog.setVisible(true);
    }

    public void showDeleteItemError(String errorMessage) {
        JOptionPane.showMessageDialog(
                this, errorMessage, "Could Not Delete Item", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void stateChanged() {
        final List<DashboardState.PantryRow> rows =
                dashboardViewModel.getState().getPantryRows();
        cardGrid.removeAll();

        if (rows.isEmpty()) {
            final JLabel emptyLabel = new JLabel("Your pantry is empty.");
            emptyLabel.setForeground(AppTheme.TEXT_MUTED);
            cardGrid.add(emptyLabel);
        } else {
            for (DashboardState.PantryRow row : rows) {
                cardGrid.add(createItemCard(row));
            }

            if (rows.size() % 2 != 0) {
                final JPanel spacer = new JPanel();
                spacer.setOpaque(false);
                cardGrid.add(spacer);
            }
        }

        cardGrid.revalidate();
        cardGrid.repaint();
    }

    private JPanel createItemCard(DashboardState.PantryRow row) {
        final JPanel card = AppTheme.createCardPanel(new BorderLayout(0, 10), 12, 14, 12, 14);

        final JLabel nameLabel = new JLabel(row.getName());
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 15f));
        nameLabel.setForeground(AppTheme.TEXT_DARK);

        final JLabel quantityLabel = new JLabel(row.getQuantityText());
        quantityLabel.setFont(quantityLabel.getFont().deriveFont(Font.BOLD, 13f));
        quantityLabel.setForeground(AppTheme.TEXT_MUTED);

        final JLabel expiryLabel = new JLabel(row.getExpiryText());
        expiryLabel.setForeground(AppTheme.TEXT_MUTED);

        final JPanel details = new JPanel(new BorderLayout(8, 4));
        details.setOpaque(false);
        details.add(nameLabel, BorderLayout.CENTER);
        details.add(quantityLabel, BorderLayout.EAST);
        details.add(expiryLabel, BorderLayout.SOUTH);
        card.add(details, BorderLayout.NORTH);

        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.setOpaque(false);

        final JButton editButton = new JButton("Edit");
        AppTheme.styleSecondaryButton(editButton);
        editButton.setEnabled(openEditItemDialog != null);
        if (openEditItemDialog != null) {
            editButton.addActionListener(event -> openEditItemDialog.accept(row));
        }
        actions.add(editButton);
        actions.add(createMarkItemButton("Used", row.getItemId(), EventType.USED, false));
        actions.add(createMarkItemButton("Discarded", row.getItemId(), EventType.DISCARDED, true));

        final JButton deleteButton = new JButton("Delete");
        AppTheme.styleDangerButton(deleteButton);
        final Consumer<String> deleteAction = deleteItemAction;
        deleteButton.setEnabled(deleteAction != null);

        if (deleteAction != null) {
            deleteButton.addActionListener(event -> deleteAction.accept(row.getItemId()));
        }

        actions.add(deleteButton);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private JButton createMarkItemButton(String label, String itemId,
                                         EventType eventType, boolean isDanger) {
        final JButton button = new JButton(label);
        if (isDanger) {
            AppTheme.styleDangerButton(button);
        } else {
            AppTheme.styleSecondaryButton(button);
        }

        final BiConsumer<String, EventType> action = markItemAction;
        button.setEnabled(action != null);

        if (action != null) {
            button.addActionListener(event -> action.accept(itemId, eventType));
        }

        return button;
    }
}
