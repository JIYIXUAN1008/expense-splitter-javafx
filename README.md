# 費用拆分器-javafx

## 介面預覽
![JavaFX 介面預覽](image/expense splitter.png)

## 核心功能
- **新增支出**：輸入項目名稱、整數金額與分類，資料會存到本機 `expenses.csv`
- **明細與分類統計**：左側查看支出紀錄，右側彙整各分類總額與累計總支出
- **多人消費平分**：輸入總金額與人數，計算每人應付金額與餘數

## 檔案分工
- `Expense.java`：支出資料類別
- `Storage.java`：CSV 讀寫與 JavaFX 提示視窗
- `Calculator.java`：分類加總與多人平分計算
- `ExpenseFXApp.java`：JavaFX 主介面與互動邏輯
- `style.css`：JavaFX 介面樣式（`src/main/resources/mis/expensesplitterfx/style.css`）
