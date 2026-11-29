class Worker extends Thread {
    private int id;

    public Worker(int id) {
        this.id = id;
    }

    @Override
    public void run() {
        System.out.println(id);
    }
}

public class ThreadSmokeTest {
    public static void main(String[] args) throws InterruptedException {
        Worker worker1 = new Worker(1);
        Worker worker2 = new Worker(2);

        worker1.start();
        worker2.start();

        worker1.join();
        worker2.join();

        System.out.println("Final message.");
    }
}
