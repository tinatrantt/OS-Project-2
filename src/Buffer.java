import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.ReentrantLock;

public abstract class Buffer {
    final int capacity;
    int maxOccupancy = 0;
    int occupancy = 0;
    final ReentrantLock mutex = new ReentrantLock();
    Queue<Object> buffer = new LinkedList<>();

    public Buffer(int capacity) {
        this.capacity = capacity;
    }

    public int getMaxOccupancy() {
        return this.maxOccupancy;
    }

    public abstract void put(Object record) throws InterruptedException;

    public abstract Object get() throws InterruptedException;

}
