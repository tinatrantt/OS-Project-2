import java.io.IOException;
import java.util.concurrent.Semaphore;

public class BufferSem extends Buffer {
    final Semaphore full;
    final Semaphore empty;

    public BufferSem(int capacity) {
        super(capacity);
        this.full = new Semaphore(0);
        this.empty = new Semaphore(capacity);
    }

    @Override
    public void put(Object record, String actor) throws InterruptedException, IOException {
        empty.acquire();
        mutex.lock();

        try {
            buffer.add(record);

            ++occupancy;

            if (occupancy > maxOccupancy) {
                maxOccupancy = occupancy;
            }

            if (record instanceof Job) {
                Job newJob = (Job) record;
                EventWriter.saveEvent(actor, "ENQ", Integer.toString(newJob.getJobID()), occupancy, "-");
            } else {

                EventWriter.saveEvent(actor, "STOP_ENQ", (String) record, occupancy, "-");
            }

        } finally {
            mutex.unlock();
            full.release();
        }
    }

    @Override
    public Object get(String actor) throws InterruptedException, IOException {
        full.acquire();
        mutex.lock();

        try {
            Object record = buffer.poll();
            --occupancy;

            if (record instanceof Job) {
                Job job = (Job) record;
                String jobID = Integer.toString(job.getJobID());

                EventWriter.saveEvent(actor, "DEQ", jobID,
                        occupancy, "-");
            } else {
                EventWriter.saveEvent(actor, "STOP_GET", (String) record, occupancy, "-");
            }

            return record;

        } finally {
            // Executes before the return statement
            mutex.unlock();
            empty.release();
        }
    }

    @Override
    public void getMutex(String actor, Job job) throws InterruptedException, IOException {
        mutex.lock();
        EventWriter.saveEvent(actor, "DONE", Integer.toString(job.getJobID()),
                occupancy, job.getResult());
        mutex.unlock();

    }
}