# Library Management System

A Java OOP Library Management System built with clean package boundaries, custom domain exceptions, `java.util.logging`, Strategy + Factory fine calculation, Observer reservation alerts, multi-branch book transfers, FIFO reservations, and history-based recommendations.

## Project Structure

```text
library-management-system/
├── README.md
└── src/com/airtribe/library/
    ├── Main.java
    ├── TestRunner.java
    ├── exception/
    │   └── LibraryException.java
    ├── model/
    │   ├── Book.java
    │   ├── Patron.java
    │   ├── LoanRecord.java
    │   └── Reservation.java
    ├── pattern/
    │   ├── FineStrategy.java
    │   ├── FineStrategyFactory.java
    │   └── ReservationObserver.java
    └── service/
        └── LibraryService.java
```

## Class Diagram

```mermaid
classDiagram
    class Main
    class TestRunner

    namespace exception {
        class LibraryException
    }

    namespace model {
        class Book
        class Patron
        class LoanRecord
        class Reservation
    }

    namespace pattern {
        class FineStrategy {
            <<interface>>
        }
        class FineStrategyFactory
        class ReservationObserver {
            <<interface>>
        }
    }

    namespace service {
        class LibraryService
    }

    Main --> LibraryService
    TestRunner --> LibraryService
    LibraryService --> Book
    LibraryService --> Patron
    LibraryService --> LoanRecord
    LibraryService --> Reservation
    LibraryService --> FineStrategyFactory
    LibraryService --> ReservationObserver
    LibraryService ..> LibraryException
    FineStrategyFactory --> FineStrategy
    ReservationObserver --> Book
    ReservationObserver --> Patron
    Patron "1" --> "*" LoanRecord
    Book ..> LibraryException
    Patron ..> LibraryException
    LoanRecord ..> LibraryException
```

## Key Features & Edge Cases

* **Catalog & Patrons:** Add, update, remove, and search books by ISBN, title, or author; register and update patrons with duplicate-ISBN, duplicate-ID, and duplicate-email checks.
* **Lending & Inventory:** Multi-branch stock tracking, same-branch transfer guards, duplicate active-loan prevention, return-date checks, and blocking removal of books with active loans.
* **Design Patterns:**
  * **Strategy + Factory:** `FineStrategy` and `FineStrategyFactory` vary daily overdue rates by membership (`STUDENT` vs. `STANDARD`).
  * **Observer:** `ReservationObserver` notifies waiting patrons in FIFO order when a checked-out book is returned.
* **Recommendations:** Ranks unseen, available books by weighted author and genre overlap from a patron's borrowing history.

## Build & Run

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object FullName)
java -cp out com.airtribe.library.TestRunner
java -cp out com.airtribe.library.Main
```

## Submission

1. Push the repository to a **public** GitHub repository.
2. Open a Pull Request containing the implementation and this `README.md`.
3. Submit the PR link.
