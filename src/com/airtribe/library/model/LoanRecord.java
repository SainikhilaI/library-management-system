
package com.airtribe.library.model;

import com.airtribe.library.exception.LibraryException;
import java.time.LocalDate;

public final class LoanRecord {
    private final String loanId;
    private final String isbn;
    private final String patronId;
    private final String branch;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public LoanRecord(String loanId, String isbn, String patronId, String branch,
                      LocalDate checkoutDate, LocalDate dueDate) {
        this.loanId = loanId;
        this.isbn = isbn;
        this.patronId = patronId;
        this.branch = branch;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
    }

    public String getLoanId() { return loanId; }
    public String getIsbn() { return isbn; }
    public String getPatronId() { return patronId; }
    public String getBranch() { return branch; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public boolean isActive() { return returnDate == null; }

    public void markReturned(LocalDate date) {
        if (returnDate != null) {
            throw new LibraryException("Loan already returned: " + loanId);
        }
        if (date.isBefore(checkoutDate)) {
            throw new LibraryException("Return date cannot be before checkout date.");
        }
        this.returnDate = date;
    }

        @Override
    public String toString() {
        String status = isActive() ? "ACTIVE (due " + dueDate + ")" : "RETURNED (" + returnDate + ")";
        return String.format("%s | ISBN %s | %s | %s", loanId, isbn, branch, status);
    }

}

