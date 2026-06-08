public class Transition {
    private final State nextState;
    private final Action action;
    private final int stepCost;

    public Transition(State nextState, Action action, int stepCost) {
        this.nextState = nextState;
        this.action = action;
        this.stepCost = stepCost;
    }

    public State getNextState() { return nextState; }
    public Action getAction() { return action; }
    public int getStepCost() { return stepCost; }
}
