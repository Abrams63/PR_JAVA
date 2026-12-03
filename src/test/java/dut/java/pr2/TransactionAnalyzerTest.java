package dut.java.pr2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

class TransactionAnalyzerTest {
    @Test
    public void testCalculateTotalBalance() {
        Transaction transaction1 = new Transaction("01-01-2023", 100.0, "Дохід");
        Transaction transaction2 = new Transaction("02-01-2023", -50.0, "Витрата");
        Transaction transaction3 = new Transaction("03-01-2023", 150.0, "Дохід");
        List<Transaction> transactions = Arrays.asList(transaction1, transaction2, transaction3);

        double result = TransactionAnalyzer.calculateTotalBalance(transactions);

        Assertions.assertEquals(200.0, result, "Розрахунок загального балансу неправильний");
    }

    @Test
    public void testCountTransactionsByMonth() {
        Transaction transaction1 = new Transaction("01-02-2023", 50.0, "Дохід");
        Transaction transaction2 = new Transaction("15-02-2023", -20.0, "Витрата");
        Transaction transaction3 = new Transaction("05-03-2023", 100.0, "Дохід");
        List<Transaction> transactions = Arrays.asList(transaction1, transaction2, transaction3);

        int countFeb = TransactionAnalyzer.countTransactionsByMonth(transactions, "02-2023");
        int countMar = TransactionAnalyzer.countTransactionsByMonth(transactions, "03-2023");

        Assertions.assertEquals(2, countFeb, "Кількість транзакцій за лютий неправильна");
        Assertions.assertEquals(1, countMar, "Кількість транзакцій за березень неправильна");
    }

    @Test
    public void testFindTopExpenses() {
        List<Transaction> transactions = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            transactions.add(new Transaction("01-01-2024", -10.0 * i, "Витрата " + i));
        }
        transactions.add(new Transaction("02-01-2024", 5000.0, "Зарплата"));
        transactions.add(new Transaction("03-01-2024", 300.0, "Премія"));

        List<Transaction> top = TransactionAnalyzer.findTopExpenses(transactions);

        Assertions.assertEquals(10, top.size(), "Має бути рівно 10 витрат");
        Assertions.assertEquals(-120.0, top.get(0).getAmount(), "Перша — найбільша витрата");
        Assertions.assertEquals(-30.0, top.get(9).getAmount(), "Десята — -30");
        Assertions.assertTrue(top.stream().allMatch(t -> t.getAmount() < 0), "Доходів у списку бути не повинно");
    }

    @Test
    public void testFindTopExpensesWhenFewerThanTen() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("01-01-2024", -5.0, "A"),
                new Transaction("01-01-2024", 100.0, "Дохід"));

        Assertions.assertEquals(1, TransactionAnalyzer.findTopExpenses(transactions).size());
    }

    @Test
    public void testLargestAndSmallestExpenseInPeriod() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("05-12-2023", -7850.0, "Сільпо"),
                new Transaction("18-12-2023", -600.0, "Кав'ярня"),
                new Transaction("10-12-2023", 80000.0, "Зарплата"),
                new Transaction("05-01-2024", -9999.0, "Поза періодом"));

        Assertions.assertEquals(-7850.0, TransactionAnalyzer
                .findLargestExpense(transactions, "01-12-2023", "31-12-2023").orElseThrow().getAmount());
        Assertions.assertEquals(-600.0, TransactionAnalyzer
                .findSmallestExpense(transactions, "01-12-2023", "31-12-2023").orElseThrow().getAmount());
        Assertions.assertTrue(TransactionAnalyzer
                .findLargestExpense(transactions, "01-03-2024", "31-03-2024").isEmpty());
    }

    @Test
    public void testExpensesByCategoryAndMonth() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("05-12-2023", -100.0, "Сільпо"),
                new Transaction("05-01-2024", -300.0, "Сільпо"),
                new Transaction("07-01-2024", -50.0, "Аптека"),
                new Transaction("10-01-2024", 1000.0, "Зарплата"));

        Map<String, Double> byCategory = TransactionAnalyzer.expensesByCategory(transactions);
        Assertions.assertEquals(400.0, byCategory.get("Сільпо"));
        Assertions.assertEquals(50.0, byCategory.get("Аптека"));
        Assertions.assertFalse(byCategory.containsKey("Зарплата"));

        Map<String, Double> byMonth = TransactionAnalyzer.expensesByMonth(transactions);
        Assertions.assertEquals(List.of("12-2023", "01-2024"), new ArrayList<>(byMonth.keySet()));
        Assertions.assertEquals(350.0, byMonth.get("01-2024"));
    }

    @Test
    public void testUtilityClassesAreAbstract() {
        for (Class<?> c : List.of(TransactionCSVReader.class, TransactionAnalyzer.class,
                TransactionReportGenerator.class)) {
            Assertions.assertTrue(Modifier.isAbstract(c.getModifiers()), c.getSimpleName() + " має бути abstract");
        }
    }
}
