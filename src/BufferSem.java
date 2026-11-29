import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

public class BufferSem {
    final int capacity;
    Queue<Job> queue = new LinkedList<>();
    final ReentrantLock mutex = new ReentrantLock();
    final Semaphore full;
    final Semaphore empty;

    public BufferSem(int capacity) {
        this.capacity = capacity;
        this.full = new Semaphore(0);
        this.empty = new Semaphore(capacity);
    }

    public void produce(Job newJob) throws InterruptedException {
        empty.acquire();
        mutex.lock();

        try {
            queue.add(newJob);

        } finally {
            mutex.unlock();
            full.release();
        }
    }

    public Job consumer() throws InterruptedException {
        full.acquire();
        mutex.lock();

        try {
            Job job = queue.poll();
            return job;

        } finally {
            // Executes before the return statement
            mutex.unlock();
            empty.release();
        }
    }

}
