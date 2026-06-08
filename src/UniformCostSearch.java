public class UniformCostSearch extends BaseSearch {
    /**
     * UCS: h(n) = 0 همیشه
     * یعنی f(n) = g(n) و صرفاً بر اساس هزینه مسیر طی شده انتخاب می‌شود
     */
    @Override
    protected int calculateHeuristic(State current, State goal) {
        return 0;
    }
}