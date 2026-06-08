import java.util.*;

public class MapParser {
    private String[][] grid;
    private int rows, cols;
    private final Map<String, State> specialPoints;

    public MapParser(String mapData) {
        specialPoints = new HashMap<>();
        parseMap(mapData);
    }

    private void parseMap(String mapData) {
        String[] lines = mapData.trim().split("\n");
        String[] dim = lines[0].trim().split("\\s+");
        rows = Integer.parseInt(dim[0]);
        cols = Integer.parseInt(dim[1]);
        grid = new String[rows][cols];

        for (int i = 0; i < rows; i++) {
            String[] cells = lines[i + 1].trim().split("\\s+");
            for (int j = 0; j < cols; j++) {
                grid[i][j] = cells[j];
                if (cells[j].startsWith("S") || cells[j].startsWith("G")) {
                    specialPoints.put(cells[j], new State(i, j, 0, cells[j]));
                }
            }
        }
    }

    public String[][] getGrid() { return grid; }
    public int getRows() { return rows; }
    public int getCols() { return cols; }

    public State getSpecialPoint(String name) { return specialPoints.get(name); }
    public Map<String, State> getAllSpecialPoints() { return specialPoints; }

    public State getStartNode() {
        if (specialPoints.containsKey("S")) return specialPoints.get("S");
        if (specialPoints.containsKey("S1")) return specialPoints.get("S1");
        return null;
    }

    public State getGoalNode() {
        if (specialPoints.containsKey("G")) return specialPoints.get("G");
        if (specialPoints.containsKey("G1")) return specialPoints.get("G1");
        return null;
    }

    public List<String> getAllStartLabels() {
        List<String> l = new ArrayList<>();
        for (String k : specialPoints.keySet()) if (k.startsWith("S")) l.add(k);
        Collections.sort(l);
        return l;
    }

    public List<String> getAllGoalLabels() {
        List<String> l = new ArrayList<>();
        for (String k : specialPoints.keySet()) if (k.startsWith("G")) l.add(k);
        Collections.sort(l);
        return l;
    }

    public List<State> getAllStarts() {
        List<State> s = new ArrayList<>();
        for (String lbl : getAllStartLabels()) s.add(specialPoints.get(lbl));
        return s;
    }

    public List<State> getAllGoals() {
        List<State> g = new ArrayList<>();
        for (String lbl : getAllGoalLabels()) g.add(specialPoints.get(lbl));
        return g;
    }
}