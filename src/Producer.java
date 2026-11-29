public class Producer extends Thread {
    private static int producerCount = 0;
    private int producerID;

    public Producer() {
        this.producerID = ++producerCount;
    }

    public void run() {

    }
}
