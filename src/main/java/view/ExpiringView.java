package view;

import entity.EventType;
import interface_adapter.expiring.ExpiringController;
import interface_adapter.expiring.ExpiringState;
import interface_adapter.expiring.ExpiringViewModel;
import interface_adapter.expiring.ExpiringViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.function.BiConsumer;

/** A card in the shared application window displaying prioritized expiry alerts. */
public class ExpiringView extends JPanel implements ExpiringViewModelListener {
    private static final Color EXPIRED_BG = new Color(255, 236, 238);
    private static final Color EXPIRED_BORDER = new Color(222, 138, 132);
    private static final Color EXPIRED_TEXT = new Color(183, 28, 28);
    private static final Color WARNING_BG = new Color(255, 246, 214);
    private static final Color WARNING_BORDER = new Color(224, 178, 64);
    private static final Color WARNING_TEXT = new Color(180, 83, 9);

    private final ExpiringViewModel viewModel;
    private final ExpiringController controller;
    private final JPanel alertsListPanel = new JPanel();
    private final JLabel messageLabel = new JLabel(" ");
    private BiConsumer<String, EventType> markItemAction;

    public ExpiringView(ExpiringViewModel viewModel, ExpiringController controller) {
        this.viewModel = viewModel;
        this.controller = controller;

        setLayout(new BorderLayout(10, 12));
        setBackground(AppTheme.CANVAS_BG);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        final JLabel title = new JLabel("Expiry Notifications");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(AppTheme.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        alertsListPanel.setLayout(new BoxLayout(alertsListPanel, BoxLayout.Y_AXIS));
        alertsListPanel.setBackground(AppTheme.CANVAS_BG);
        alertsListPanel.setBorder(BorderFactory.createEmptyBorder(2, 2, 6, 6));

        final JPanel scrollContent = new JPanel(new BorderLayout());
        scrollContent.setBackground(AppTheme.CANVAS_BG);
        scrollContent.add(alertsListPanel, BorderLayout.NORTH);

        final JScrollPane scrollPane = new JScrollPane(scrollContent);
        AppTheme.styleScrollPane(scrollPane);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(AppTheme.CANVAS_BG);
        add(scrollPane, BorderLayout.CENTER);

        add(messageLabel, BorderLayout.SOUTH);

        viewModel.addListener(this);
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

    public void showMarkItemSuccess(EventType eventType) {
        final Color darkGreen = new Color(20, 100, 55);
        final Color lightGreen = new Color(232, 247, 237);
        final Color borderGreen = new Color(105, 173, 126);

        final JLabel checkmark = new JLabel("\u2713");
        checkmark.setForeground(darkGreen);
        checkmark.setFont(checkmark.getFont().deriveFont(Font.BOLD, 26f));

        final JLabel message = new JLabel("<html>Item successfully removed from pantry.<br>"
                + "REMOVAL REASON: " + eventType.name() + "</html>");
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

    /** Reload automatically when the sidebar opens this card. */
    public void refresh() {
        controller.execute();
    }

    @Override
    public void stateChanged() {
        final ExpiringState state = viewModel.getState();
        final List<ExpiringState.AlertRow> rows = state.getAlerts();
        alertsListPanel.removeAll();

        if (rows.isEmpty()) {
            final JLabel emptyLabel = new JLabel("No items expiring within 5 days.");
            emptyLabel.setForeground(AppTheme.TEXT_MUTED);
            emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            alertsListPanel.add(emptyLabel);
        } else {
            for (ExpiringState.AlertRow row : rows) {
                alertsListPanel.add(createAlertCard(row));
                alertsListPanel.add(Box.createRigidArea(new Dimension(0, 8)));
            }
        }

        final boolean failed = !state.getErrorMessage().isEmpty();
        messageLabel.setForeground(failed ? AppTheme.DANGER_TEXT : AppTheme.TEXT_MUTED);
        messageLabel.setText(failed
                ? state.getErrorMessage()
                : rows.isEmpty()
                ? "All pantry items are fresh."
                : rows.size() + " alert(s) active.");

        alertsListPanel.revalidate();
        alertsListPanel.repaint();
    }

    private JPanel createAlertCard(ExpiringState.AlertRow row) {
        final Color fill = row.isExpired() ? EXPIRED_BG : WARNING_BG;
        final Color border = row.isExpired() ? EXPIRED_BORDER : WARNING_BORDER;
        final Color textColor = row.isExpired() ? EXPIRED_TEXT : WARNING_TEXT;

        final JPanel card = AppTheme.createTintedCardPanel(
                new BorderLayout(12, 4), fill, border, 10, 14, 10, 14);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        final JLabel nameLabel = new JLabel(row.getName());
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 15f));
        nameLabel.setForeground(textColor);

        final JLabel expiryLabel = new JLabel(row.getExpiryText());
        expiryLabel.setFont(expiryLabel.getFont().deriveFont(Font.BOLD, 13f));
        expiryLabel.setForeground(textColor);

        final JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(expiryLabel);
        rightPanel.add(createMarkItemButton("Discarded", row.getItemId(), EventType.DISCARDED));

        card.add(nameLabel, BorderLayout.CENTER);
        card.add(rightPanel, BorderLayout.EAST);

        return card;
    }

    private JButton createMarkItemButton(String label, String itemId, EventType eventType) {
        final JButton button = new JButton(label);
        AppTheme.styleDangerButton(button);
        final BiConsumer<String, EventType> action = markItemAction;
        button.setEnabled(action != null);

        if (action != null) {
            button.addActionListener(event -> action.accept(itemId, eventType));
        }

        return button;
    }
}
