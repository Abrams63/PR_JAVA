package dut.java.pr2;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class TransactionReportGenerator {
    public static void printBalanceReport(double totalBalance) {
        System.out.println("Загальний баланс: " + totalBalance);
    }

    public static void printTransactionsCountByMonth(String monthYear, int count) {
        System.out.println("Кількість транзакцій за " + monthYear + ": " + count);
    }

    public static void printTopExpensesReport(List<Transaction> topExpenses) {
        System.out.println("10 найбільших витрат:");
        for (Transaction expense : topExpenses) {
            System.out.println(expense.getDescription() + ": " + expense.getAmount());
        }
    }

    public static void printExpenseExtremes(String from, String to,
                                            Optional<Transaction> largest, Optional<Transaction> smallest) {
        System.out.println("Витрати за період " + from + " — " + to + ":");
        if (largest.isEmpty() || smallest.isEmpty()) {
            System.out.println("  витрат немає");
            return;
        }
        System.out.println("  найбільша: " + format(largest.get()));
        System.out.println("  найменша:  " + format(smallest.get()));
    }

    public static void printExpensesChart(String title, Map<String, Double> sums, double unit) {
        System.out.println(title + " (* = " + (long) unit + " грн):");
        int width = sums.keySet().stream().mapToInt(String::length).max().orElse(0);
        for (Map.Entry<String, Double> e : sums.entrySet()) {
            int stars = (int) Math.round(e.getValue() / unit);
            if (stars == 0 && e.getValue() > 0) {
                stars = 1;
            }
            System.out.printf("  %-" + width + "s | %s %.0f%n", e.getKey(), "*".repeat(stars), e.getValue());
        }
    }

    private static String format(Transaction t) {
        return t.getDate() + ", " + t.getDescription() + ": " + t.getAmount();
    }
}
