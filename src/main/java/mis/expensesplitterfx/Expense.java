
package mis.expensesplitterfx;
public class Expense {
    private String item;
    private int amount;
    private String category;

    public Expense(String item, int amount, String category) {
        this.item = item;
        this.amount = amount;
        this.category = category;
    }

    public String getItem() {
        return item;
    }

    public int getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }
}