package view;

import interface_adapter.expiring.ExpiringController;
import interface_adapter.expiring.ExpiringState;
import interface_adapter.expiring.ExpiringViewModel;
import interface_adapter.expiring.ExpiringViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

/** A card in the shared application window displaying prioritized expiry alerts. */
public class ExpiringView extends JPanel implements ExpiringViewModelListener {
    private static final Color EXPIRED_BG = new Color(255, 235, 238);
    private static final Color EXPIRED_TEXT = new Color(183, 28, 28);
    private static final Color WARNING_BG = new Color(255, 248, 225);
    private static final Color WARNING_TEXT = new Color(230, 81, 0);
    private static final Color ERROR_TEXT = new Color(160, 0, 0);

    private final ExpiringViewModel viewModel;
    private final ExpiringController controller;
    private final JPanel alertsListPanel = new JPanel();
    private final JButton refreshButton = new JButton("Refresh");
    private final JLabel messageLabel = new JLabel(" ");

    public ExpiringView(ExpiringViewModel viewModel, ExpiringController controller) {
        this.viewModel = viewModel;
        this.controller = controller;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        final JLabel title = new JLabel("Expiry Notifications");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        final JPanel header = new JPanel(new BorderLayout());
        header.add(title, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        alertsListPanel.setLayout(new BoxLayout(alertsListPanel, BoxLayout.Y_AXIS));
        final JPanel scrollContent = new JPanel(new BorderLayout());
        scrollContent.add(alertsListPanel, BorderLayout.NORTH);
        add(new JScrollPane(scrollContent), BorderLayout.CENTER);

        add(messageLabel, BorderLayout.SOUTH);

        refreshButton.addActionListener(event -> refresh());
        viewModel.addListener(this);
        stateChanged();
    }

    /** Reload when the sidebar opens this card. */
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
            emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            alertsListPanel.add(emptyLabel);
        } else {
            for (ExpiringState.AlertRow row : rows) {
                alertsListPanel.add(createAlertCard(row));
                alertsListPanel.add(Box.createRigidArea(new Dimension(0, 8)));
            }
        }

        final boolean failed = !state.getErrorMessage().isEmpty();
        messageLabel.setForeground(failed ? ERROR_TEXT : Color.DARK_GRAY);
        messageLabel.setText(failed
                ? state.getErrorMessage()
                : rows.isEmpty()
                ? "All pantry items are fresh."
                : rows.size() + " alert(s) active.");

        alertsListPanel.revalidate();
        alertsListPanel.repaint();
    }

    private JPanel createAlertCard(ExpiringState.AlertRow row) {
        final JPanel card = new JPanel(new BorderLayout(8, 4));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        card.setBackground(row.isExpired() ? EXPIRED_BG : WARNING_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(row.isExpired() ? EXPIRED_TEXT : WARNING_TEXT, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        final JLabel nameLabel = new JLabel(row.getName());
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 14f));
        nameLabel.setForeground(row.isExpired() ? EXPIRED_TEXT : WARNING_TEXT);

        final JLabel expiryLabel = new JLabel(row.getExpiryText());
        expiryLabel.setForeground(row.isExpired() ? EXPIRED_TEXT : WARNING_TEXT);

        card.add(nameLabel, BorderLayout.CENTER);
        card.add(expiryLabel, BorderLayout.EAST);

        // Note: Used / Discarded action buttons (BiConsumer<String, EventType> markItemAction)
        // are implemented separately in DashboardView and omitted here.

        return card;
    }
}