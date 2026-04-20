package searchengine;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core search engine using:
 * - ArrayList       : stores search results
 * - HashMap         : word frequency index per file
 * - BufferedReader  : file reading
 * - String methods  : split, toLowerCase, contains, trim
 */
public class SearchEngine {

    // fileName -> (word -> frequency)
    private final HashMap<String, HashMap<String, Integer>> wordIndex;

    // fileName -> list of all lines
    private final HashMap<String, List<String>> fileLines;

    private final List<String> loadedFiles;

    public SearchEngine() {
        this.wordIndex   = new HashMap<>();
        this.fileLines   = new HashMap<>();
        this.loadedFiles = new ArrayList<>();
    }

    // ─── File Loading ─────────────────────────────────────────────────────────

    /**
     * Loads a text file into memory and builds the word frequency index.
     * Uses BufferedReader for efficient line-by-line reading.
     */
    public void loadFile(String filePath) throws SearchEngineException {
        File file = new File(filePath);
        if (!file.exists())   throw new SearchEngineException("File not found: " + filePath);
        if (!file.canRead())  throw new SearchEngineException("Cannot read file: " + filePath);
        if (!filePath.endsWith(".txt"))
            throw new SearchEngineException("Only .txt files are supported.");

        String fileName = file.getName();
        List<String>           lines     = new ArrayList<>();
        HashMap<String, Integer> freqMap = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
                // Build word frequency using split + String processing
                String[] words = line.toLowerCase()
                        .replaceAll("[^a-zA-Z0-9\\s]", "") // remove punctuation
                        .split("\\s+");
                for (String word : words) {
                    if (!word.isBlank())
                        freqMap.merge(word, 1, Integer::sum);
                }
            }
        } catch (IOException e) {
            throw new SearchEngineException("Error reading file: " + e.getMessage());
        }

        fileLines.put(fileName, lines);
        wordIndex.put(fileName, freqMap);
        if (!loadedFiles.contains(fileName)) loadedFiles.add(fileName);

        System.out.printf("✔  Loaded: %-25s (%d lines, %d unique words)%n",
                fileName, lines.size(), freqMap.size());
    }

    /**
     * Loads all .txt files from a directory.
     */
    public void loadDirectory(String dirPath) throws SearchEngineException {
        File dir = new File(dirPath);
        if (!dir.exists() || !dir.isDirectory())
            throw new SearchEngineException("Directory not found: " + dirPath);

        File[] files = dir.listFiles((d, name) -> name.endsWith(".txt"));
        if (files == null || files.length == 0)
            throw new SearchEngineException("No .txt files found in: " + dirPath);

        for (File f : files) loadFile(f.getPath());
    }

    // ─── Search ───────────────────────────────────────────────────────────────

    /**
     * Searches all loaded files for lines containing the keyword.
     * Returns an ArrayList of SearchResult objects.
     */
    public ArrayList<SearchResult> search(String keyword) throws SearchEngineException {
        if (loadedFiles.isEmpty())
            throw new SearchEngineException("No files loaded. Please load files first.");
        if (keyword == null || keyword.isBlank())
            throw new SearchEngineException("Keyword cannot be empty.");

        ArrayList<SearchResult> results = new ArrayList<>();

        for (String fileName : loadedFiles) {
            List<String> lines = fileLines.get(fileName);
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).toLowerCase().contains(keyword.toLowerCase())) {
                    results.add(new SearchResult(fileName, i + 1, lines.get(i), keyword));
                }
            }
        }
        return results;
    }

    /**
     * Search within a specific file only.
     */
    public ArrayList<SearchResult> searchInFile(String fileName, String keyword)
            throws SearchEngineException {
        if (!fileLines.containsKey(fileName))
            throw new SearchEngineException("File not loaded: " + fileName);
        if (keyword == null || keyword.isBlank())
            throw new SearchEngineException("Keyword cannot be empty.");

        ArrayList<SearchResult> results = new ArrayList<>();
        List<String> lines = fileLines.get(fileName);

        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).toLowerCase().contains(keyword.toLowerCase())) {
                results.add(new SearchResult(fileName, i + 1, lines.get(i), keyword));
            }
        }
        return results;
    }

    // ─── Word Frequency ───────────────────────────────────────────────────────

    /**
     * Returns word frequency across ALL loaded files combined.
     */
    public HashMap<String, Integer> getGlobalWordFrequency() {
        HashMap<String, Integer> global = new HashMap<>();
        for (HashMap<String, Integer> fileFreq : wordIndex.values())
            fileFreq.forEach((word, count) -> global.merge(word, count, Integer::sum));
        return global;
    }

    /**
     * Returns top N most frequent words globally.
     */
    public List<Map.Entry<String, Integer>> getTopWords(int topN) {
        return getGlobalWordFrequency().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(topN)
                .collect(Collectors.toList());
    }

    /**
     * Returns frequency of a specific word across all files.
     */
    public int getWordFrequency(String word) {
        return getGlobalWordFrequency().getOrDefault(word.toLowerCase(), 0);
    }

    /**
     * Returns word frequency map for a specific file.
     */
    public HashMap<String, Integer> getFileWordFrequency(String fileName)
            throws SearchEngineException {
        if (!wordIndex.containsKey(fileName))
            throw new SearchEngineException("File not loaded: " + fileName);
        return new HashMap<>(wordIndex.get(fileName));
    }

    // ─── Display ──────────────────────────────────────────────────────────────

    public void displayResults(ArrayList<SearchResult> results, String keyword) {
        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.printf( "║  🔍 Search Results for: %-28s║%n", "\"" + keyword + "\"");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.printf("  Found %d matching line(s) across %d file(s)%n%n",
                results.size(),
                results.stream().map(SearchResult::getFileName).distinct().count());

        if (results.isEmpty()) {
            System.out.println("  No results found for: \"" + keyword + "\"");
        } else {
            String currentFile = "";
            for (SearchResult r : results) {
                if (!r.getFileName().equals(currentFile)) {
                    currentFile = r.getFileName();
                    System.out.println("  📄 " + currentFile);
                    System.out.println("  " + "─".repeat(50));
                }
                System.out.println(r);
            }
        }
        System.out.println();
    }

    public void displayWordFrequency(String word) {
        int freq = getWordFrequency(word);
        System.out.printf("%n  Word \"%s\" appears %d time(s) across all loaded files.%n%n",
                word, freq);
    }

    public void displayTopWords(int n) {
        System.out.printf("%n  ── Top %d Most Frequent Words ──%n%n", n);
        List<Map.Entry<String, Integer>> top = getTopWords(n);
        int rank = 1;
        for (Map.Entry<String, Integer> entry : top) {
            String bar = "▓".repeat(Math.min(entry.getValue(), 25));
            System.out.printf("  #%-2d %-15s %3d  %s%n",
                    rank++, entry.getKey(), entry.getValue(), bar);
        }
        System.out.println();
    }

    public void displayLoadedFiles() {
        System.out.println("\n  ── Loaded Files ──");
        if (loadedFiles.isEmpty()) {
            System.out.println("  No files loaded.");
        } else {
            loadedFiles.forEach(f -> System.out.printf(
                "  📄 %-25s (%d lines)%n", f, fileLines.get(f).size()));
        }
        System.out.println();
    }

    // ─── Getters ──────────────────────────────────────────────────────────────

    public List<String> getLoadedFiles()    { return Collections.unmodifiableList(loadedFiles); }
    public boolean      isLoaded()          { return !loadedFiles.isEmpty(); }
    public int          getTotalFiles()     { return loadedFiles.size(); }
    public int          getTotalLines() {
        return fileLines.values().stream().mapToInt(List::size).sum();
    }
}
