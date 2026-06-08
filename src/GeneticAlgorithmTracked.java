import java.util.*;

/**
 * نسخه ژنتیک با قابلیت گزارش هر نسل — برای نمودار GUI
 * این کلاس جداگانه است تا GeneticAlgorithm.java اصلی دست‌نخورده بماند
 */
public class GeneticAlgorithmTracked {

    public interface GenerationCallback {
        void onGeneration(int bestMakespan, int avgMakespan);
    }

    private final int populationSize;
    private final int maxGenerations;
    private final double mutationRate;
    private final int numberOfTargets;
    private final int numberOfVehicles;
    private final int[][] distanceMatrix;
    private final Random random;
    private GenerationCallback callback;

    public GeneticAlgorithmTracked(int populationSize, int maxGenerations,
                                   double mutationRate, int numberOfTargets,
                                   int numberOfVehicles, int[][] distanceMatrix) {
        this.populationSize   = populationSize;
        this.maxGenerations   = maxGenerations;
        this.mutationRate     = mutationRate;
        this.numberOfTargets  = numberOfTargets;
        this.numberOfVehicles = numberOfVehicles;
        this.distanceMatrix   = distanceMatrix;
        this.random           = new Random();
    }

    public void setGenerationCallback(GenerationCallback cb) {
        this.callback = cb;
    }

    public Chromosome run() {
        if (numberOfTargets == 0 || numberOfVehicles == 0) return null;

        List<Chromosome> population = initializePopulation();
        Chromosome globalBest = null;

        for (int gen = 0; gen < maxGenerations; gen++) {
            for (Chromosome c : population) {
                c.evaluateFitness(distanceMatrix, numberOfVehicles);
            }
            Collections.sort(population);

            Chromosome currentBest = population.get(0);
            if (globalBest == null ||
                    currentBest.getMakespan() < globalBest.getMakespan()) {
                globalBest = new Chromosome(
                        currentBest.getTargetSequence(),
                        currentBest.getVehicleAssignment());
                globalBest.evaluateFitness(distanceMatrix, numberOfVehicles);
            }

            // محاسبه میانگین برای نمودار
            int sumMakespan = 0;
            for (Chromosome c : population) sumMakespan += c.getMakespan();
            int avgMakespan = sumMakespan / populationSize;

            // گزارش به GUI — هر ۵ نسل یکبار (برای سرعت)
            if (callback != null && (gen % 5 == 0 || gen == maxGenerations - 1)) {
                final int best = globalBest.getMakespan();
                final int avg  = avgMakespan;
                callback.onGeneration(best, avg);
            }

            // ساخت نسل جدید
            List<Chromosome> newPop = new ArrayList<>();
            newPop.add(new Chromosome(
                    population.get(0).getTargetSequence(),
                    population.get(0).getVehicleAssignment()));

            while (newPop.size() < populationSize) {
                Chromosome p1  = tournamentSelection(population);
                Chromosome p2  = tournamentSelection(population);
                Chromosome off = crossover(p1, p2);
                mutate(off);
                newPop.add(off);
            }
            population = newPop;

            // کمی تاخیر برای اینکه نمودار بتواند به‌روزرسانی شود
            if (gen % 10 == 0) {
                try { Thread.sleep(20); } catch (InterruptedException ignored) {}
            }
        }

        // ارزیابی نهایی
        for (Chromosome c : population) {
            c.evaluateFitness(distanceMatrix, numberOfVehicles);
        }
        Collections.sort(population);
        if (globalBest == null ||
                population.get(0).getMakespan() < globalBest.getMakespan()) {
            globalBest = population.get(0);
        }
        return globalBest;
    }

    private List<Chromosome> initializePopulation() {
        List<Chromosome> pop = new ArrayList<>();
        for (int i = 0; i < populationSize; i++) {
            int[] seq    = new int[numberOfTargets];
            int[] assign = new int[numberOfTargets];
            List<Integer> targets = new ArrayList<>();
            for (int t = 1; t <= numberOfTargets; t++) targets.add(t);
            Collections.shuffle(targets, random);
            for (int j = 0; j < numberOfTargets; j++) {
                seq[j]    = targets.get(j);
                assign[j] = random.nextInt(numberOfVehicles);
            }
            pop.add(new Chromosome(seq, assign));
        }
        return pop;
    }

    private Chromosome tournamentSelection(List<Chromosome> pop) {
        Chromosome best = null;
        for (int i = 0; i < 3; i++) {
            Chromosome c = pop.get(random.nextInt(pop.size()));
            if (best == null || c.getMakespan() < best.getMakespan()) best = c;
        }
        return best;
    }

    private Chromosome crossover(Chromosome p1, Chromosome p2) {
        int[] s1 = p1.getTargetSequence(), s2 = p2.getTargetSequence();
        int[] a1 = p1.getVehicleAssignment(), a2 = p2.getVehicleAssignment();
        int[] os = new int[numberOfTargets], oa = new int[numberOfTargets];

        int sp = random.nextInt(numberOfTargets);
        int ep = random.nextInt(numberOfTargets);
        if (sp > ep) { int t = sp; sp = ep; ep = t; }

        boolean[] added = new boolean[numberOfTargets + 1];
        for (int i = sp; i <= ep; i++) {
            os[i] = s1[i]; oa[i] = a1[i]; added[s1[i]] = true;
        }
        int fi = (ep + 1) % numberOfTargets;
        for (int i = 0; i < numberOfTargets; i++) {
            int idx = (ep + 1 + i) % numberOfTargets;
            if (!added[s2[idx]]) {
                os[fi] = s2[idx]; oa[fi] = a2[idx];
                fi = (fi + 1) % numberOfTargets;
            }
        }
        return new Chromosome(os, oa);
    }

    private void mutate(Chromosome c) {
        int[] seq = c.getTargetSequence();
        int[] asg = c.getVehicleAssignment();
        boolean mutated = false;
        if (random.nextDouble() < mutationRate) {
            int i = random.nextInt(numberOfTargets);
            int j = random.nextInt(numberOfTargets);
            int t = seq[i]; seq[i] = seq[j]; seq[j] = t;
            mutated = true;
        }
        if (random.nextDouble() < mutationRate) {
            asg[random.nextInt(numberOfTargets)] = random.nextInt(numberOfVehicles);
            mutated = true;
        }
        if (mutated) c.resetFitness();
    }
}