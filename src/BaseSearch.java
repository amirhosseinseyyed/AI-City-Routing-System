import java.util.*;

public abstract class BaseSearch {

    private int expandedNodes = 0;

    protected abstract int calculateHeuristic(State current, State goal);

    public Node search(MapParser map,
                       Environment env,
                       String startLabel,
                       String goalLabel) {

        expandedNodes = 0;

        State start = map.getSpecialPoint(startLabel);
        State goal  = map.getSpecialPoint(goalLabel);

        if (start == null || goal == null)
            return null;

        PriorityQueue<Node> frontier = new PriorityQueue<>();

        HashSet<State> explored = new HashSet<>();
        HashSet<State> frontierStates = new HashSet<>();

        Node startNode =
                new Node(
                        start,
                        null,
                        null,
                        0,
                        calculateHeuristic(start, goal)
                );

        frontier.add(startNode);
        frontierStates.add(start);

        while (!frontier.isEmpty()) {

            Node current = frontier.poll();
            State currentState = current.getState();

            frontierStates.remove(currentState);

            // Goal را هم Expanded حساب کن
            if (currentState.getX() == goal.getX()
                    && currentState.getY() == goal.getY()) {

                expandedNodes++;

                return current;
            }

            if (explored.contains(currentState))
                continue;

            explored.add(currentState);
            expandedNodes++;

            for (Transition transition :
                    env.getSuccessors(currentState, map)) {

                State nextState = transition.getNextState();

                if (explored.contains(nextState))
                    continue;

                if (frontierStates.contains(nextState))
                    continue;

                int g =
                        current.getPathCost()
                                + transition.getStepCost();

                int h =
                        calculateHeuristic(nextState, goal);

                Node child =
                        new Node(
                                nextState,
                                current,
                                transition.getAction(),
                                g,
                                h
                        );

                frontier.add(child);
                frontierStates.add(nextState);
            }
        }

        return null;
    }

    public int getExpandedNodes() {
        return expandedNodes;
    }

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