import java.util.Arrays;

public class Chromosome implements Comparable<Chromosome> {

    /**
     * ساختار ماتریس فاصله در فاز ۳:
     * allPoints = [S1, S2, ..., Sk,  G1, G2, ..., Gm]
     * ایندکس ۰ تا k-1  → عامل‌ها (نقاط شروع)
     * ایندکس k تا k+m-1 → اهداف (نقاط مقصد)
     *
     * targetSequence: اعداد ۱ تا numberOfTargets (شناسه هدف)
     *   → ایندکس ماتریس = numberOfVehicles + targetId - 1
     *
     * vehicleLastLocation: ایندکس ماتریس آخرین موقعیت هر عامل
     *   → مقدار اولیه عامل i = ایندکس i در ماتریس (یعنی i)
     */

    private final int[] targetSequence;    // ترتیب بازدید اهداف
    private final int[] vehicleAssignment; // تخصیص هر هدف به کدام عامل
    private int makespan;
    private boolean isFitnessEvaluated;

    public Chromosome(int numberOfTargets) {
        this.targetSequence    = new int[numberOfTargets];
        this.vehicleAssignment = new int[numberOfTargets];
        this.isFitnessEvaluated = false;
        this.makespan = Integer.MAX_VALUE;
    }

    public Chromosome(int[] sequence, int[] assignment) {
        this.targetSequence    = Arrays.copyOf(sequence, sequence.length);
        this.vehicleAssignment = Arrays.copyOf(assignment, assignment.length);
        this.isFitnessEvaluated = false;
        this.makespan = Integer.MAX_VALUE;
    }

    /**
     * محاسبه Makespan با ایندکس‌گذاری صحیح ماتریس
     *
     * @param distanceMatrix  ماتریس (numberOfVehicles + numberOfTargets) × (numberOfVehicles + numberOfTargets)
     * @param numberOfVehicles تعداد عامل‌ها (k)
     */
    public void evaluateFitness(int[][] distanceMatrix, int numberOfVehicles) {
        if (isFitnessEvaluated) return;

        int[] vehicleTimes = new int[numberOfVehicles];

        // موقعیت اولیه هر عامل در ماتریس: عامل i → ایندکس i
        int[] vehicleLastLocation = new int[numberOfVehicles];
        for (int i = 0; i < numberOfVehicles; i++) {
            vehicleLastLocation[i] = i; // هر عامل از خانه خودش شروع می‌کند
        }

        for (int i = 0; i < targetSequence.length; i++) {
            int targetId  = targetSequence[i];   // شناسه هدف: ۱ تا numberOfTargets
            int vehicleId = vehicleAssignment[i]; // کدام عامل

            // تبدیل شناسه هدف به ایندکس ماتریس
            // اهداف بعد از عامل‌ها در allPoints قرار دارند
            int targetMatrixIndex = numberOfVehicles + targetId - 1;

            int lastLocation = vehicleLastLocation[vehicleId];

            // اضافه کردن هزینه حرکت از موقعیت قبلی به هدف فعلی
            vehicleTimes[vehicleId] += distanceMatrix[lastLocation][targetMatrixIndex];

            // به‌روزرسانی موقعیت فعلی عامل
            vehicleLastLocation[vehicleId] = targetMatrixIndex;
        }

        // Makespan = بیشترین زمان بین تمام عامل‌ها
        int maxTime = 0;
        for (int t : vehicleTimes) {
            if (t > maxTime) maxTime = t;
        }

        this.makespan = maxTime;
        this.isFitnessEvaluated = true;
    }

    /**
     * ریست کردن fitness پس از جهش یا تغییر
     */
    public void resetFitness() {
        this.isFitnessEvaluated = false;
        this.makespan = Integer.MAX_VALUE;
    }

    public int getMakespan()          { return makespan; }
    public int[] getTargetSequence()  { return targetSequence; }
    public int[] getVehicleAssignment() { return vehicleAssignment; }

    @Override
    public int compareTo(Chromosome other) {
        return Integer.compare(this.makespan, other.makespan);
    }

    @Override
    public String toString() {
        return "Makespan=" + makespan +
                " seq=" + Arrays.toString(targetSequence) +
                " assign=" + Arrays.toString(vehicleAssignment);
    }
}