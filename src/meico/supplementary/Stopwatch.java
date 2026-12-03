package meico.supplementary;

/**
 * Stopwatch implementation.
 * @author Lars Engeln
 */
public class Stopwatch {
    private long startTime;
    private long lastMarkTime;
    private int reportingThreshold = 0;

    /**
     * Starts the stopwatch.
     */
    public Stopwatch() {
        reset();
    }
    /**
     * Starts the stopwatch and associates a message with it.
     * @param msg the label to print when the stopwatch starts
     */
    public Stopwatch(String msg) {
        reset(msg);
    }
    /**
     * Starts the stopwatch with a reporting threshold.
     * @param msg the label to print when the stopwatch starts
     * @param reportingThreshold the minimum elapsed time in milliseconds to report.
     */
    public Stopwatch(String msg, int reportingThreshold) {
        setReportingThreshold(reportingThreshold);
        reset(msg);
    }

    /**
     * Sets the reporting threshold.
     * @param reportingThreshold the minimum elapsed time in milliseconds to report.
     */
    public void setReportingThreshold(int reportingThreshold) {
        this.reportingThreshold = reportingThreshold;
    }

    /**
     * Resets and starts the stopwatch.
     */
    public void reset() {
        reset("");
    }

    /**
     * Resets and starts the stopwatch.
     * @param msg the label to print when the stopwatch starts
     */
    public void reset(String msg) {
        if(!msg.isEmpty())
            System.out.println("Stopwatch started: " + msg);
        else
            System.out.println("Stopwatch started.");
        startTime = System.currentTimeMillis();
        lastMarkTime = startTime;
    }

    /**
     * Reports elapsed time since the previous mark and returns that duration.
     * @return elapsed milliseconds since the previous mark.
     */
    public long mark() {
        return mark("");
    }

    /**
     * Reports elapsed time since the previous mark and returns that duration.
     * @param msg the label to include in the timing output
     * @return elapsed milliseconds since the previous mark.
     */
    public long mark(String msg) {
        long elapsedTime = elapsedMillis();
        if(elapsedTime > reportingThreshold)
            System.out.println(msg + " - Time consumed: " + elapsedTime + " milliseconds");
        lastMarkTime = System.currentTimeMillis();
        return elapsedTime;
    }

    /**
     * Reports elapsed time since the previous mark.
     * @return elapsed milliseconds since the previous mark
     */
    public long markTotal() {
        return mark("");
    }

    /**
     * Reports total elapsed time since the stopwatch started.
     * @param msg the message to include in timing output.
     * @return total elapsed milliseconds since the stopwatch started.
     */
    public long markTotal(String msg) {
        long elapsedTime = elapsedTotalMillis();
        if(elapsedTime > reportingThreshold)
            System.out.println(msg + " - Total time consumed: " + elapsedTime + " milliseconds");
        return elapsedTime;
    }

    /**
     * Returns elapsed milliseconds since the previous mark.
     * @return elapsed milliseconds.
     */
    public long elapsedMillis() {
        return (System.currentTimeMillis() - lastMarkTime);
    }

    /**
     * Returns total elapsed milliseconds since the stopwatch started.
     * @return total elapsed milliseconds since the stopwatch started
     */
    public long elapsedTotalMillis() {
        return (System.currentTimeMillis() - startTime);
    }
}
