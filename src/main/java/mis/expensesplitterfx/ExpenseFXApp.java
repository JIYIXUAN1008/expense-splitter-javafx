
package mis.expensesplitterfx;

import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.Map;

public class ExpenseFXApp extends Application {

    private TableView<Expense> tableView;
    private ObservableList<Expense> expenseRows;
    private Label summaryContentLabel;

    private TextField itemField;
    private TextField amountField;
    private ComboBox<String> categoryCombo;

    private TextField splitTotalField;
    private TextField splitPeopleField;
    private Label splitResultLabel;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("日常記帳與消費分攤小工具（JavaFX）");

        VBox root = new VBox(14);
        root.setPadding(new Insets(18, 20, 18, 20));
        root.getChildren().add(createHeader());

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        Tab expenseTab = new Tab("  記帳與分類統計  ", createExpenseTabContent());
        Tab splitTab = new Tab("  多人消費平分  ", createSplitTabContent());
        tabPane.getTabs().addAll(expenseTab, splitTab);

        root.getChildren().add(tabPane);

        Scene scene = new Scene(root, 880, 620);
        URL cssUrl = getClass().getResource("style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setScene(scene);
        primaryStage.setMinWidth(780);
        primaryStage.setMinHeight(560);
        primaryStage.show();

        refreshData();
    }

    private VBox createHeader() {
        VBox header = new VBox(4);
        header.getStyleClass().add("header-card");

        Label title = new Label("日常記帳與消費分攤小工具");
        title.getStyleClass().add("app-title");

        Label subtitle = new Label("JavaFX 介面：記錄每日支出、檢視分類總額，並快速計算聚餐分攤金額");
        subtitle.getStyleClass().add("app-subtitle");

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private VBox createExpenseTabContent() {
        VBox container = new VBox(12);
        container.setPadding(new Insets(12, 2, 2, 2));

        VBox formCard = new VBox(10);
        formCard.getStyleClass().add("card");

        Label formTitle = new Label("新增一筆支出");
        formTitle.getStyleClass().add("section-title");

        itemField = new TextField();
        itemField.setPromptText("例如：午餐、珍奶");
        itemField.getStyleClass().add("text-field");
        itemField.setPrefWidth(180);

        amountField = new TextField();
        amountField.setPromptText("整數金額");
        amountField.getStyleClass().add("text-field");
        amountField.setPrefWidth(110);

        categoryCombo = new ComboBox<>(FXCollections.observableArrayList(
                "餐飲", "飲料", "交通", "日用品", "娛樂", "其他"
        ));
        categoryCombo.setValue("餐飲");
        categoryCombo.setEditable(true);
        categoryCombo.getStyleClass().add("combo-box");
        categoryCombo.setPrefWidth(140);

        Button addButton = new Button("＋ 新增支出");
        addButton.getStyleClass().add("btn-primary");
        addButton.setOnAction(e -> handleAddExpense());

        Button refreshButton = new Button("重新整理");
        refreshButton.getStyleClass().add("btn-secondary");
        refreshButton.setOnAction(e -> refreshData());

        VBox itemBox = new VBox(4, createFieldLabel("項目名稱"), itemField);
        VBox amountBox = new VBox(4, createFieldLabel("金額（元）"), amountField);
        VBox catBox = new VBox(4, createFieldLabel("分類"), categoryCombo);
        VBox btnBox = new VBox(4, new Label(" "), new HBox(8, addButton, refreshButton));

        HBox row = new HBox(12, itemBox, amountBox, catBox, btnBox);
        row.setAlignment(Pos.BOTTOM_LEFT);

        formCard.getChildren().addAll(formTitle, row);

        HBox bottomSplit = new HBox(12);
        VBox.setVgrow(bottomSplit, Priority.ALWAYS);

        VBox tableCard = new VBox(8);
        tableCard.getStyleClass().add("card");
        HBox.setHgrow(tableCard, Priority.ALWAYS);

        Label tableTitle = new Label("已記錄明細");
        tableTitle.getStyleClass().add("section-title");

        tableView = new TableView<>();
        VBox.setVgrow(tableView, Priority.ALWAYS);
        expenseRows = FXCollections.observableArrayList();
        tableView.setItems(expenseRows);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Expense, String> itemCol = new TableColumn<>("項目名稱");
        itemCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getItem()));

        TableColumn<Expense, Number> amountCol = new TableColumn<>("金額（元）");
        amountCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getAmount()));

        TableColumn<Expense, String> catCol = new TableColumn<>("分類");
        catCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategory()));

        tableView.getColumns().addAll(itemCol, amountCol, catCol);
        tableCard.getChildren().addAll(tableTitle, tableView);

        VBox summaryCard = new VBox(8);
        summaryCard.getStyleClass().add("card");
        summaryCard.setPrefWidth(270);

        Label summaryTitle = new Label("分類統計總覽");
        summaryTitle.getStyleClass().add("section-title");

        summaryContentLabel = new Label("尚無資料");
        summaryContentLabel.getStyleClass().add("summary-box");
        summaryContentLabel.setMaxWidth(Double.MAX_VALUE);
        summaryContentLabel.setMaxHeight(Double.MAX_VALUE);
        summaryContentLabel.setAlignment(Pos.TOP_LEFT);
        VBox.setVgrow(summaryContentLabel, Priority.ALWAYS);

        summaryCard.getChildren().addAll(summaryTitle, summaryContentLabel);

        bottomSplit.getChildren().addAll(tableCard, summaryCard);
        container.getChildren().addAll(formCard, bottomSplit);
        return container;
    }

    private VBox createSplitTabContent() {
        VBox wrapper = new VBox();
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(20));

        VBox card = new VBox(14);
        card.getStyleClass().add("card");
        card.setMaxWidth(440);

        Label title = new Label("多人聚餐／共同花費平分試算");
        title.getStyleClass().add("section-title");

        splitTotalField = new TextField();
        splitTotalField.setPromptText("例如：1250");
        splitTotalField.getStyleClass().add("text-field");

        splitPeopleField = new TextField();
        splitPeopleField.setPromptText("例如：4");
        splitPeopleField.getStyleClass().add("text-field");

        Button calcButton = new Button("計算每人應付");
        calcButton.getStyleClass().add("btn-primary");
        calcButton.setOnAction(e -> handleCalculateSplit());

        Button clearButton = new Button("清空重算");
        clearButton.getStyleClass().add("btn-secondary");
        clearButton.setOnAction(e -> {
            splitTotalField.clear();
            splitPeopleField.clear();
            splitResultLabel.setText("請輸入總金額與人數後點擊計算");
        });

        splitResultLabel = new Label("請輸入總金額與人數後點擊計算");
        splitResultLabel.getStyleClass().add("result-banner");
        splitResultLabel.setMaxWidth(Double.MAX_VALUE);
        splitResultLabel.setWrapText(true);

        card.getChildren().addAll(
                title,
                createFieldLabel("總金額（整數元）"),
                splitTotalField,
                createFieldLabel("分攤人數（整數）"),
                splitPeopleField,
                new HBox(10, calcButton, clearButton),
                splitResultLabel
        );

        wrapper.getChildren().add(card);
        return wrapper;
    }

    private Label createFieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.getStyleClass().add("field-label");
        return lbl;
    }

    private void handleAddExpense() {
        String item = itemField.getText().trim().replace(",", " ");
        String rawAmount = amountField.getText().trim();
        String category = (categoryCombo.getEditor().getText() == null)
                ? "其他"
                : categoryCombo.getEditor().getText().trim().replace(",", " ");

        if (item.isEmpty()) {
            showAlert("請輸入項目名稱。");
            return;
        }
        if (category.isEmpty()) {
            category = "其他";
        }

        int amount;
        try {
            amount = Integer.parseInt(rawAmount);
            if (amount <= 0) {
                showAlert("金額必須大於 0。");
                return;
            }
        } catch (NumberFormatException ex) {
            showAlert("金額請輸入有效的整數。");
            return;
        }

        Storage.saveExpense(new Expense(item, amount, category));
        itemField.clear();
        amountField.clear();
        itemField.requestFocus();
        refreshData();
    }

    private void handleCalculateSplit() {
        try {
            int total = Integer.parseInt(splitTotalField.getText().trim());
            int people = Integer.parseInt(splitPeopleField.getText().trim());

            if (total < 0) {
                showAlert("總金額不能為負數。");
                return;
            }

            int[] result = Calculator.splitEvenly(total, people);
            String msg = "每人應付：" + result[0] + " 元";
            if (result[1] > 0) {
                msg += "（另剩餘 " + result[1] + " 元可自行協調）";
            } else {
                msg += "（剛好整除，無餘額）";
            }
            splitResultLabel.setText(msg);

        } catch (NumberFormatException ex) {
            showAlert("總金額與人數都請輸入整數。");
        } catch (IllegalArgumentException ex) {
            showAlert(ex.getMessage());
        }
    }

    private void refreshData() {
        List<Expense> records = Storage.loadExpenses();
        expenseRows.setAll(records);

        Map<String, Integer> totals = Calculator.summarizeByCategory(records);
        int grandTotal = 0;
        for (Expense e : records) {
            grandTotal += e.getAmount();
        }

        StringBuilder sb = new StringBuilder();
        if (totals.isEmpty()) {
            sb.append("目前尚無記帳紀錄。\n\n請在上方輸入第一筆支出。");
        } else {
            for (Map.Entry<String, Integer> entry : totals.entrySet()) {
                sb.append("• ").append(entry.getKey())
                  .append("：").append(entry.getValue()).append(" 元\n");
            }
            sb.append("\n----------------\n");
            sb.append("累計總支出：").append(grandTotal).append(" 元");
        }
        summaryContentLabel.setText(sb.toString());
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("JavaFX 提示");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}