
package com.airtribe.library;

import com.airtribe.library.exception.LibraryException;
import com.airtribe.library.model.Book;
import com.airtribe.library.model.LoanRecord;
import com.airtribe.library.model.Patron;
import com.airtribe.library.service.LibraryService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicBoolean;

public final class TestRunner {
    public static void main(String[] args) {
        LibraryService svc = new LibraryService();
        AtomicBoolean notified = new AtomicBoolean(false);
        svc.addObserver((book, patron) -> notified.set(patron.getId().equals("P2")));

        Book b1 = svc.addBook(new Book("978-0134685991", "Effective Java", "Joshua Bloch", "Java", 2018, "MAIN", 1));
        Book b2 = svc.addBook(new Book("9780132350884", "Clean Code", "Robert C. Martin", "Java", 2008, "MAIN", 1));
        svc.addPatron(new Patron("P1", "Nikhila", "n@example.com", Patron.MembershipType.STUDENT));
        svc.addPatron(new Patron("P2", "Kiran", "k@example.com", Patron.MembershipType.STANDARD));

        expectFail(() -> svc.addBook(new Book("9780134685991", "Dup", "A", "Java", 2020, "MAIN", 1)));
        expectFail(() -> svc.addPatron(new Patron("P3", "DupEmail", "n@example.com", Patron.MembershipType.STANDARD)));

        LoanRecord loan = svc.checkout(b1.getIsbn(), "P1", "MAIN", LocalDate.of(2026, 12, 1));
        expectFail(() -> svc.checkout(b1.getIsbn(), "P1", "MAIN", LocalDate.of(2026, 12, 1)));
        expectFail(() -> svc.checkout(b1.getIsbn(), "P2", "MAIN", LocalDate.of(2026, 12, 1)));

        svc.reserve(b1.getIsbn(), "P2");
        BigDecimal fine = svc.returnBook(loan.getLoanId(), LocalDate.of(2026, 12, 24));
        if (fine.compareTo(new BigDecimal("2.00")) != 0 || !notified.get()) {
            throw new AssertionError("Fine or notification failed");
        }

        svc.transferBook(b2.getIsbn(), "MAIN", "NORTH");
        if (b2.availableAt("NORTH") != 1 || b2.availableAt("MAIN") != 0) {
            throw new AssertionError("Transfer failed");
        }

        var recs = svc.recommend("P1", 2);
        if (recs.size() != 1 || !recs.get(0).getIsbn().equals(b2.getIsbn())) {
            throw new AssertionError("Recommendation failed");
        }

        expectFail(() -> svc.removeBook(b1.getIsbn()));
        System.out.println("ALL TESTS PASSED");
    }

    private static void expectFail(Runnable r) {
        try {
            r.run();
        } catch (LibraryException expected) {
            return;
        }
        throw new AssertionError("Expected LibraryException");
    }
}
