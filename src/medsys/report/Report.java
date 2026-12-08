package medsys.report;

/**
 * INTERFACE: anything that can be generated as a report.
 * The Reports menu and the exporter work with "Report" only, so they
 * handle every kind of report the same way (POLYMORPHISM).
 */
public interface Report {

    String getTitle();

    /** Builds the complete report text. */
    String generate();
}
