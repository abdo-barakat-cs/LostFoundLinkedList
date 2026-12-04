# Campus Lost and Found System

A Java desktop application for managing lost and found items on campus, with a Swing GUI and SQLite persistence. Search and sorting run on hand-built data structures — SQLite only stores and loads the data.

## ✨ Features

- **Item management** — add items, view all items, mark an item as `DISPOSED`, and view an item's full history.
- **Search** — find items by ID, category, date, or location (one search method at a time).
- **Missing reports** — register and view reports of lost items.
- **Claims** — register a claim, view pending claims, and process the oldest claim first (FIFO). A verified claim returns the item; a rejected claim sends it back to `STORED`.
- **Reports** — list `STORED` and `CLAIMED` items sorted from oldest to newest.
- **Persistence** — items, missing reports, claims, and history are saved in SQLite and loaded automatically when the program starts.

## 🧱 Data structures (hand-built)

- **BST** — items are stored and searched by item ID, with in-order traversal.
- **Queue** — pending claims, implemented with nodes (FIFO).
- **Linked lists** — each item's history, the missing-reports list, and the report item list.
- **Merge sort** — sorts the linked list directly on its nodes; no array is created.

## 🛠️ Technologies

- Java 11
- Swing (GUI)
- SQLite (via `org.xerial:sqlite-jdbc` 3.54.1.0)
- Apache Maven

## 📂 Project Structure

```text
LostFoundLinkedList/
├── README.md
├── README_AR.txt
├── LICENSE
├── pom.xml
├── run.sh
├── run.bat
└── src/
    ├── Main.java            # Entry point: look-and-feel setup, opens the GUI
    ├── LostFoundGUI.java    # Swing interface (dashboard, items, search, reports, claims)
    ├── LostFoundSystem.java # Business logic: items, reports, claims, history
    ├── DatabaseManager.java # SQLite persistence (tables: items, missing_reports, claims, history)
    ├── BST.java             # Binary search tree of items by ID
    ├── ItemLinkedList.java  # Singly linked list + merge sort by date
    ├── ClaimQueue.java      # FIFO queue of pending claims
    ├── MissingReportList.java
    ├── HistoryList.java     # Per-item history (linked list)
    ├── Item.java
    ├── MissingReport.java
    ├── Claim.java
    ├── ItemStatus.java      # STORED, CLAIMED, RETURNED, DISPOSED
    ├── ClaimStatus.java     # PENDING, VERIFIED, REJECTED
    └── Node.java            # BST node
```

## ▶️ How to Run

Requirements: **JDK 11 or newer** and **Apache Maven**. The first build needs internet access so Maven can download the SQLite JDBC driver.

**Windows:**

```bat
run.bat
```

Or manually:

```bat
mvn clean package
java -jar target/campus-lost-found-1.0.0.jar
```

**Linux / macOS:**

```bash
./run.sh
```

The database file `lost_found.db` is created automatically next to the project on first run (tables: `items`, `missing_reports`, `claims`, `history`). Do not delete it if you want to keep your data.

> Note: the Java files were verified to compile with an available JDK, but the full app (GUI + SQLite) has not been run end-to-end yet — the first run on a machine with Maven and internet access will download the driver and start the interface.

## 👤 Author

**Abdelrahman Barakat**
Computer Science Student at Alamein International University
