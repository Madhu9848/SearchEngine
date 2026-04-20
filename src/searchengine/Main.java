package searchengine;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static final Scanner      sc     = new Scanner(System.in);
    private static final SearchEngine engine = new SearchEngine();

    public static void main(String[] args) {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> loadFile();
                case "2" -> loadDirectory();
                case "3" -> searchKeyword();
                case "4" -> searchInFile();
                case "5" -> wordFrequency();
                case "6" -> topWords();
                case "7" -> engine.displayLoadedFiles();
                case "8" -> { running = false; System.out.println("\nGoodbye! 👋\n"); }
                default  -> System.out.println("  ⚠  Invalid option.\n");
            }
        }
        sc.close();
    }

    static void printBanner() {
        System.out.println();
        System.out.println("  ███████╗███████╗ █████╗ ██████╗  ██████╗██╗  ██╗");
        System.out.println("  ██╔════╝██╔════╝██╔══██╗██╔══██╗██╔════╝██║  ██║");
        System.out.println("  ███████╗█████╗  ███████║██████╔╝██║     ███████║");
        System.out.println("  ╚════██║██╔══╝  ██╔══██║██╔══██╗██║     ██╔══██║");
        System.out.println("  ███████║███████╗██║  ██║██║  ██║╚██████╗██║  ██║");
        System.out.println("  ╚══════╝╚══════╝╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝╚═╝  ╚═╝");
        System.out.println("            TEXT-BASED SEARCH ENGINE  v1.0");
        System.out.println("  ─────────────────────────────────────────────");
        System.out.println();
    }

    static void printMenu() {
        System.out.println("  ┌─────────────────────────────────────┐");
        System.out.println("  │             MAIN MENU               │");
        System.out.println("  ├─────────────────────────────────────┤");
        System.out.println("  │  1. Load a Text File                │");
        System.out.println("  │  2. Load All Files from Folder      │");
        System.out.println("  │  3. Search Keyword (all files)      │");
        System.out.println("  │  4. Search Keyword (specific file)  │");
        System.out.println("  │  5. Word Frequency Count            │");
        System.out.println("  │  6. Show Top 10 Most Used Words     │");
        System.out.println("  │  7. Show Loaded Files               │");
        System.out.println("  │  8. Exit                            │");
        System.out.println("  └─────────────────────────────────────┘");
    }

    static void loadFile() {
        System.out.println("\n  ── Load File ──");
        System.out.println("  Sample files in: docs/");
        String path = prompt("  Enter file path (e.g. docs/java_notes.txt)");
        try { engine.loadFile(path); }
        catch (SearchEngineException e) { System.out.println("  ✘ " + e.getMessage()); }
        System.out.println();
    }

    static void loadDirectory() {
        System.out.println("\n  ── Load Directory ──");
        String dir = prompt("  Enter folder path (e.g. docs)");
        try { engine.loadDirectory(dir); }
        catch (SearchEngineException e) { System.out.println("  ✘ " + e.getMessage()); }
        System.out.println();
    }

    static void searchKeyword() {
        if (!engine.isLoaded()) { System.out.println("\n  ⚠  Load files first.\n"); return; }
        String keyword = prompt("\n  Enter keyword to search");
        try {
            ArrayList<SearchResult> results = engine.search(keyword);
            engine.displayResults(results, keyword);
        } catch (SearchEngineException e) { System.out.println("  ✘ " + e.getMessage()); }
    }

    static void searchInFile() {
        if (!engine.isLoaded()) { System.out.println("\n  ⚠  Load files first.\n"); return; }
        engine.displayLoadedFiles();
        String fileName = prompt("  Enter file name (e.g. java_notes.txt)");
        String keyword  = prompt("  Enter keyword");
        try {
            ArrayList<SearchResult> results = engine.searchInFile(fileName, keyword);
            engine.displayResults(results, keyword);
        } catch (SearchEngineException e) { System.out.println("  ✘ " + e.getMessage()); }
    }

    static void wordFrequency() {
        if (!engine.isLoaded()) { System.out.println("\n  ⚠  Load files first.\n"); return; }
        String word = prompt("\n  Enter word to count");
        engine.displayWordFrequency(word);
    }

    static void topWords() {
        if (!engine.isLoaded()) { System.out.println("\n  ⚠  Load files first.\n"); return; }
        engine.displayTopWords(10);
    }

    static String prompt(String msg) { System.out.print(msg + ": "); return sc.nextLine(); }
}
