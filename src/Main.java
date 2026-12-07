import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.regex.PatternSyntaxException;

public class Main {
    private static String mode;
    private static String filepath = "../traces";
    private static long elapsedMS;
    static Buffer buffer;
    private static String[] keys = { "seed", "jobs", "producers", "consumers", "capacity", "delay_ms" };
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
            if (readConfig(args[1])) {
                System.exit(1);

            } else if (checkConfig()) {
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

    private static boolean readConfig(String path) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(path));
            String line;
            while ((line = reader.readLine()) != null) {

                // Check for blank lines and commented lines and skip them
                if ((line.equals("")) || (line.startsWith("#"))) {
                    continue;
                }

                // Split key-value pair
                try {
                    String[] tokens = line.split("=", 2);

                    // Check if a valid key is provided and it is not duplicated
                    if ((Arrays.asList(keys).contains(tokens[0])) && !(configs.containsKey(tokens[0]))) {
                        try {
                            configs.put(tokens[0], Integer.parseInt(tokens[1]));
                        } catch (NumberFormatException e) {
                            reader.close();
                            System.out.println("[" + tokens[0] + "] key contains an invalid integer value.");
                            return true;
                        }
                    } else {
                        reader.close();
                        System.out.println("[" + tokens[0] + "] key does not exist or is duplicated.");
                        System.out.println("Valid Keys: seed, jobs, producers, consumers, capacity, delay_ms");
                        return true;
                    }

                } catch (PatternSyntaxException e) {
                    reader.close();
                    System.out.println("Invalid config formatting.");
                    return true;
                }
            }

            reader.close();
            return false;

        } catch (IOException e) {
            System.out.println("Config file could not be found or read.");
            return true;
        }
    }

    private static boolean checkConfig() {
        if (configs.size() != 6) {
            System.out.println("Missing keys in config file.");
            return true;
        }

        for (String i : configs.keySet()) {
            if ((i.equals("seed")) && ((configs.get(i) < 0) || (configs.get(i) > 9999))) {
                System.out.println("Seed is out of range. Expected range is 0-9999.");
                return true;

            } else if ((i.equals("jobs")) && ((configs.get(i) < 0) || (configs.get(i) > 10000))) {
                System.out.println("Jobs is out of range. Expected range is 0-10000.");
                return true;

            } else if ((i.equals("producers")) && ((configs.get(i) < 1) || (configs.get(i) > 8))) {
                System.out.println("Producers is out of range. Expected range is 1-8.");
                return true;

            } else if ((i.equals("consumers")) && ((configs.get(i) < 1) || (configs.get(i) > 8))) {
                System.out.println("Consumers is out of range. Expected range is 1-8.");
                return true;

            } else if ((i.equals("capacity")) && ((configs.get(i) < 1) || (configs.get(i) > 64))) {
                System.out.println("Capacity is out of range. Expected range is 1-64.");
                return true;

            } else if ((i.equals("delay_ms")) && ((configs.get(i) < 0) || (configs.get(i) > 10))) {
                System.out.println("Delay_ms is out of range. Expected range is 0-10.");
                return true;
            }
        }
        return false;
    }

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