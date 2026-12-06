import java.util.concurrent.locks.Condition;

public class BufferCV extends Buffer {
    final Condition notFull = mutex.newCondition();
    final Condition notEmpty = mutex.newCondition();

    public BufferCV(int capacity) {
        super(capacity);
    }

    @Override
    public void put(Object record) throws InterruptedException {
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

                notEmpty.signal();
            }

        } finally {
            mutex.unlock();
        }

    }

    @Override
    public Object get() throws InterruptedException {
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
                notFull.signal();
                return record;
            } else {
                return -1;
            }

        } finally {
            mutex.unlock();
        }
    }
}
