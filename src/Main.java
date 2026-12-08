import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;

public class Main {
    private static String mode;
    private static String filepath = "../traces";
    private static long elapsedMS;
    static Buffer buffer;
    static HashMap<String, Integer> configs = new HashMap<>();

    public static void main(String[] args) throws Exception {
        // Checking command line arguments for queue mode and config file
        if (args.length == 3) {
            if (args[0].equals("cv")) {
                System.out.println("Condition Variable selected.");
                filepath += "/cv";

            } else if (args[0].equals("sem")) {
                System.out.println("Semaphore selected.");
                filepath += "/sem";

            } else {
                System.out.println("Invalid mode selection.");
                System.exit(1);
            }

            mode = args[0];

            // Read and check config file. If exception occurs, exit program.
            if (CheckConfig.readConfig(args[1], configs)) {
                System.exit(1);

            } else if (CheckConfig.checkConfig(configs)) {
                System.exit(1);
            }

            System.out.println(configs);

            // Create buffer based on mode
            if (mode.equals("cv")) {
                buffer = new BufferCV(configs.get("capacity"));
            } else {
                buffer = new BufferSem(configs.get("capacity"));
            }

            try {
                filepath += args[2] + "/events.csv";
                PrintWriter pw = new PrintWriter(new BufferedWriter(new FileWriter(filepath, true)));
                EventWriter.setEventWriter(pw);
                EventWriter.setHeader();

            } catch (IOException e) {
                System.out.println("events.csv file could not be created or invalid filepath.");
                System.exit(0);
            }

            int numProducers = configs.get("producers");
            int numConsumers = configs.get("consumers");

            Producer.setMaxJobs(configs.get("jobs"));
            Producer[] producers = new Producer[numProducers];
            Consumer[] consumers = new Consumer[numConsumers];
            String[] stopRecords = new String[numConsumers];

            for (int i = 0; i < numProducers; i++) {
                producers[i] = new Producer(buffer, configs.get("seed"));
                producers[i].start();
            }

            for (int i = 0; i < numConsumers; i++) {
                consumers[i] = new Consumer(buffer, configs.get("delay_ms"));
                stopRecords[i] = "STOP_" + Integer.toString(i + 1);
                consumers[i].start();
            }

            long startTime = System.nanoTime();

            // Wait for the completion of all producers
            for (Producer p : producers) {
                p.join();
            }

            // Insert stop records into buffer
            for (String record : stopRecords) {
                try {
                    buffer.put(record, "MAIN");
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            for (Consumer c : consumers) {
                c.join();
            }

            EventWriter.closeEventWriter();
            elapsedMS = System.nanoTime() - startTime;
            printSummary();

        } else {
            System.out.println("Improper number of arguments.");
        }

    } // End of Main

    private static void printSummary() {
        String summary = "Jobs: " + Integer.toString(Job.getJobCount())
                + "\nProduced: " + Integer.toString(Producer.getProduced())
                + "\nDequeued: " + Integer.toString(Consumer.getDequeued())
                + "\nCompleted: " + Integer.toString(Consumer.getCompleted())
                + "\nResult Sum: " + Integer.toString(Consumer.getResultSum())
                + "\nMax Occupancy: " + Integer.toString(buffer.getMaxOccupancy())
                + "\nElapsed Time (ms): " + Long.toString(elapsedMS);

        System.out.println(summary);
    }

}