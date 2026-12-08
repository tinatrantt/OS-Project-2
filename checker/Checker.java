import java.io.BufferedReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.NoSuchElementException;
import java.util.Queue;
import java.io.FileReader;
import java.util.regex.PatternSyntaxException;

public class Checker {
    static HashMap<String, Integer> configs = new HashMap<>();
    static Queue<Object> buffer = new LinkedList<>();
    static int jobCount = 0;

    public static void main(String[] args) throws Exception {
        if (args.length == 2) {

            // Check config file and events.csv for improper formatting
            if (CheckConfig.readConfig(args[0], configs)) {
                System.exit(1);
            } else if (CheckConfig.checkConfig(configs)) {
                System.exit(1);
            } else if (checkCSVFormat(args[1])) {
                System.exit(1);
            }

        } else {
            System.out.println("Improper number of arguments.");
            System.exit(1);
        }
    } // End of Main

    private static void genIDs(String[] producerIDs, String[] consumerIDs, String[] stopIDs) {
        for (int i = 0; i < configs.get("producers"); i++) {
            producerIDs[i] = "P" + Integer.toString(i + 1);
        }

        for (int i = 0; i < configs.get("consumers"); i++) {
            consumerIDs[i] = "C" + Integer.toString(i + 1);
            stopIDs[i] = "STOP_" + Integer.toString(i + 1);
        }
    }

    private static int calcResult(int jobID, int seed) {
        return (((37 * jobID) + (11 * seed)) % 1000) * (1 + ((jobID + seed) % 5)) + jobID;
    }

    private static boolean checkCSVFormat(String path) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(path));
            int i = 1;
            String line = reader.readLine();

            // Check if header is correct
            if ((line == null) || !(line.equals("seq,actor,event,job_id,occupancy,result"))) {
                reader.close();
                System.out.println("Invalid headers.");
                return true;
            }

            String[] producerIDs = new String[configs.get("producers")];
            String[] consumerIDs = new String[configs.get("consumers")];
            String[] stopIDs = new String[configs.get("consumers")];

            // Generate correct IDs for checking actor and jobIDs
            genIDs(producerIDs, consumerIDs, stopIDs);

            int seq = 0;
            String actor;
            String event;
            String jobID;
            int occupancy;
            String result;
            int resultSum = 0;
            // JobTracker newJob;

            while ((line = reader.readLine()) != null) {

                // Check for blank lines and skip them
                if ((line.equals(""))) {
                    continue;
                }

                try {
                    // Split fields
                    String[] tokens = line.split(",", 6);

                    // Check if the current line has 6 fields
                    if (tokens.length < 6) {
                        reader.close();
                        System.out.println("[FAIL]: Insufficient number of fields.");
                        return true;
                    }

                    // Checking Individual Fields
                    seq = Integer.parseInt(tokens[0]);
                    actor = tokens[1];
                    event = tokens[2];
                    jobID = tokens[3];
                    occupancy = Integer.parseInt(tokens[4]);
                    result = tokens[5];

                    // Check for consecutive sequence numbers starting from 1
                    if (seq != i++) {
                        reader.close();
                        System.out.println("[FAIL] Seq " + seq + ": Events out of sequence.");
                        return true;
                    }

                    // Check for valid STOP records
                    if ((Arrays.asList(stopIDs).contains(jobID))) {
                        if (event.equals("STOP_ENQ") && actor.equals("MAIN")) {
                            buffer.add(jobID);
                            if (buffer.size() != occupancy) {
                                reader.close();
                                System.out.println("[FAIL] Seq :" + seq + ": Incorrect occupancy.");
                                return true;
                            }
                        } else if (event.equals("STOP_GET") && Arrays.asList(consumerIDs).contains(actor)) {
                            try {
                                buffer.remove();
                                if (buffer.size() != occupancy) {
                                    reader.close();
                                    System.out.println("[FAIL] Seq :" + seq + ": Incorrect occupancy.");
                                    return true;
                                }
                            } catch (NoSuchElementException e) {
                                reader.close();
                                System.out.println("[FAIL] Seq :" + seq + ": Tried to dequeue from empty queue.");
                                return true;
                            }
                        } else {
                            reader.close();
                            System.out.println(
                                    "[FAIL] Seq " + seq
                                            + ": Event and actor mismatch. Only MAIN can do STOP_ENQ and consumers do STOP_GET");
                            return true;
                        }

                        // Check for valid job IDs (1 through jobs)
                    } else if ((Integer.parseInt(jobID) > 0 && Integer.parseInt(jobID) <= configs.get("jobs"))) {

                        // If event is ENQ and the actor is a valid producer ID simulate an enqueue
                        if (event.equals("ENQ") && Arrays.asList(producerIDs).contains(actor)) {
                            buffer.add("job");

                            if (buffer.size() != occupancy) {
                                reader.close();
                                System.out.println("[FAIL] Seq :" + seq + ": Incorrect occupancy.");
                                return true;
                            }

                            // Check if the actor is a valid consumer ID
                        } else if (Arrays.asList(consumerIDs).contains(actor)) {
                            if (event.equals("DEQ")) {
                                try {
                                    buffer.poll();
                                    if (buffer.size() != occupancy) {
                                        reader.close();
                                        System.out.println("[FAIL] Seq :" + seq + ": Incorrect occupancy.");
                                        return true;
                                    }
                                } catch (NoSuchElementException e) {
                                    reader.close();
                                    System.out.println("[FAIL] Seq :" + seq + ": Tried to dequeue from empty queue.");
                                    return true;
                                }
                            } else if (event.equals("DONE")) {
                                // Calculate correct result sum and compare
                                int validResult = calcResult(Integer.parseInt(jobID), configs.get("seed"));
                                resultSum += validResult;
                                if (Integer.parseInt(result) != validResult) {
                                    reader.close();
                                    System.out.println("[FAIL] Seq " + seq + ": Result is incorrect.");
                                    return true;
                                }
                            }
                        }

                        else {
                            reader.close();
                            System.out.println(
                                    "[FAIL] Seq " + seq + ": Event and actor mismatch. Only producers can ENQ.");
                            return true;
                        }
                    }

                } catch (PatternSyntaxException e) {
                    reader.close();
                    System.out.println("[FAIL]: Invalid csv formatting.");
                    return true;
                }
            }

            reader.close();

            // Check if buffer is empty once all events complete
            if (buffer.size() != 0) {
                System.out.println("[FAIL] EOF: Buffer still has contents.");
                return true;
            }

            // Check the execution contains 3 * jobs + 2 * consumer events
            if (seq != (3 * configs.get("jobs") + 2 * configs.get("consumers"))) {
                System.out.println("[FAIL] EOF: Incorrect number of events.");
                return true;
            }

            System.out.println("[PASS]\nTotal Number of Events: " + seq + "\nResult Sum: " + resultSum);
            return false;

        } catch (IOException e) {
            System.out.println("events.csv file could not be found or read.");
            return true;
        }
    }
}