
package mis.expensesplitterfx;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Calculator {

    public static Map<String, Integer> summarizeByCategory(List<Expense> records) {
        Map<String, Integer> totals = new HashMap<>();
        for (Expense r : records) {
            String cat = r.getCategory();
            int current = totals.getOrDefault(cat, 0);
            totals.put(cat, current + r.getAmount());
        }
        return totals;
    }

    public static int[] splitEvenly(int totalAmount, int peopleCount) {
        if (peopleCount <= 0) {
            throw new IllegalArgumentException("人數必須大於 0");
        }
        int each = totalAmount / peopleCount;
        int remainder = totalAmount % peopleCount;
        return new int[] { each, remainder };
    }
}