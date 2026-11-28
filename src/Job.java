public class Job {
    private int jobID;
    private int producer;
    private int payload;
    private int units;
    private int result;

    public Job(int jobID) {
        this.jobID = jobID;
    }

    public int calcPayload(int seed) {
        return ((37 * jobID) + (11 * seed) % 100);
    }

    public int calcUnits(int seed) {
        return (1 + ((jobID + seed) % 5));
    }

    public int calcResult(int seed) {
        return payload * units + jobID;
    }

}
