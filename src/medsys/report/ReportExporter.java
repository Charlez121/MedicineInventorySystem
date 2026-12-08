package medsys.report;

import medsys.AppConfig;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * FILE HANDLING: saves any Report to a .txt file in the "reports" folder.
 */
public final class ReportExporter {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ReportExporter() {
    }

    /** @return the full path of the saved file */
    public static String export(Report report) throws IOException {
        File folder = new File(AppConfig.REPORTS_FOLDER);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Cannot create folder " + folder.getAbsolutePath());
        }
        String fileName = report.getTitle().replaceAll("[^A-Za-z0-9]+", "_") + "_"
                + LocalDateTime.now().format(STAMP) + ".txt";
        File file = new File(folder, fileName);
        try (PrintWriter writer = new PrintWriter(file, "UTF-8")) {
            writer.print(report.generate().replace("\n", System.lineSeparator()));
        }
        return file.getAbsolutePath();
    }
}
