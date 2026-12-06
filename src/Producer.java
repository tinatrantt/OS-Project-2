import java.io.IOException;

public class Producer extends Thread {
    private static int producerCount = 0;
    private static int produced = 0;
    private static int maxJobs;

    private String producerID;
    private Buffer buffer;
    private int seed;

    public Producer(Buffer buffer, int seed) {
        this.producerID = "P" + Integer.toString(++producerCount);
        this.buffer = buffer;
        this.seed = seed;
    }

    static void setMaxJobs(int maxJobs) {
        Producer.maxJobs = maxJobs;
    }

    static int getProduced() {
        return Producer.produced;
    }

    @Override
    public void run() {
        // Producer threads keep running until there are no more jobs
        while (Job.getJobCount() < maxJobs) {
            Job newJob = new Job(producerID, seed);
            try {
                buffer.put(newJob);
                ++produced;

                EventWriter.saveEvent(producerID, "ENQ", Integer.toString(newJob.getJobID()), buffer.occupancy, "-");

            } catch (InterruptedException | IOException e) {
                e.printStackTrace();
            }
        }
    }
}
