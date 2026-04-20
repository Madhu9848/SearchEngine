package searchengine;

import java.io.*;
import java.util.ArrayList;

public class SearchEngineTest {
    static int passed = 0, failed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("Running Search Engine Tests...\n");
        createTestFiles();
        testLoadFile();
        testLoadInvalidFile();
        testSearchFound();
        testSearchNotFound();
        testSearchCaseInsensitive();
        testSearchInFile();
        testWordFrequency();
        testTopWords();
        testHighlightKeyword();
        testLoadDirectory();
        cleanup();
        System.out.printf("%n── Results: %d passed, %d failed ──%n", passed, failed);
    }

    static void createTestFiles() throws IOException {
        new File("test_docs").mkdir();
        try (BufferedWriter w = new BufferedWriter(new FileWriter("test_docs/file1.txt"))) {
            w.write("Java is a programming language\n");
            w.write("Java runs on the JVM\n");
            w.write("Python is also a programming language\n");
        }
        try (BufferedWriter w = new BufferedWriter(new FileWriter("test_docs/file2.txt"))) {
            w.write("HashMap stores key-value pairs\n");
            w.write("ArrayList is a dynamic array\n");
            w.write("Java collections include HashMap and ArrayList\n");
        }
    }

    static void testLoadFile() throws Exception {
        SearchEngine e = new SearchEngine();
        e.loadFile("test_docs/file1.txt");
        assert_(e.getTotalFiles() == 1, "Load single file");
    }

    static void testLoadInvalidFile() {
        SearchEngine e = new SearchEngine();
        try {
            e.loadFile("nonexistent.txt");
            assert_(false, "Invalid file should throw");
        } catch (SearchEngineException ex) {
            assert_(true, "Invalid file throws exception");
        }
    }

    static void testSearchFound() throws Exception {
        SearchEngine e = new SearchEngine();
        e.loadFile("test_docs/file1.txt");
        ArrayList<SearchResult> r = e.search("Java");
        assert_(r.size() == 2, "Search finds correct lines");
    }

    static void testSearchNotFound() throws Exception {
        SearchEngine e = new SearchEngine();
        e.loadFile("test_docs/file1.txt");
        ArrayList<SearchResult> r = e.search("Kotlin");
        assert_(r.isEmpty(), "Search returns empty for no match");
    }

    static void testSearchCaseInsensitive() throws Exception {
        SearchEngine e = new SearchEngine();
        e.loadFile("test_docs/file1.txt");
        ArrayList<SearchResult> r1 = e.search("java");
        ArrayList<SearchResult> r2 = e.search("JAVA");
        assert_(r1.size() == r2.size(), "Search is case-insensitive");
    }

    static void testSearchInFile() throws Exception {
        SearchEngine e = new SearchEngine();
        e.loadFile("test_docs/file1.txt");
        e.loadFile("test_docs/file2.txt");
        ArrayList<SearchResult> r = e.searchInFile("file2.txt", "HashMap");
        assert_(r.size() == 2, "Search in specific file works");
    }

    static void testWordFrequency() throws Exception {
        SearchEngine e = new SearchEngine();
        e.loadFile("test_docs/file1.txt");
        assert_(e.getWordFrequency("java") == 2,        "Word frequency correct");
        assert_(e.getWordFrequency("programming") == 2, "Word frequency correct 2");
    }

    static void testTopWords() throws Exception {
        SearchEngine e = new SearchEngine();
        e.loadFile("test_docs/file1.txt");
        assert_(!e.getTopWords(5).isEmpty(), "Top words returns results");
    }

    static void testHighlightKeyword() {
        SearchResult r = new SearchResult("file1.txt", 1, "Java is great", "Java");
        assert_(r.getHighlightedLine().contains(">>>Java<<<"), "Keyword highlighted");
    }

    static void testLoadDirectory() throws Exception {
        SearchEngine e = new SearchEngine();
        e.loadDirectory("test_docs");
        assert_(e.getTotalFiles() == 2, "Load directory loads all files");
    }

    static void cleanup() {
        new File("test_docs/file1.txt").delete();
        new File("test_docs/file2.txt").delete();
        new File("test_docs").delete();
    }

    static void assert_(boolean condition, String name) {
        if (condition) { System.out.println("  ✔ PASS — " + name); passed++; }
        else           { System.out.println("  ✘ FAIL — " + name); failed++; }
    }
}
