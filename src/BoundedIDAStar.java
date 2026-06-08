import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

public class BoundedIDAStar {

    private final int MAX_BOUND = 100000;
    private int expandedNodes = 0;

    private static class IDAResult {
        final Integer newBound; // null یعنی هدف پیدا شد
        final Node goalNode;    // null یعنی هدف پیدا نشد

        IDAResult(Integer newBound, Node goalNode) {
            this.newBound = newBound;
            this.goalNode = goalNode;
        }
    }

    /**
     * هیوریستیک فاز ۴: فاصله منهتن
     * admissible است چون حداقل هزینه هر حرکت ۰ است (روی پل)
     * و ما h(n) = 0 می‌توانیم داشته باشیم — در نتیجه همیشه admissible
     */
    private int calculateHeuristic(State current, State goal) {
        return Math.abs(current.getX() - goal.getX()) +
                Math.abs(current.getY() - goal.getY());
    }

    public Node search(MapParser map, Environment env, String startLabel, String goalLabel) {
        expandedNodes = 0;

        State startState = map.getSpecialPoint(startLabel);
        State goalState  = map.getSpecialPoint(goalLabel);

        if (startState == null || goalState == null) return null;

        // در فاز ۴ State شروع بدون پل فعال است
        State cleanStart = new State(startState.getX(), startState.getY(), 0);

        int initialH  = calculateHeuristic(cleanStart, goalState);
        Node startNode = new Node(cleanStart, null, null, 0, initialH);

        int bound = startNode.getFCost();

        while (bound <= MAX_BOUND) {
            HashSet<State> currentPath = new HashSet<>();
            IDAResult result = dfs(startNode, bound, goalState, env, map, currentPath);

            if (result.goalNode != null) {
                return result.goalNode;
            }

            if (result.newBound == null || result.newBound == Integer.MAX_VALUE) {
                return null; // مسیری وجود ندارد
            }

            bound = result.newBound;
        }

        return null; // از محدوده MAX_BOUND خارج شدیم
    }

    private IDAResult dfs(Node node, int bound, State goalState,
                          Environment env, MapParser map,
                          HashSet<State> currentPath) {
        int fCost = node.getFCost();
        State currentState = node.getState();

        // اگر f(n) از آستانه بیشتر شد، برگرد و آستانه جدید پیشنهاد بده
        if (fCost > bound) {
            return new IDAResult(fCost, null);
        }

        // بررسی رسیدن به هدف
        if (currentState.getX() == goalState.getX() &&
                currentState.getY() == goalState.getY()) {
            return new IDAResult(null, node);
        }

        int minBound = Integer.MAX_VALUE;
        currentPath.add(currentState);
        expandedNodes++;

        List<Transition> transitions = env.getSuccessors(currentState, map);

        for (Transition t : transitions) {
            State nextState = t.getNextState();

            // جلوگیری از حلقه در مسیر جاری
            // در فاز ۴، State شامل وضعیت پل است پس مقایسه درست است
            if (currentPath.contains(nextState)) continue;

            int newG = node.getPathCost() + t.getStepCost();
            int h    = calculateHeuristic(nextState, goalState);
            Node child = new Node(nextState, node, t.getAction(), newG, h);

            IDAResult result = dfs(child, bound, goalState, env, map, currentPath);

            if (result.goalNode != null) {
                return result; // هدف پیدا شد — backtrack سریع
            }

            if (result.newBound != null && result.newBound < minBound) {
                minBound = result.newBound;
            }
        }

        currentPath.remove(currentState);
        return new IDAResult(minBound, null);
    }

    public int getExpandedNodes() {
        return expandedNodes;
    }

    /**
     * بازسازی مسیر از گره هدف به گره شروع
     */
    public static List<Action> reconstructPath(Node goalNode) {
        List<Action> actions = new ArrayList<>();
        Node current = goalNode;
        while (current.getParent() != null) {
            actions.add(current.getAction());
            current = current.getParent();
        }
        Collections.reverse(actions);
        return actions;
    }
}