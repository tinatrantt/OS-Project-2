import java.io.IOException;
import java.io.PrintWriter;

public class EventWriter {
    private static int seq = 0;
    private static PrintWriter pw;

    public static void setEventWriter(PrintWriter pw) {
        EventWriter.pw = pw;
    }

    public static void setHeader() throws IOException {
        pw.println("seq,actor,event,job_id,occupancy,result");
        pw.flush();
    }

    public static void saveEvent(String actor, String event, String id, int occupancy, Object result)
            throws IOException {
        pw.println(++seq + "," + actor + "," + event + ","
                + id + "," + occupancy + "," + result);
        pw.flush();
    }

    public static void closeEventWriter() {
        pw.close();
    }
}
