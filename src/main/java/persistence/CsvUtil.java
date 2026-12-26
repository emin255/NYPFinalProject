package persistence;

import java.util.ArrayList;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <Emin>, <24.12.2026> — <multiline support added>
/**
 * Minimal CSV helpers. A field is quoted when it contains a comma, a quote or a line break;
 * a quote inside a quoted field is written twice ("").  Example: Intro, Part 1 -> "Intro, Part 1"
 */
final class CsvUtil {

    private CsvUtil() {
    }

    static String toLine(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escape(fields[i]));
        }
        return sb.toString();
    }

    private static String escape(String field) {
        if (field == null) {
            return "";
        }
        if (field.contains(",") || field.contains("\"") || field.contains("\n") || field.contains("\r")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }

    /** One parsed record and the file line it started on (for error messages). */
    static final class Record {
        final int startLine;
        final List<String> fields;

        Record(int startLine, List<String> fields) {
            this.startLine = startLine;
            this.fields = fields;
        }
    }

    /**
     * Splits a whole file into records. A line break inside a quoted field belongs to the field;
     * only a line break outside quotes ends a record. (Reading the file line by line broke such fields.)
     * Handles both \n and \r\n line endings.
     */
    static List<Record> parseRecords(String content) {
        List<Record> records = new ArrayList<>();
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        int line = 1;
        int recordStart = 1;

        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < content.length() && content.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    if (c == '\n') {
                        line++;
                    }
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else if (c == '\r') {
                // part of \r\n outside quotes: ignore, the \n ends the record
            } else if (c == '\n') {
                fields.add(current.toString());
                records.add(new Record(recordStart, fields));
                fields = new ArrayList<>();
                current.setLength(0);
                line++;
                recordStart = line;
            } else {
                current.append(c);
            }
        }
        if (current.length() > 0 || !fields.isEmpty()) {   // last record without a trailing line break
            fields.add(current.toString());
            records.add(new Record(recordStart, fields));
        }
        return records;
    }
}