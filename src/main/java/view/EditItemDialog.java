package view;

import entity.Unit;
import interface_adapter.dashboard.DashboardState.PantryRow;
import interface_adapter.edit_item.EditItemController;
import interface_adapter.edit_item.EditItemViewModel;
import interface_adapter.edit_item.EditItemViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;

public class EditItemDialog extends JDialog implements EditItemViewModelListener {
    private final JTextField nameField = new JTextField(20);
    private final JTextField amountField = new JTextField(6);
    private final JComboBox<Unit> unitDropdown = new JComboBox<>(Unit.values());
    private final JTextField expiryDateField = new JTextField(20);
    private final JLabel errorLabel = new JLabel(" ");

    private String itemId;

    public EditItemDialog(Window owner, EditItemController editItemController,
                          EditItemViewModel editItemViewModel) {
        super(owner, "Edit Item", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);

        final JPanel form = AppTheme.createCardPanel(new GridLayout(0, 2, 10, 10), 12, 14, 12, 14);
        form.add(new JLabel("Item name"));
        form.add(nameField);

        final JPanel quantityFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        quantityFields.setOpaque(false);
        quantityFields.add(amountField);
        quantityFields.add(unitDropdown);
        form.add(new JLabel("Quantity"));
        form.add(quantityFields);

        form.add(new JLabel("Expiry date (YYYY-MM-DD)"));
        form.add(expiryDateField);

        final JButton cancelButton = new JButton("Cancel");
        AppTheme.styleSecondaryButton(cancelButton);
        cancelButton.addActionListener(event -> setVisible(false));

        final JButton saveButton = new JButton("Save");
        AppTheme.stylePrimaryButton(saveButton);
        saveButton.addActionListener(event -> editItemController.execute(
                itemId,
                nameField.getText(),
                amountField.getText(),
                (Unit) unitDropdown.getSelectedItem(),
                expiryDateField.getText()));

        final JPanel buttons = new JPanel(new BorderLayout());
        buttons.setOpaque(false);
        buttons.add(cancelButton, BorderLayout.WEST);
        buttons.add(saveButton, BorderLayout.EAST);

        // Reserve room for validation messages while the dialog is open.
        errorLabel.setPreferredSize(new Dimension(360, 42));
        errorLabel.setForeground(AppTheme.DANGER_TEXT);

        final JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBackground(AppTheme.CANVAS_BG);
        content.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        content.add(form, BorderLayout.NORTH);
        content.add(errorLabel, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().setDefaultButton(saveButton);

        editItemViewModel.addListener(this);
    }

    public void open(PantryRow row) {
        itemId = row.getItemId();
        nameField.setText(row.getName());
        amountField.setText(row.getAmount());
        unitDropdown.setSelectedItem(Unit.valueOf(row.getUnit()));
        expiryDateField.setText(row.getExpiryDate());
        errorLabel.setText(" ");

        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    @Override
    public void itemSaved() {
        setVisible(false);
    }

    @Override
    public void saveFailed(String errorMessage) {
        errorLabel.setText("<html>" + errorMessage + "</html>");
    }
}
