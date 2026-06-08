import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GeneticAlgorithm {
    private final int populationSize;
    private final int maxGenerations;
    private final double mutationRate;
    private final int numberOfTargets;
    private final int numberOfVehicles;
    private final int[][] distanceMatrix;
    private final Random random;

    public GeneticAlgorithm(int populationSize, int maxGenerations, double mutationRate,
                            int numberOfTargets, int numberOfVehicles, int[][] distanceMatrix) {
        this.populationSize   = populationSize;
        this.maxGenerations   = maxGenerations;
        this.mutationRate     = mutationRate;
        this.numberOfTargets  = numberOfTargets;
        this.numberOfVehicles = numberOfVehicles;
        this.distanceMatrix   = distanceMatrix;
        this.random           = new Random();
    }

    public Chromosome run() {
        if (numberOfTargets == 0 || numberOfVehicles == 0) return null;

        List<Chromosome> population = initializePopulation();
        Chromosome globalBest = null;

        for (int gen = 0; gen < maxGenerations; gen++) {
            // ارزیابی برازندگی همه اعضا
            for (Chromosome c : population) {
                c.evaluateFitness(distanceMatrix, numberOfVehicles);
            }

            // مرتب‌سازی: کمترین makespan اول
            Collections.sort(population);

            Chromosome currentBest = population.get(0);
            if (globalBest == null || currentBest.getMakespan() < globalBest.getMakespan()) {
                // کپی عمیق از بهترین کروموزوم
                globalBest = new Chromosome(
                        currentBest.getTargetSequence(),
                        currentBest.getVehicleAssignment()
                );
                globalBest.evaluateFitness(distanceMatrix, numberOfVehicles);
            }

            // ساخت نسل جدید با Elitism
            List<Chromosome> newPopulation = new ArrayList<>();
            // نگه‌داشتن بهترین کروموزوم (Elitism)
            newPopulation.add(new Chromosome(
                    population.get(0).getTargetSequence(),
                    population.get(0).getVehicleAssignment()
            ));

            while (newPopulation.size() < populationSize) {
                Chromosome parent1 = tournamentSelection(population);
                Chromosome parent2 = tournamentSelection(population);
                Chromosome offspring = crossover(parent1, parent2);
                mutate(offspring); // resetFitness داخل mutate صدا زده می‌شود
                newPopulation.add(offspring);
            }

            population = newPopulation;
        }

        // ارزیابی نهایی نسل آخر
        for (Chromosome c : population) {
            c.evaluateFitness(distanceMatrix, numberOfVehicles);
        }
        Collections.sort(population);

        Chromosome lastBest = population.get(0);
        if (globalBest == null || lastBest.getMakespan() < globalBest.getMakespan()) {
            globalBest = lastBest;
        }

        return globalBest;
    }

    private List<Chromosome> initializePopulation() {
        List<Chromosome> pop = new ArrayList<>();
        for (int i = 0; i < populationSize; i++) {
            int[] seq    = new int[numberOfTargets];
            int[] assign = new int[numberOfTargets];

            // جایگشت تصادفی اهداف (شناسه ۱ تا numberOfTargets)
            List<Integer> targets = new ArrayList<>();
            for (int t = 1; t <= numberOfTargets; t++) targets.add(t);
            Collections.shuffle(targets, random);

            for (int j = 0; j < numberOfTargets; j++) {
                seq[j]    = targets.get(j);
                assign[j] = random.nextInt(numberOfVehicles); // تخصیص تصادفی عامل
            }
            pop.add(new Chromosome(seq, assign));
        }
        return pop;
    }

    /**
     * انتخاب تورنمنت: از میان tournamentSize نمونه تصادفی، بهترین را برمی‌گرداند
     */
    private Chromosome tournamentSelection(List<Chromosome> population) {
        int tournamentSize = 3;
        Chromosome best = null;
        for (int i = 0; i < tournamentSize; i++) {
            Chromosome candidate = population.get(random.nextInt(population.size()));
            if (best == null || candidate.getMakespan() < best.getMakespan()) {
                best = candidate;
            }
        }
        return best;
    }

    /**
     * Order Crossover (OX1) برای targetSequence
     * Uniform Crossover برای vehicleAssignment
     */
    private Chromosome crossover(Chromosome p1, Chromosome p2) {
        int[] seq1    = p1.getTargetSequence();
        int[] seq2    = p2.getTargetSequence();
        int[] assign1 = p1.getVehicleAssignment();
        int[] assign2 = p2.getVehicleAssignment();

        int[] offSeq    = new int[numberOfTargets];
        int[] offAssign = new int[numberOfTargets];

        // تعیین بازه برش (startPos ≤ endPos)
        int startPos = random.nextInt(numberOfTargets);
        int endPos   = random.nextInt(numberOfTargets);
        if (startPos > endPos) {
            int tmp = startPos; startPos = endPos; endPos = tmp;
        }

        boolean[] added = new boolean[numberOfTargets + 1]; // ایندکس ۱ تا N

        // کپی بخش میانی از والد ۱
        for (int i = startPos; i <= endPos; i++) {
            offSeq[i]    = seq1[i];
            offAssign[i] = assign1[i];
            added[seq1[i]] = true;
        }

        // پر کردن باقی از والد ۲ به ترتیب چرخشی
        int fillIndex = (endPos + 1) % numberOfTargets;
        for (int i = 0; i < numberOfTargets; i++) {
            int p2Idx  = (endPos + 1 + i) % numberOfTargets;
            int target = seq2[p2Idx];
            if (!added[target]) {
                offSeq[fillIndex]    = target;
                offAssign[fillIndex] = assign2[p2Idx];
                fillIndex = (fillIndex + 1) % numberOfTargets;
            }
        }

        return new Chromosome(offSeq, offAssign);
    }

    /**
     * جهش: Swap دو هدف در Sequence + تغییر تصادفی یک Assignment
     * پس از جهش، fitness ریست می‌شود
     */
    private void mutate(Chromosome c) {
        int[] seq    = c.getTargetSequence();
        int[] assign = c.getVehicleAssignment();
        boolean mutated = false;

        // جهش در ترتیب اهداف
        if (random.nextDouble() < mutationRate) {
            int i = random.nextInt(numberOfTargets);
            int j = random.nextInt(numberOfTargets);
            int tmp = seq[i]; seq[i] = seq[j]; seq[j] = tmp;
            mutated = true;
        }

        // جهش در تخصیص عامل
        if (random.nextDouble() < mutationRate) {
            int idx = random.nextInt(numberOfTargets);
            assign[idx] = random.nextInt(numberOfVehicles);
            mutated = true;
        }

        // ریست fitness فقط اگر تغییری رخ داده
        if (mutated) {
            c.resetFitness();
        }
    }
}