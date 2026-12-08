public class Job {
    private static int jobCount = 0;
    public static int maxJobs;
    private int jobID;
    private int payload;
    private int units;
    private int result;
    private int seed;

    public Job(String producer, int seed) {
        this.jobID = ++jobCount;
        this.seed = seed;

        this.payload = calcPayload();
        this.units = calcUnits();
        this.result = calcResult();
    }

    public int calcPayload() {
        return (((37 * jobID) + (11 * seed)) % 1000);
    }

    public int calcUnits() {
        return (1 + ((jobID + seed) % 5));
    }

    public int calcResult() {
        return (payload * units + jobID);
    }

    public int getPayload() {
        return this.payload;
    }

    public int getUnits() {
        return this.units;
    }

    public int getResult() {
        return this.result;
    }

    public static int getJobCount() {
        return jobCount;
    }

    public int getJobID() {
        return this.jobID;
    }

    static void setMaxJobs(int maxJobs) {
        Job.maxJobs = maxJobs;
    }
}