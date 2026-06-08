import java.util.Objects;

public class State {
    private final int x;
    private final int y;
    private final int time;
    private final String label;
    private final String activeBridge;

    public State(int x, int y, int time, String label, String activeBridge) {
        this.x = x;
        this.y = y;
        this.time = time;
        this.label = label;
        this.activeBridge = activeBridge;
    }

    public State(int x, int y, int time) {
        this(x, y, time, null, null);
    }

    public State(int x, int y, int time, String label) {
        this(x, y, time, label, null);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getTime() { return time; }
    public String getLabel() { return label; }
    public String getActiveBridge() { return activeBridge; }

    public State withBridge(String bridgeId) {
        return new State(x, y, time, label, bridgeId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        State s = (State) o;
        if (activeBridge != null || s.activeBridge != null) {
            return x == s.x && y == s.y &&
                    Objects.equals(activeBridge, s.activeBridge);
        }
        return x == s.x && y == s.y && (time % 30) == (s.time % 30);
    }

    @Override
    public int hashCode() {
        if (activeBridge != null) return Objects.hash(x, y, activeBridge);
        return Objects.hash(x, y, time % 30);
    }

    @Override
    public String toString() {
        if (label != null) return label;
        if (activeBridge != null) return String.format("(%d,%d,bridge=%s)", x, y, activeBridge);
        return String.format("(%d,%d,T=%d)", x, y, time);
    }
}