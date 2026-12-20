
package com.airtribe.library.model;

import com.airtribe.library.exception.LibraryException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Patron {
    public enum MembershipType { STANDARD, STUDENT }

    private final String id;
    private String name;
    private String email;
    private MembershipType membershipType;
    private final List<LoanRecord> borrowingHistory = new ArrayList<>();

    public Patron(String id, String name, String email, MembershipType membershipType) {
        this.id = Book.requireText(id, "Patron ID");
        setName(name);
        setEmail(email);
        this.membershipType = Objects.requireNonNull(membershipType, "Membership type required");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public MembershipType getMembershipType() { return membershipType; }

    public void setName(String name) { this.name = Book.requireText(name, "Name"); }

    public void setEmail(String email) {
        String cleaned = Book.requireText(email, "Email");
        if (!cleaned.matches("[^\\s@]+@[^\\s@]+\\.[A-Za-z]{2,}")) {
            throw new LibraryException("Invalid email: " + email);
        }
        this.email = cleaned;
    }

    public void addLoan(LoanRecord record) {
        borrowingHistory.add(record);
    }

    public List<LoanRecord> getBorrowingHistory() {
        return Collections.unmodifiableList(borrowingHistory);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Patron && id.equals(((Patron) o).id));
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | loans=%d", id, name, membershipType, borrowingHistory.size());
    }
}

