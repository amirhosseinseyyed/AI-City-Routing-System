public class AStarSearch extends BaseSearch {
    /**
     * A*: هیوریستیک فاصله منهتن
     * این هیوریستیک Admissible است چون:
     *   - حداقل هزینه هر خانه = ۱
     *   - فاصله منهتن ≤ هزینه واقعی همیشه
     * و Consistent (Monotone) است چون:
     *   h(n) ≤ cost(n, n') + h(n')  برای هر حرکت مجاز
     */
    @Override
    protected int calculateHeuristic(State current, State goal) {
        return Math.abs(current.getX() - goal.getX()) +
                Math.abs(current.getY() - goal.getY());
    }
}
