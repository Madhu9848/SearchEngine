package searchengine;

/**
 * Represents a single search result — one matching line from a file.
 */
public class SearchResult {
    private final String fileName;
    private final int    lineNumber;
    private final String lineContent;
    private final String keyword;

    public SearchResult(String fileName, int lineNumber, String lineContent, String keyword) {
        this.fileName    = fileName;
        this.lineNumber  = lineNumber;
        this.lineContent = lineContent;
        this.keyword     = keyword;
    }

    public String getFileName()    { return fileName; }
    public int    getLineNumber()  { return lineNumber; }
    public String getLineContent() { return lineContent; }

    /**
     * Highlights the keyword in the line using >>> <<< markers (console-friendly).
     */
    public String getHighlightedLine() {
        String lower   = lineContent.toLowerCase();
        String kwLower = keyword.toLowerCase();
        if (!lower.contains(kwLower)) return lineContent;

        StringBuilder sb      = new StringBuilder();
        int           start   = 0;
        int           idx;

        while ((idx = lower.indexOf(kwLower, start)) != -1) {
            sb.append(lineContent, start, idx);
            sb.append(">>>");
            sb.append(lineContent, idx, idx + keyword.length());
            sb.append("<<<");
            start = idx + keyword.length();
        }
        sb.append(lineContent.substring(start));
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("  [%s : Line %d]%n    %s",
                fileName, lineNumber, getHighlightedLine());
    }
}
