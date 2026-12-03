package dut.java.pr5;

public class NaiveTestAutomaton {
    public State run(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Вхідний рядок не може бути null");
        }
        State state = State.S0;
        for (char c : input.toCharArray()) {
            state = next(state, c);
        }
        return state;
    }

    State next(State state, char c) {
        switch (state) {
            case S0:
                return c == 'T' ? State.S1 : State.S0;
            case S1:
                return c == 'E' ? State.S2 : State.S0;
            case S2:
                return c == 'S' ? State.S3 : State.S0;
            case S3:
                return c == 'T' ? State.F : State.S0;
            case F:
            default:
                return State.F;
        }
    }
}
