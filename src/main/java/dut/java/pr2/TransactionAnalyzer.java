package dut.java.pr2;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class TransactionAnalyzer {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MM-yyyy");

    public static double calculateTotalBalance(List<Transaction> transactions) {
        double balance = 0;
        for (Transaction transaction : transactions) {
            balance += transaction.getAmount();
        }
        return balance;
    }

    public static int countTransactionsByMonth(List<Transaction> transactions, String monthYear) {
        int count = 0;
        for (Transaction transaction : transactions) {
            if (parseDate(transaction.getDate()).format(MONTH_FORMAT).equals(monthYear)) {
                count++;
            }
        }
        return count;
    }

    public static List<Transaction> findTopExpenses(List<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .sorted(Comparator.comparing(Transaction::getAmount))
                .limit(10)
                .collect(Collectors.toList());
    }

    public static Optional<Transaction> findLargestExpense(List<Transaction> transactions, String from, String to) {
        return expensesInPeriod(transactions, from, to).min(Comparator.comparing(Transaction::getAmount));
    }

    public static Optional<Transaction> findSmallestExpense(List<Transaction> transactions, String from, String to) {
        return expensesInPeriod(transactions, from, to).max(Comparator.comparing(Transaction::getAmount));
    }

    public static Map<String, Double> expensesByCategory(List<Transaction> transactions) {
        Map<String, Double> sums = transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .collect(Collectors.groupingBy(Transaction::getDescription,
                        Collectors.summingDouble(t -> -t.getAmount())));
        return sums.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    public static Map<String, Double> expensesByMonth(List<Transaction> transactions) {
        Map<YearMonth, Double> byMonth = new TreeMap<>();
        for (Transaction t : transactions) {
            if (t.getAmount() < 0) {
                byMonth.merge(YearMonth.from(parseDate(t.getDate())), -t.getAmount(), Double::sum);
            }
        }
        Map<String, Double> result = new LinkedHashMap<>();
        byMonth.forEach((month, sum) -> result.put(month.format(MONTH_FORMAT), sum));
        return result;
    }

    private static Stream<Transaction> expensesInPeriod(List<Transaction> transactions, String from, String to) {
        LocalDate start = parseDate(from);
        LocalDate end = parseDate(to);
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .filter(t -> {
                    LocalDate d = parseDate(t.getDate());
                    return !d.isBefore(start) && !d.isAfter(end);
                });
    }

    private static LocalDate parseDate(String date) {
        return LocalDate.parse(date, DATE_FORMAT);
    }
}
