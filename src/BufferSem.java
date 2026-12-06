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
    public void put(Object record) throws InterruptedException {
        empty.acquire();
        mutex.lock();

        try {
            buffer.add(record);

            ++occupancy;

            if (occupancy > maxOccupancy) {
                maxOccupancy = occupancy;
            }

        } finally {
            mutex.unlock();
            full.release();
        }
    }

    @Override
    public Object get() throws InterruptedException {
        full.acquire();
        mutex.lock();

        try {
            Object record = buffer.poll();
            --occupancy;
            return record;

        } finally {
            // Executes before the return statement
            mutex.unlock();
            empty.release();
        }
    }
}