import java.util.List;

public class DistanceMatrixBuilder {

    public DistanceMatrixBuilder(Environment env,
                                 MapParser map,
                                 BaseSearch searchAlgorithm) {
        // برای سازگاری با کدهای قبلی
    }

    public int[][] buildMatrix(List<State> points) {

        int n = points.size();
        int[][] distanceMatrix = new int[n][n];

        for (int i = 0; i < n; i++) {

            State from = points.get(i);

            for (int j = 0; j < n; j++) {

                State to = points.get(j);

                if (i == j) {
                    distanceMatrix[i][j] = 0;
                    continue;
                }

                int manhattan =
                        Math.abs(from.getX() - to.getX())
                                + Math.abs(from.getY() - to.getY());

                distanceMatrix[i][j] = manhattan;
            }
        }

        return distanceMatrix;
    }
}