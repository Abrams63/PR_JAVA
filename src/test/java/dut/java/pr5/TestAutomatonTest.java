package dut.java.pr5;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TestAutomatonTest {
    private final TestAutomaton automaton = new TestAutomaton();

    @Nested
    @DisplayName("1. Функціональні кейси")
    class Functional {
        @ParameterizedTest(name = "\"{0}\" -> {1}")
        @CsvSource(delimiter = '|', textBlock = """
                abcTESTabc    | F
                abcTES        | 3
                ''            | 0
                abc           | 0
                12345 !?      | 0
                T             | 1
                TE            | 2
                TES           | 3
                TEST          | F
                TESTabc       | F
                abcTEST       | F
                abTESTcd      | F
                TESTxyz       | F
                TESTTES       | F
                TESTTESTTEST  | F
                xT            | 1
                xyzTE         | 2
                TEx           | 0
                TESx          | 0
                TExST         | 1
                TES T         | 1
                test          | 0
                Test          | 0
                TEsT          | 1
                tEST          | 1
                """)
        void recognizesWord(String input, String expected) {
            assertEquals(State.fromLabel(expected), automaton.run(input));
        }

        @Test
        void cyrillicTIsNotLatinT() {
            assertEquals(State.S1, automaton.run("ТEST"));
        }

        @Test
        void nullIsRejected() {
            assertThrows(IllegalArgumentException.class, () -> automaton.run(null));
        }
    }

    @Nested
    @DisplayName("Таблиця переходів (кожна клітинка)")
    class Transitions {
        @ParameterizedTest(name = "{0} --''{1}''--> {2}")
        @CsvSource({
                "0, T, 1", "0, E, 0", "0, S, 0", "0, x, 0",
                "1, T, 1", "1, E, 2", "1, S, 0", "1, x, 0",
                "2, T, 1", "2, E, 0", "2, S, 3", "2, x, 0",
                "3, T, F", "3, E, 0", "3, S, 0", "3, x, 0",
                "F, T, F", "F, E, F", "F, S, F", "F, x, F",
        })
        void transition(String from, char symbol, String to) {
            assertEquals(State.fromLabel(to), automaton.next(State.fromLabel(from), symbol));
        }
    }

    @Nested
    @DisplayName("3*. Рядки, на яких наївний автомат не доходить до F")
    class StarTask {
        private final NaiveTestAutomaton naive = new NaiveTestAutomaton();

        @ParameterizedTest(name = "\"{0}\" -> F")
        @ValueSource(strings = {
                "TTEST",
                "TTTTEST",
                "TETEST",
                "abcTTESTabc",
                "xTETESTx",
                "TTTEST",
                "TETETEST",
                "TETTEST",
                "TESTTEST",
        })
        void fixedAutomatonFindsWord(String input) {
            assertEquals(State.F, automaton.run(input));
        }

        @ParameterizedTest(name = "наївний на \"{0}\" не дає F")
        @ValueSource(strings = {"TTEST", "TTTTEST", "TETEST", "abcTTESTabc", "xTETESTx"})
        void naiveAutomatonMissesWord(String input) {
            assertNotEquals(State.F, naive.run(input));
        }

        @ParameterizedTest(name = "\"{0}\" -> {1}")
        @CsvSource({
                "TT,   1",
                "TTE,  2",
                "TTES, 3",
                "TET,  1",
                "TETE, 2",
                "TETES, 3",
        })
        void partialStatesAfterRepeatedT(String input, String expected) {
            assertEquals(State.fromLabel(expected), automaton.run(input));
        }
    }

    @Nested
    @DisplayName("Повний перебір: автомат = String.contains")
    class Exhaustive {
        @ParameterizedTest(name = "усі рядки довжини {0}")
        @ValueSource(ints = {0, 1, 2, 3, 4, 5, 6, 7, 8})
        void matchesReferenceForAllStrings(int length) {
            char[] alphabet = {'T', 'E', 'S', 'x'};
            int total = (int) Math.pow(alphabet.length, length);
            char[] chars = new char[length];
            for (int n = 0; n < total; n++) {
                int k = n;
                for (int i = 0; i < length; i++) {
                    chars[i] = alphabet[k % alphabet.length];
                    k /= alphabet.length;
                }
                String s = new String(chars);
                assertEquals(expectedState(s), automaton.run(s), () -> "Рядок \"" + s + "\"");
            }
        }

        private State expectedState(String s) {
            if (s.contains("TEST")) {
                return State.F;
            }
            for (int len = 3; len > 0; len--) {
                if (s.endsWith("TEST".substring(0, len))) {
                    return State.values()[len];
                }
            }
            return State.S0;
        }
    }
}
