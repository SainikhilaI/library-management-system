
package com.airtribe.library.service;

import com.airtribe.library.exception.LibraryException;
import com.airtribe.library.model.Book;
import com.airtribe.library.model.LoanRecord;
import com.airtribe.library.model.Patron;
import com.airtribe.library.model.Reservation;
import com.airtribe.library.pattern.FineStrategyFactory;
import com.airtribe.library.pattern.ReservationObserver;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public final class LibraryService {
    private static final Logger LOGGER = Logger.getLogger(LibraryService.class.getName());

    private final Map<String, Book> books = new HashMap<>();
    private final Map<String, Patron> patrons = new HashMap<>();
    private final Map<String, LoanRecord> loans = new HashMap<>();
    private final Map<String, Deque<Reservation>> reservations = new HashMap<>();
    private final List<ReservationObserver> observers = new ArrayList<>();
    private final AtomicInteger loanSeq = new AtomicInteger(1);

    public LibraryService() {
        addObserver((book, patron) -> LOGGER.info(() -> String.format(
                "ALERT: '%s' (%s) available for %s <%s>",
                book.getTitle(), book.getIsbn(), patron.getName(), patron.getEmail())));
    }

    public void addObserver(ReservationObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public Book addBook(Book book) {
        if (book == null) throw new LibraryException("Book is required.");
        if (books.containsKey(book.getIsbn())) {
            throw new LibraryException("Duplicate ISBN: " + book.getIsbn());
        }
        books.put(book.getIsbn(), book);
        LOGGER.info(() -> "Added book " + book.getIsbn());
        return book;
    }

    public Book createBook(String isbn, String title, String author, String genre,
                       int publicationYear, String branch, int copies) {
    Book book = new Book(isbn, title, author, genre, publicationYear, branch, copies);
    return addBook(book);
}


    public Book getBook(String isbn) {
        Book book = books.get(Book.normalizeIsbn(isbn));
        if (book == null) throw new LibraryException("Book not found: " + isbn);
        return book;
    }

    public void updateBook(String isbn, String title, String author, String genre, int year) {
        Book book = getBook(isbn);
        book.setTitle(title);
        book.setAuthor(author);
        book.setGenre(genre);
        book.setPublicationYear(year);
    }

    public void removeBook(String isbn) {
        Book book = getBook(isbn);
        boolean active = loans.values().stream()
                .anyMatch(l -> l.isActive() && l.getIsbn().equals(book.getIsbn()));
        if (active) {
            throw new LibraryException("Cannot remove book with active loans: " + book.getIsbn());
        }
        books.remove(book.getIsbn());
        reservations.remove(book.getIsbn());
    }

    public List<Book> searchBooks(String query) {
    String q = Book.requireText(query, "Query").toLowerCase(Locale.ROOT);
    return books.values().stream()
            .filter(b -> b.getIsbn().toLowerCase(Locale.ROOT).contains(q)
                    || b.getTitle().toLowerCase(Locale.ROOT).contains(q)
                    || b.getAuthor().toLowerCase(Locale.ROOT).contains(q)
                    || b.getGenre().toLowerCase(Locale.ROOT).contains(q))
            .collect(Collectors.toList());
}


    public List<Book> listBooks() {
        return new ArrayList<>(books.values());
    }
    
    public Patron addPatron(Patron patron) {
        if (patron == null) throw new LibraryException("Patron is required.");
        if (patrons.containsKey(patron.getId())) {
            throw new LibraryException("Duplicate patron ID: " + patron.getId());
        }
        boolean emailTaken = patrons.values().stream()
                .anyMatch(p -> p.getEmail().equalsIgnoreCase(patron.getEmail()));
        if (emailTaken) {
            throw new LibraryException("Duplicate patron email: " + patron.getEmail());
        }
        patrons.put(patron.getId(), patron);
        return patron;
    }
        public List<Patron> listPatrons() {
        return new ArrayList<>(patrons.values());
    }

    public List<LoanRecord> getPatronHistory(String patronId) {
        return getPatron(patronId).getBorrowingHistory();
    }

    public Patron getPatron(String patronId) {
        Patron patron = patrons.get(Book.requireText(patronId, "Patron ID"));
        if (patron == null) throw new LibraryException("Patron not found: " + patronId);
        return patron;
    }

    public void updatePatron(String patronId, String name, String email) {
        Patron patron = getPatron(patronId);
        String cleaned = Book.requireText(email, "Email");
        boolean taken = patrons.values().stream()
                .anyMatch(p -> !p.getId().equals(patronId) && p.getEmail().equalsIgnoreCase(cleaned));
        if (taken) {
            throw new LibraryException("Email already in use: " + email);
        }
        patron.setName(name);
        patron.setEmail(cleaned);
    }

    public LoanRecord checkout(String isbn, String patronId, String branch, LocalDate date) {
        Book book = getBook(isbn);
        Patron patron = getPatron(patronId);
        LocalDate checkoutDate = date == null ? LocalDate.now() : date;

        boolean duplicateActive = loans.values().stream()
                .anyMatch(l -> l.isActive() && l.getIsbn().equals(book.getIsbn()) && l.getPatronId().equals(patronId));
        if (duplicateActive) {
            throw new LibraryException("Patron already has an active loan for " + book.getIsbn());
        }

        book.checkout(branch);
        int loanDays = patron.getMembershipType() == Patron.MembershipType.STUDENT ? 21 : 14;
        String loanId = "L-" + loanSeq.getAndIncrement();
        LoanRecord record = new LoanRecord(
                loanId, book.getIsbn(), patronId, Book.normalizeBranch(branch),
                checkoutDate, checkoutDate.plusDays(loanDays));
        loans.put(loanId, record);
        patron.addLoan(record);
        LOGGER.info(() -> "Checked out " + loanId + " to " + patronId);
        return record;
    }

    public BigDecimal returnBook(String loanId, LocalDate returnDate) {
        LoanRecord record = loans.get(Book.requireText(loanId, "Loan ID"));
        if (record == null) throw new LibraryException("Loan not found: " + loanId);
        LocalDate actualReturn = returnDate == null ? LocalDate.now() : returnDate;
        record.markReturned(actualReturn);

        Book book = getBook(record.getIsbn());
        book.returnCopy(record.getBranch());

        Patron patron = getPatron(record.getPatronId());
        long overdue = Math.max(0, ChronoUnit.DAYS.between(record.getDueDate(), actualReturn));
        BigDecimal fine = FineStrategyFactory.forMembership(patron.getMembershipType()).calculate(overdue);

        Deque<Reservation> queue = reservations.get(book.getIsbn());
        if (queue != null && !queue.isEmpty()) {
            Reservation next = queue.pollFirst();
            Patron waiting = getPatron(next.getPatronId());
            for (ReservationObserver observer : observers) {
                observer.onBookAvailable(book, waiting);
            }
        }
        return fine;
    }

    public void transferBook(String isbn, String fromBranch, String toBranch) {
        getBook(isbn).transfer(fromBranch, toBranch);
    }

    public void reserve(String isbn, String patronId) {
        Book book = getBook(isbn);
        Patron patron = getPatron(patronId);
        if (book.totalAvailable() > 0) {
            throw new LibraryException("Book is already available; checkout directly.");
        }
        Deque<Reservation> queue = reservations.computeIfAbsent(book.getIsbn(), k -> new ArrayDeque<>());
        if (queue.stream().anyMatch(r -> r.getPatronId().equals(patron.getId()))) {
            throw new LibraryException("Patron already reserved this book.");
        }
        queue.addLast(new Reservation(patron.getId(), book.getIsbn()));
    }

    public List<Book> recommend(String patronId, int limit) {
        Patron patron = getPatron(patronId);
        Set<String> seenIsbns = new HashSet<>();
        Map<String, Integer> authorScores = new HashMap<>();
        Map<String, Integer> genreScores = new HashMap<>();

        for (LoanRecord loan : patron.getBorrowingHistory()) {
            seenIsbns.add(loan.getIsbn());
            Book b = books.get(loan.getIsbn());
            if (b != null) {
                authorScores.merge(b.getAuthor().toLowerCase(Locale.ROOT), 2, Integer::sum);
                genreScores.merge(b.getGenre().toLowerCase(Locale.ROOT), 1, Integer::sum);
            }
        }

        return books.values().stream()
                .filter(b -> !seenIsbns.contains(b.getIsbn()) && b.totalAvailable() > 0)
                .sorted(Comparator.<Book>comparingInt(b ->
                                authorScores.getOrDefault(b.getAuthor().toLowerCase(Locale.ROOT), 0)
                                        + genreScores.getOrDefault(b.getGenre().toLowerCase(Locale.ROOT), 0))
                        .reversed()
                        .thenComparing(Book::getTitle))
                .limit(Math.max(1, limit))
                .collect(Collectors.toList());
    }
}

