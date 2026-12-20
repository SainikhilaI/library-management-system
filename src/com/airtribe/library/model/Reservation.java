
package com.airtribe.library.model;

import java.time.Instant;

public final class Reservation {
    private final String patronId;
    private final String isbn;
    private final Instant reservedAt = Instant.now();

    public Reservation(String patronId, String isbn) {
        this.patronId = patronId;
        this.isbn = isbn;
    }

    public String getPatronId() { return patronId; }
    public String getIsbn() { return isbn; }
    public Instant getReservedAt() { return reservedAt; }
}
