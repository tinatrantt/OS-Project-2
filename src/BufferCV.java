import java.io.IOException;
import java.util.concurrent.locks.Condition;

public class BufferCV extends Buffer {
    final Condition notFull = mutex.newCondition();
    final Condition notEmpty = mutex.newCondition();

    public BufferCV(int capacity) {
        super(capacity);
    }

    @Override
    public void put(Object record, String actor) throws InterruptedException, IOException {
        mutex.lock();

        try {
            // Check if buffer is full. If it is, producer blocks
            while (occupancy == capacity) {
                notFull.await();
            }

            // Recheck predicate before inserting
            if (occupancy < capacity) {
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

                notEmpty.signal();
            }

        } finally {
            mutex.unlock();
        }

    }

    @Override
    public Object get(String actor) throws InterruptedException, IOException {
        mutex.lock();
        try {
            // Check if buffer is empty. If it is, consumer blocks
            while (occupancy == 0) {
                notEmpty.await();
            }

            // Recheck predicate before removing
            if (occupancy > 0) {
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

                notFull.signal();
                return record;
            } else {
                return -1;
            }

        } finally {
            mutex.unlock();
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
