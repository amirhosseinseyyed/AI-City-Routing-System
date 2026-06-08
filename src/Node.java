public class Node implements Comparable<Node> {
    private final State state;
    private final Node parent;
    private final Action action;
    private final int pathCost;
    private final int heuristicCost;

    public Node(State state, Node parent, Action action, int pathCost, int heuristicCost) {
        this.state = state;
        this.parent = parent;
        this.action = action;
        this.pathCost = pathCost;
        this.heuristicCost = heuristicCost;
    }

    public State getState() { return state; }
    public Node getParent() { return parent; }
    public Action getAction() { return action; }
    public int getPathCost() { return pathCost; }
    public int getHeuristicCost() { return heuristicCost; }

    public int getFCost() { return pathCost + heuristicCost; }

    @Override
    public int compareTo(Node other) {
        return Integer.compare(this.getFCost(), other.getFCost());
    }
}