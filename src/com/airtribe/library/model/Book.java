// src/com/airtribe/library/model/Book.java
package com.airtribe.library.model;

import com.airtribe.library.exception.LibraryException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class Book {
    private final String isbn;
    private String title;
    private String author;
    private String genre;
    private int publicationYear;
    private final Map<String, Integer> copiesByBranch = new HashMap<>();

    public Book(String isbn, String title, String author, String genre, int publicationYear,
                String branch, int copies) {
        this.isbn = normalizeIsbn(isbn);
        setTitle(title);
        setAuthor(author);
        setGenre(genre);
        setPublicationYear(publicationYear);
        addCopies(branch, copies);
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getGenre() { return genre; }
    public int getPublicationYear() { return publicationYear; }

    public void setTitle(String title) { this.title = requireText(title, "Title"); }
    public void setAuthor(String author) { this.author = requireText(author, "Author"); }
    public void setGenre(String genre) { this.genre = requireText(genre, "Genre"); }

    public void setPublicationYear(int year) {
        int maxYear = LocalDate.now().getYear() + 1;
        if (year < 1000 || year > maxYear) {
            throw new LibraryException("Invalid publication year: " + year);
        }
        this.publicationYear = year;
    }

    public Map<String, Integer> getCopiesByBranch() {
        return Collections.unmodifiableMap(copiesByBranch);
    }

    public int availableAt(String branch) {
        return copiesByBranch.getOrDefault(normalizeBranch(branch), 0);
    }

    public int totalAvailable() {
        return copiesByBranch.values().stream().mapToInt(Integer::intValue).sum();
    }

    public void addCopies(String branch, int count) {
        if (count <= 0) {
            throw new LibraryException("Copies must be positive.");
        }
        copiesByBranch.merge(normalizeBranch(branch), count, Integer::sum);
    }

    public void checkout(String branch) {
        String key = normalizeBranch(branch);
        int current = copiesByBranch.getOrDefault(key, 0);
        if (current <= 0) {
            throw new LibraryException("No copies of '" + title + "' available at " + key);
        }
        copiesByBranch.put(key, current - 1);
    }

    public void returnCopy(String branch) {
        copiesByBranch.merge(normalizeBranch(branch), 1, Integer::sum);
    }

    public void transfer(String fromBranch, String toBranch) {
        String src = normalizeBranch(fromBranch);
        String dst = normalizeBranch(toBranch);
        if (src.equals(dst)) {
            throw new LibraryException("Source and destination branches must differ.");
        }
        checkout(src);
        returnCopy(dst);
    }

    public static String normalizeIsbn(String isbn) {
        String cleaned = requireText(isbn, "ISBN").replace("-", "").toUpperCase();
        if (!cleaned.matches("(97(8|9))?\\d{9}[\\dX]")) {
            throw new LibraryException("Invalid ISBN: " + isbn);
        }
        return cleaned;
    }

    public static String normalizeBranch(String branch) {
        return requireText(branch, "Branch").toUpperCase();
    }

    public static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new LibraryException(field + " must not be blank.");
        }
        return value.trim();
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Book && isbn.equals(((Book) o).isbn));
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return String.format("%s | %s by %s (%d, %s) | available=%d",
                isbn, title, author, publicationYear, genre, totalAvailable());
    }
}
