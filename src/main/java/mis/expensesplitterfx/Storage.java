
package mis.expensesplitterfx;
import javafx.scene.control.Alert;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Storage {
    private static final String FILE_NAME = "expenses.csv";

    public static List<Expense> loadExpenses() {
        List<Expense> records = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return records;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;
            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String item = parts[0].trim();
                    int amount = Integer.parseInt(parts[1].trim());
                    String category = parts[2].trim();
                    records.add(new Expense(item, amount, category));
                }
            }
        } catch (IOException | NumberFormatException e) {
            showFxError("讀取紀錄時發生問題：" + e.getMessage());
        }

        return records;
    }

    public static void saveExpense(Expense expense) {
        File file = new File(FILE_NAME);
        boolean needHeader = !file.exists() || file.length() == 0;

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            if (needHeader) {
                bw.write("item,amount,category");
                bw.newLine();
            }
            bw.write(expense.getItem() + "," + expense.getAmount() + "," + expense.getCategory());
            bw.newLine();
        } catch (IOException e) {
            showFxError("存檔時發生問題：" + e.getMessage());
        }
    }

    private static void showFxError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("JavaFX 檔案提示");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}