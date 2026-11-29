public class Job {
    private static int jobCount = 0;
    private int jobID;
    private int producer;
    private int payload;
    private int units;
    private int result;

    public Job(int producer) {
        this.jobID = jobCount++;
        this.producer = producer;
    }

    public void calcPayload(int seed) {
        this.payload = ((37 * jobID) + (11 * seed)) % 1000;
    }

    public void calcUnits(int seed) {
        this.units = 1 + ((jobID + seed) % 5);
    }

    public void calcResult(int seed) {
        this.result = payload * units + jobID;
    }

}
