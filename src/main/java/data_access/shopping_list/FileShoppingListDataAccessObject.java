package data_access.shopping_list;

import entity.Quantity;
import entity.ShoppingList;
import entity.ShoppingListEntry;
import entity.Unit;
import use_case.shopping_list.ShoppingListDataAccessInterface;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class FileShoppingListDataAccessObject
        implements ShoppingListDataAccessInterface {
    private static final List<String> HEADER = List.of(
            "listName", "itemName", "amount", "unit", "purchased");

    private final Path csvFile;

    public FileShoppingListDataAccessObject(String csvPath) {
        csvFile = Path.of(csvPath).toAbsolutePath().normalize();
    }

    @Override
    public boolean existsByName(String listName) throws IOException {
        return readLists().containsKey(listName.trim());
    }

    @Override
    public ShoppingList getList(String listName) throws IOException {
        return readLists().get(listName.trim());
    }

    @Override
    public void saveList(ShoppingList shoppingList) throws IOException {
        Map<String, ShoppingList> lists = readLists();
        lists.put(shoppingList.getName(), shoppingList);
        writeLists(lists);
    }

    private Map<String, ShoppingList> readLists() throws IOException {
        Map<String, ShoppingList> lists =
                new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        if (Files.notExists(csvFile)) {
            return lists;
        }

        List<List<String>> rows;

        try (BufferedReader reader =
                     Files.newBufferedReader(csvFile, StandardCharsets.UTF_8)) {
            rows = ShoppingListCsv.read(reader);
        }

        if (rows.isEmpty()) {
            return lists;
        }

        if (!HEADER.equals(rows.get(0))) {
            throw new IOException("Unexpected shopping-list CSV header.");
        }

        for (int index = 1; index < rows.size(); index++) {
            List<String> row = rows.get(index);

            if (row.size() != HEADER.size()) {
                throw new IOException(
                        "Invalid shopping-list CSV record " + (index + 1));
            }

            try {
                ShoppingList list = lists.computeIfAbsent(
                        row.get(0).trim(), ShoppingList::new);

                if (row.get(1).isEmpty()) {
                    if (!row.subList(2, 5).equals(List.of("", "", ""))) {
                        throw new IllegalArgumentException(
                                "Invalid empty-list record.");
                    }
                    continue;
                }

                Quantity quantity = new Quantity(
                        Integer.parseInt(row.get(2)),
                        Unit.valueOf(row.get(3)));

                ShoppingListEntry entry =
                        new ShoppingListEntry(row.get(1), quantity);

                if (row.get(4).equals("true")) {
                    entry.markPurchased();
                } else if (!row.get(4).equals("false")) {
                    throw new IllegalArgumentException(
                            "Invalid purchased value.");
                }

                list.addEntry(entry);
            } catch (IllegalArgumentException exception) {
                throw new IOException(
                        "Invalid shopping-list CSV record " + (index + 1),
                        exception);
            }
        }

        return lists;
    }

    private void writeLists(Map<String, ShoppingList> lists) throws IOException {
        Path parent = csvFile.getParent();
        Files.createDirectories(parent);

        Path temporaryFile =
                Files.createTempFile(parent, "shopping-list-", ".tmp");

        try {
            try (BufferedWriter writer = Files.newBufferedWriter(
                    temporaryFile, StandardCharsets.UTF_8)) {
                ShoppingListCsv.writeRow(writer, HEADER);

                for (ShoppingList list : lists.values()) {
                    if (list.getEntries().isEmpty()) {
                        ShoppingListCsv.writeRow(writer, List.of(
                                list.getName(), "", "", "", ""));
                    } else {
                        for (ShoppingListEntry entry : list.getEntries()) {
                            ShoppingListCsv.writeRow(writer, List.of(
                                    list.getName(),
                                    entry.getItemName(),
                                    Integer.toString(
                                            entry.getQuantity().getAmount()),
                                    entry.getQuantity().getUnit().name(),
                                    Boolean.toString(entry.isPurchased())));
                        }
                    }
                }
            }

            Files.move(
                    temporaryFile,
                    csvFile,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            try {
                Files.deleteIfExists(temporaryFile);
            } catch (IOException ignored) {
                // Cleanup must not hide the result of saving the CSV.
            }
        }
    }
}
