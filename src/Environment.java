import java.util.*;

public class Environment {

    private boolean phase4RulesEnabled = false;

    public void setPhase4RulesEnabled(boolean e) {
        phase4RulesEnabled = e;
    }

    public boolean isPhase4RulesEnabled() {
        return phase4RulesEnabled;
    }

    public List<Transition> getSuccessors(State curr, MapParser map) {

        List<Transition> transitions = new ArrayList<>();

        int x = curr.getX();
        int y = curr.getY();
        int t = curr.getTime();

        String currBridge = curr.getActiveBridge();

        // آیا در کل نقشه Z وجود دارد؟
        boolean hasZ = false;

        String[][] grid = map.getGrid();

        for (int i = 0; i < map.getRows(); i++) {
            for (int j = 0; j < map.getCols(); j++) {

                if ("Z".equals(grid[i][j])) {
                    hasZ = true;
                    break;
                }
            }

            if (hasZ) break;
        }

        for (Action action : Action.values()) {

            // فقط وقتی Z در نقشه وجود دارد اجازه STAY بده
            if (action == Action.STAY && !hasZ) {
                continue;
            }

            int nx = x + action.dx;
            int ny = y + action.dy;

            if (!inBounds(nx, ny, map))
                continue;

            String nextCell = map.getGrid()[nx][ny];

            if (nextCell.equals("X"))
                continue;

            // STAY
            if (action == Action.STAY) {

                State ns =
                        new State(
                                nx,
                                ny,
                                t + 1,
                                null,
                                currBridge
                        );

                transitions.add(
                        new Transition(
                                ns,
                                action,
                                1
                        )
                );

                continue;
            }

            int cost;
            String newBridge = null;

            if (phase4RulesEnabled) {

                cost = costPhase4(
                        nextCell,
                        currBridge
                );

                if (nextCell.startsWith("B")) {
                    newBridge = nextCell;
                }

            } else {

                cost = costPhase123(
                        nextCell,
                        t
                );
            }

            if (cost < 0)
                continue;

            State ns =
                    new State(
                            nx,
                            ny,
                            t + cost,
                            null,
                            newBridge
                    );

            transitions.add(
                    new Transition(
                            ns,
                            action,
                            cost
                    )
            );
        }

        return transitions;
    }

    // فازهای 1،2،3
    private int costPhase123(String cell, int time) {

        if (cell.equals("S") || cell.startsWith("G"))
            return 1;

        if (cell.equals("Z"))
            return (time % 30 < 15) ? 1 : 15;

        if (cell.startsWith("B")) {

            try {
                return Integer.parseInt(cell.substring(1));
            } catch (NumberFormatException e) {
                return 1;
            }
        }

        try {
            return Integer.parseInt(cell);
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    // فاز 4
    private int costPhase4(
            String cell,
            String currBridge) {

        if (cell.equals("S") || cell.startsWith("G"))
            return 1;

        if (cell.startsWith("B")) {

            if (cell.equals(currBridge))
                return 0;

            try {
                return Integer.parseInt(cell.substring(1));
            } catch (NumberFormatException e) {
                return 1;
            }
        }

        try {
            return Integer.parseInt(cell);
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private boolean inBounds(
            int x,
            int y,
            MapParser map) {

        return x >= 0
                && x < map.getRows()
                && y >= 0
                && y < map.getCols();
    }
}