package view;

import interface_adapter.history.HistoryController;
import interface_adapter.history.HistoryState;
import interface_adapter.history.HistoryViewModel;
import interface_adapter.history.HistoryViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Displays pantry history and waste statistics,
 * with an optional date filter for the history log.
 */
public class HistoryView extends JPanel
        implements HistoryViewModelListener {

  private final HistoryController controller;
  private final HistoryViewModel viewModel;

  private final JTextField fromField = new JTextField(10);
  private final JTextField toField = new JTextField(10);
  private final JLabel errorLabel = new JLabel(" ");

  private final DefaultTableModel historyTableModel =
          createTableModel(new String[]{
                  "Date", "Food", "Quantity", "Event"
          });

  private final DefaultTableModel wasteTableModel =
          createTableModel(new String[]{
                  "Food", "Purchased", "Used",
                  "Discarded", "Waste Rate",
                  "Frequently Wasted"
          });

  /**
   * Sets up the history page, including the date filter and tables.
   *
   * @param controller handles history requests
   * @param viewModel provides the data to display
   */
  public HistoryView(HistoryController controller,
                     HistoryViewModel viewModel) {

    this.controller = controller;
    this.viewModel = viewModel;

    setLayout(new BorderLayout(10, 12));
    setBackground(AppTheme.CANVAS_BG);
    setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

    viewModel.addListener(this);

    final JPanel topPanel = new JPanel(new BorderLayout(0, 8));
    topPanel.setOpaque(false);

    final JLabel title = new JLabel("History & Waste Tracking");
    title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
    title.setForeground(AppTheme.TEXT_DARK);

    topPanel.add(title, BorderLayout.NORTH);
    topPanel.add(createFilterPanel(), BorderLayout.CENTER);

    errorLabel.setForeground(AppTheme.DANGER_TEXT);
    topPanel.add(errorLabel, BorderLayout.SOUTH);

    add(topPanel, BorderLayout.NORTH);

    final JPanel tables = new JPanel(new GridLayout(2, 1, 0, 12));
    tables.setOpaque(false);

    tables.add(createTablePanel("History Log", historyTableModel));
    tables.add(createTablePanel("Waste Statistics - All Time", wasteTableModel));

    add(tables, BorderLayout.CENTER);

    stateChanged();
  }

  private JPanel createFilterPanel() {
    final JPanel panel = AppTheme.createCardPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 2), 8, 10, 8, 10);

    final JButton filterButton = new JButton("Apply Filter");
    final JButton showAllButton = new JButton("Show All");
    AppTheme.stylePrimaryButton(filterButton);
    AppTheme.styleSecondaryButton(showAllButton);

    panel.add(new JLabel("From (YYYY-MM-DD):"));
    panel.add(fromField);

    panel.add(new JLabel("To:"));
    panel.add(toField);

    panel.add(filterButton);
    panel.add(showAllButton);

    filterButton.addActionListener(event -> refresh());

    showAllButton.addActionListener(event -> {
      fromField.setText("");
      toField.setText("");
      refresh();
    });

    return panel;
  }

  private JPanel createTablePanel(String title, DefaultTableModel model) {
    final JPanel card = AppTheme.createCardPanel(new BorderLayout(0, 8), 10, 12, 10, 12);

    final JLabel headerLabel = new JLabel(title);
    headerLabel.setFont(headerLabel.getFont().deriveFont(Font.BOLD, 14f));
    headerLabel.setForeground(AppTheme.TEXT_DARK);
    card.add(headerLabel, BorderLayout.NORTH);

    final JTable table = new JTable(model);
    table.setFillsViewportHeight(true);
    table.setRowHeight(26);
    table.setBackground(AppTheme.CARD_BG);
    table.setForeground(AppTheme.TEXT_DARK);
    table.setGridColor(AppTheme.SIDEBAR_BG);
    table.setSelectionBackground(AppTheme.PRIMARY_GOLD);
    table.setSelectionForeground(AppTheme.TEXT_DARK);

    final JTableHeader tableHeader = table.getTableHeader();
    tableHeader.setBackground(AppTheme.SIDEBAR_BG);
    tableHeader.setForeground(AppTheme.TEXT_DARK);
    tableHeader.setFont(tableHeader.getFont().deriveFont(Font.BOLD));

    final JScrollPane scrollPane = new JScrollPane(table);
    AppTheme.styleScrollPane(scrollPane);
    card.add(scrollPane, BorderLayout.CENTER);

    return card;
  }

  // History tables are read-only.
  private static DefaultTableModel createTableModel(String[] columns) {
    return new DefaultTableModel(columns, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }
    };
  }

  // An empty date field means no date limit.
  private LocalDate parseDate(String text) {
    if (text.trim().isEmpty()) {
      return null;
    }
    return LocalDate.parse(text.trim());
  }

  /**
   * Reloads history using the current date filter.
   */
  public void refresh() {
    try {
      final LocalDate from = parseDate(fromField.getText());
      final LocalDate to = parseDate(toField.getText());

      controller.execute(from, to);

    } catch (DateTimeParseException exception) {
      errorLabel.setText("Please enter dates in YYYY-MM-DD format.");
    }
  }

  /**
   * Updates both tables when the view model changes.
   */
  @Override
  public void stateChanged() {
    final HistoryState state = viewModel.getState();

    errorLabel.setText(
            state.getErrorMessage().isEmpty()
                    ? " " : state.getErrorMessage()
    );

    historyTableModel.setRowCount(0);

    for (HistoryState.HistoryRow row : state.getHistoryRows()) {
      historyTableModel.addRow(new Object[]{
              row.getDate(),
              row.getItemName(),
              row.getQuantity(),
              row.getEventType()
      });
    }

    wasteTableModel.setRowCount(0);

    for (HistoryState.WasteRow row : state.getWasteRows()) {
      wasteTableModel.addRow(new Object[]{
              row.getFood(),
              row.getTimesPurchased(),
              row.getTimesUsed(),
              row.getTimesDiscarded(),
              row.getWasteRate(),
              row.isFrequentlyWasted() ? "Yes" : "No"
      });
    }
  }
}
