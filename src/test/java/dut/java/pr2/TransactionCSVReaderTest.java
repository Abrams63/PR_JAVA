package dut.java.pr2;

import dut.java.pr2.source.DataSource;
import dut.java.pr2.source.ResourceDataSource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

class TransactionCSVReaderTest {
    @Test
    public void testReadTransactionsFromFile(@TempDir Path dir) throws IOException {
        Path csv = dir.resolve("test.csv");
        Files.writeString(csv,
                "05-12-2023,-7850,Сільпо\n" +
                "10-12-2023,80000,Зарплата\n" +
                "\n" +
                "18-12-2023,-600,Кав'ярня\n",
                StandardCharsets.UTF_8);

        List<Transaction> transactions = TransactionCSVReader.readTransactions(csv.toString());

        Assertions.assertEquals(3, transactions.size(), "Порожній рядок має бути пропущено");
        Transaction first = transactions.get(0);
        Assertions.assertEquals("05-12-2023", first.getDate());
        Assertions.assertEquals(-7850.0, first.getAmount());
        Assertions.assertEquals("Сільпо", first.getDescription());
        Assertions.assertEquals("Кав'ярня", transactions.get(2).getDescription());
    }

    @Test
    public void testReadBundledResource() {
        List<Transaction> transactions = TransactionCSVReader.readTransactions(new ResourceDataSource("pr2.csv"));

        Assertions.assertEquals(26, transactions.size());
        Assertions.assertEquals(153000.0, TransactionAnalyzer.calculateTotalBalance(transactions));
    }

    @Test
    public void testReadFromCustomDataSource() {
        DataSource inMemory = () -> List.of("01-01-2024,100.5,Дохід", "02-01-2024,-20,Кава");

        List<Transaction> transactions = TransactionCSVReader.readTransactions(inMemory);

        Assertions.assertEquals(2, transactions.size());
        Assertions.assertEquals(100.5, transactions.get(0).getAmount());
    }

    @Test
    public void testInvalidLinesAreSkipped() {
        List<Transaction> transactions = TransactionCSVReader.parse(List.of(
                "01-01-2024,abc,Помилка",
                "без ком",
                "02-01-2024,-20,Кава"));

        Assertions.assertEquals(1, transactions.size());
        Assertions.assertEquals("Кава", transactions.get(0).getDescription());
    }

    @Test
    public void testMissingFileReturnsEmptyList() {
        Assertions.assertTrue(TransactionCSVReader.readTransactions("немає-такого-файлу.csv").isEmpty());
    }
}
