package dut.java.pr5;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        TestAutomaton automaton = new TestAutomaton();
        NaiveTestAutomaton naive = new NaiveTestAutomaton();

        System.out.println("Приклади (рядок -> виправлений автомат | наївний):");
        for (String s : new String[]{"abcTESTabc", "abcTES", "TTEST", "TETEST", "test"}) {
            System.out.printf("  %-12s -> %s | %s%n", "\"" + s + "\"", automaton.run(s), naive.run(s));
        }

        System.out.println("\nВведіть рядок (порожній рядок — вихід):");
        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.isEmpty()) {
                break;
            }
            System.out.println("-> " + automaton.run(line));
        }
    }
}
