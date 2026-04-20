# 🔍 Text-Based Search Engine — Java Console Application

A fully-featured text search engine built in Java, demonstrating File I/O, HashMap word indexing, ArrayList results, and String processing.

## 🧠 Concepts Demonstrated

| Concept | Where Used |
|---|---|
| `BufferedReader` | Reads text files line by line efficiently |
| `HashMap<String, Integer>` | Word frequency index per file |
| `ArrayList<SearchResult>` | Stores and returns search results |
| `String.split()` | Tokenizes lines into words |
| `String.toLowerCase()` | Case-insensitive search |
| `String.contains()` | Keyword matching in each line |
| `replaceAll(regex)` | Removes punctuation before indexing |
| Java Streams | Sorting top words, grouping results |
| OOP | `SearchResult`, `SearchEngine`, `SearchEngineException` |

## 📁 Project Structure

```
SearchEngine/
├── src/
│   └── searchengine/
│       ├── SearchResult.java          # One matching line (with highlight)
│       ├── SearchEngine.java          # Core logic (File I/O, HashMap, search)
│       ├── SearchEngineException.java # Custom exception
│       ├── Main.java                  # Console UI
│       └── SearchEngineTest.java      # Unit tests
├── docs/
│   ├── java_notes.txt                 # Sample document 1
│   ├── python_notes.txt               # Sample document 2
│   └── data_structures.txt            # Sample document 3
└── README.md
```

## ✨ Features

- ✅ Load single file or entire folder of .txt files
- ✅ Search keyword across ALL loaded files
- ✅ Search keyword within a SPECIFIC file
- ✅ Show matching lines with line numbers
- ✅ Highlight keyword in results using `>>>keyword<<<`
- ✅ Count word frequency for any word
- ✅ Display Top 10 most frequent words with visual bar
- ✅ Show all loaded files summary

## 🚀 How to Run

```bash
cd SearchEngine/src
javac searchengine/*.java
java searchengine.Main
```

### Run Tests
```bash
java searchengine.SearchEngineTest
```

## 💡 Key Design Decisions

1. **Nested HashMap** — `HashMap<fileName, HashMap<word, count>>` builds a full inverted-style index per file
2. **`HashMap.merge()`** — Clean one-liner for counting word frequencies
3. **`split("\\s+")` + `replaceAll(regex)`** — Strips punctuation before indexing for accurate counts
4. **`>>>keyword<<<` highlighting** — Console-friendly highlighting without ANSI color codes (works everywhere)
5. **`loadDirectory()`** — Loads all `.txt` files at once, useful for bulk analysis
6. **Case-insensitive search** — Both keyword and line converted to lowercase for comparison
