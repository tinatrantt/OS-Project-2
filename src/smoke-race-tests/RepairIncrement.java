import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class RepairIncrement {
    // Shared count
    static AtomicInteger count = new AtomicInteger(0);
    static ReentrantLock mutex = new ReentrantLock();

    public static void main(String[] args) throws InterruptedException {

        Runnable task = () -> {
            mutex.lock();
            int temp = count.get();
            ++temp;
            count.set(temp);
            mutex.unlock();

            System.out.println("Local Temporary Value: " + temp);
        };

        Thread thread1 = new Thread(task);
        Thread thread2 = new Thread(task);

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();

        System.out.println("Final Count Value: " + count.get());
    }
}
