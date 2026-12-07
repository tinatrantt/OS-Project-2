import java.io.IOException;

public class Consumer extends Thread {
    private static int consumerCount = 0;
    private static int dequeued = 0;
    private static int completed = 0;
    private static int resultSum = 0;
    private Buffer buffer;
    private String consumerID;
    private int delay_ms;

    public Consumer(Buffer buffer, int delay_ms) {
        this.consumerID = "C" + Integer.toString(++consumerCount);
        this.buffer = buffer;
        this.delay_ms = delay_ms;
    }

    static public int getResultSum() {
        return Consumer.resultSum;
    }

    static public int getDequeued() {
        return Consumer.dequeued;
    }

    static public int getCompleted() {
        return Consumer.completed;
    }

    @Override
    public void run() {
        while (true) {
            try {
                Object record = buffer.get(consumerID);

                if (record instanceof Job) {
                    Job job = (Job) record;

                    resultSum += job.getResult();
                    Thread.sleep(job.getUnits() * delay_ms);

                    // Obtain mutex to write DONE event
                    buffer.getMutex(consumerID, job);

                    ++completed;
                    ++dequeued;
                } else {
                    break;
                }

            } catch (InterruptedException | IOException e) {
                e.printStackTrace();
            }
        }
    }
}