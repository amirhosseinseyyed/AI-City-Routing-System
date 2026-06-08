public enum Action {
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1),
    STAY(0, 0);

    public final int dx;
    public final int dy;

    Action(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }
}
