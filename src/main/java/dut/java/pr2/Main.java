package dut.java.pr2;

import dut.java.pr2.source.ResourceDataSource;

import java.util.List;

public class Main {
    private static final String URL = "https://informer.com.ua/dut/java/pr2.csv";
    private static final String LOCAL_COPY = "pr2.csv";

    public static void main(String[] args) {
        List<Transaction> transactions = TransactionCSVReader.readTransactions(URL);
        if (transactions.isEmpty()) {
            System.out.println("Мережа недоступна, читаю локальну копію " + LOCAL_COPY);
            transactions = TransactionCSVReader.readTransactions(new ResourceDataSource(LOCAL_COPY));
        }

        System.out.println("Транзакції:");
        transactions.forEach(System.out::println);
        System.out.println();

        TransactionReportGenerator.printBalanceReport(TransactionAnalyzer.calculateTotalBalance(transactions));
        String monthYear = "01-2024";
        TransactionReportGenerator.printTransactionsCountByMonth(monthYear,
                TransactionAnalyzer.countTransactionsByMonth(transactions, monthYear));
        System.out.println();

        TransactionReportGenerator.printTopExpensesReport(TransactionAnalyzer.findTopExpenses(transactions));
        System.out.println();

        String from = "01-12-2023";
        String to = "31-12-2023";
        TransactionReportGenerator.printExpenseExtremes(from, to,
                TransactionAnalyzer.findLargestExpense(transactions, from, to),
                TransactionAnalyzer.findSmallestExpense(transactions, from, to));
        System.out.println();

        TransactionReportGenerator.printExpensesChart("Витрати по категоріях",
                TransactionAnalyzer.expensesByCategory(transactions), 1000);
        System.out.println();
        TransactionReportGenerator.printExpensesChart("Витрати по місяцях",
                TransactionAnalyzer.expensesByMonth(transactions), 1000);
    }
}
