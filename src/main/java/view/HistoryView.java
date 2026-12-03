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
import java.awt.BorderLayout;
import java.awt.Color;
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

    setLayout(new BorderLayout(10, 10));
    setBorder(BorderFactory.createEmptyBorder(
            15, 15, 15, 15
    ));

    viewModel.addListener(this);

    JPanel topPanel = new JPanel(new BorderLayout());

    JLabel title = new JLabel("History & Waste Tracking");
    title.setFont(title.getFont().deriveFont(
            Font.BOLD, 22f
    ));

    topPanel.add(title, BorderLayout.NORTH);
    topPanel.add(createFilterPanel(), BorderLayout.CENTER);

    errorLabel.setForeground(Color.RED);
    topPanel.add(errorLabel, BorderLayout.SOUTH);

    add(topPanel, BorderLayout.NORTH);

    JPanel tables = new JPanel(new GridLayout(2, 1, 0, 15));

    tables.add(createTablePanel(
            "History Log", historyTableModel
    ));

    tables.add(createTablePanel(
            "Waste Statistics - All Time", wasteTableModel
    ));

    add(tables, BorderLayout.CENTER);

    stateChanged();
  }

  private JPanel createFilterPanel() {

    JPanel panel = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
    );

    JButton filterButton = new JButton("Apply Filter");
    JButton showAllButton = new JButton("Show All");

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

  private JPanel createTablePanel(
          String title, DefaultTableModel model) {

    JPanel panel = new JPanel(new BorderLayout());

    panel.setBorder(
            BorderFactory.createTitledBorder(title)
    );

    JTable table = new JTable(model);

    table.setFillsViewportHeight(true);
    table.setRowHeight(24);

    panel.add(new JScrollPane(table), BorderLayout.CENTER);

    return panel;
  }

  // History tables are read-only.
  private static DefaultTableModel createTableModel(
          String[] columns) {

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
      LocalDate from = parseDate(fromField.getText());
      LocalDate to = parseDate(toField.getText());

      controller.execute(from, to);

    } catch (DateTimeParseException exception) {

      errorLabel.setText(
              "Please enter dates in YYYY-MM-DD format."
      );
    }
  }

  /**
   * Updates both tables when the view model changes.
   */
  @Override
  public void stateChanged() {

    HistoryState state = viewModel.getState();

    errorLabel.setText(
            state.getErrorMessage().isEmpty()
                    ? " " : state.getErrorMessage()
    );

    historyTableModel.setRowCount(0);

    for (HistoryState.HistoryRow row
            : state.getHistoryRows()) {

      historyTableModel.addRow(new Object[]{
              row.getDate(),
              row.getItemName(),
              row.getQuantity(),
              row.getEventType()
      });
    }

    wasteTableModel.setRowCount(0);

    for (HistoryState.WasteRow row
            : state.getWasteRows()) {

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
