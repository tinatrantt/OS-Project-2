import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class BufferCV {
    final int capacity;
    Queue<Job> queue = new LinkedList<>();
    final ReentrantLock mutex = new ReentrantLock();
    final Condition notFull = mutex.newCondition();
    final Condition notEmpty = mutex.newCondition();

    int count; // Number of jobs in buffer

    public BufferCV(int capacity) {
        this.capacity = capacity;
    }

    public void produce(Job newJob) throws InterruptedException {
        mutex.lock();

        try {
            // Check if buffer is full. If it is, producer blocks
            while (count == this.capacity) {
                notFull.await();
            }

            queue.add(newJob);
            ++count;
            notEmpty.signal();

        } finally {
            mutex.unlock();
        }

    }

    public Job consumer() throws InterruptedException {
        mutex.lock();
        try {
            // Check if buffer is empty. IF it is, consumer blocks
            while (count == 0) {
                notEmpty.await();
            }

            Job job = this.queue.poll();
            --count;
            notFull.signal();
            return job;

        } finally {
            mutex.unlock();
        }
    }
}
