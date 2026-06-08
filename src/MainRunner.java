import java.util.ArrayList;
import java.util.List;

public class MainRunner {

    public static void main(String[] args) {

        // فاز 1 و 2
        String mapData1 =
                "3 3\n" +
                        "S 1 1\n" +
                        "9 8 1\n" +
                        "9 9 G";

        String mapData2 =
                "2 4\n" +
                        "S Z 9 9\n" +
                        "9 Z Z G";

        // فاز 3 (مطابق صورت پروژه)
        String mapData3 =
                "4 4\n" +
                        "S1 1 1 G1\n" +
                        "1 1 1 1\n" +
                        "S2 1 G2 1\n" +
                        "1 1 1 1";

        // فاز 4
        String mapData4 =
                "3 4\n" +
                        "S 9 9 9\n" +
                        "B4 B4 B4 1\n" +
                        "9 9 9 G";

        System.out.println("=== شروع اجرای فازهای پروژه ===\n");

        runScenario1_UCS(mapData1);
        runScenario2_AStar(mapData2);
        runScenario3_GeneticAlgorithm(mapData3);
        runScenario4_IDAStar(mapData4);
    }

    // ----------------------------------------------------
    // فاز 1
    // ----------------------------------------------------
    private static void runScenario1_UCS(String mapData) {

        System.out.println("--- فاز اول: Uniform Cost Search (UCS) ---");

        MapParser parsedMap = new MapParser(mapData);
        Environment env = new Environment();

        UniformCostSearch ucs = new UniformCostSearch();

        Node solution =
                ucs.search(parsedMap, env, "S", "G");

        printSolution(solution, ucs.getExpandedNodes());
    }

    // ----------------------------------------------------
    // فاز 2
    // ----------------------------------------------------
    private static void runScenario2_AStar(String mapData) {

        System.out.println("--- فاز دوم: A* Search ---");

        MapParser parsedMap = new MapParser(mapData);
        Environment env = new Environment();

        AStarSearch aStar = new AStarSearch();

        Node solution =
                aStar.search(parsedMap, env, "S", "G");

        printSolution(solution, aStar.getExpandedNodes());
    }

    // ----------------------------------------------------
    // فاز 3
    // ----------------------------------------------------
    private static void runScenario3_GeneticAlgorithm(String mapData) {

        System.out.println("--- فاز سوم: Genetic Algorithm ---");

        MapParser parsedMap = new MapParser(mapData);

        Environment env = new Environment();

        BaseSearch searchAlgorithm = new AStarSearch();

        List<State> agents = parsedMap.getAllStarts();
        List<State> goals = parsedMap.getAllGoals();

        int numberOfVehicles = agents.size();
        int numberOfTargets = goals.size();

        if (numberOfVehicles == 0 || numberOfTargets == 0) {
            System.out.println("عامل یا هدفی پیدا نشد.\n");
            return;
        }

        List<State> allPoints = new ArrayList<>();

        allPoints.addAll(agents);
        allPoints.addAll(goals);

        DistanceMatrixBuilder builder =
                new DistanceMatrixBuilder(
                        env,
                        parsedMap,
                        searchAlgorithm
                );

        int[][] distanceMatrix =
                builder.buildMatrix(allPoints);

        GeneticAlgorithm ga =
                new GeneticAlgorithm(
                        100,
                        500,
                        0.15,
                        numberOfTargets,
                        numberOfVehicles,
                        distanceMatrix
                );

        Chromosome bestSolution = ga.run();

        if (bestSolution != null) {

            printGeneticSolution(
                    bestSolution,
                    agents,
                    goals,
                    numberOfVehicles
            );

        } else {

            System.out.println(
                    "الگوریتم ژنتیک جوابی پیدا نکرد."
            );
        }

        System.out.println();
    }

    // ----------------------------------------------------
    // فاز 4
    // ----------------------------------------------------
    private static void runScenario4_IDAStar(String mapData) {

        System.out.println("--- فاز چهارم: IDA* Search (Bridge Rules) ---");

        MapParser parsedMap = new MapParser(mapData);

        Environment env = new Environment();

        env.setPhase4RulesEnabled(true);

        BoundedIDAStar idaStar =
                new BoundedIDAStar();

        Node solution =
                idaStar.search(
                        parsedMap,
                        env,
                        "S",
                        "G"
                );

        printSolution(
                solution,
                idaStar.getExpandedNodes()
        );
    }

    // ----------------------------------------------------
    // چاپ خروجی فازهای 1 و 2 و 4
    // ----------------------------------------------------
    private static void printSolution(
            Node solution,
            int expandedNodes) {

        if (solution != null) {

            List<Action> actions =
                    BaseSearch.reconstructPath(solution);

            System.out.println(
                    "Cost: "
                            + solution.getPathCost()
                            + " min"
            );

            System.out.print("Actions: [");

            for (int i = 0; i < actions.size(); i++) {

                System.out.print(
                        "'" + actions.get(i).name() + "'"
                );

                if (i < actions.size() - 1)
                    System.out.print(", ");
            }

            System.out.println("]");

            System.out.println(
                    "Expanded nodes: "
                            + expandedNodes
            );

        } else {

            System.out.println("مسیری یافت نشد.");
        }

        System.out.println();
    }

    // ----------------------------------------------------
    // چاپ خروجی فاز 3 مشابه صورت پروژه
    // ----------------------------------------------------
    private static void printGeneticSolution(
            Chromosome c,
            List<State> agents,
            List<State> goals,
            int numberOfVehicles) {

        int[] seq = c.getTargetSequence();
        int[] assign = c.getVehicleAssignment();

        List<List<State>> assignedGoals =
                new ArrayList<>();

        for (int i = 0; i < numberOfVehicles; i++) {
            assignedGoals.add(new ArrayList<>());
        }

        for (int i = 0; i < seq.length; i++) {

            int targetId = seq[i];
            int vehicleId = assign[i];

            assignedGoals.get(vehicleId)
                    .add(goals.get(targetId - 1));
        }

        System.out.printf(
                "Best makespan (minutes): %.2f%n",
                (double) c.getMakespan()
        );

        for (int i = 0; i < numberOfVehicles; i++) {

            State agent = agents.get(i);

            List<State> route =
                    assignedGoals.get(i);

            List<String> labels =
                    new ArrayList<>();

            List<String> coords =
                    new ArrayList<>();

            int routeTime = 0;

            int curX = agent.getX();
            int curY = agent.getY();

            for (State g : route) {

                labels.add("'" + g.getLabel() + "'");

                coords.add(
                        "("
                                + g.getX()
                                + ", "
                                + g.getY()
                                + ")"
                );

                routeTime +=
                        Math.abs(curX - g.getX())
                                +
                                Math.abs(curY - g.getY());

                curX = g.getX();
                curY = g.getY();
            }

            System.out.println(
                    agent.getLabel()
                            + " at ("
                            + agent.getX()
                            + ", "
                            + agent.getY()
                            + ") assigned targets: "
                            + labels
                            + " -> coords: "
                            + coords
            );

            System.out.printf(
                    "%s route time = %.1f minutes%n",
                    agent.getLabel(),
                    (double) routeTime
            );
        }
    }
}