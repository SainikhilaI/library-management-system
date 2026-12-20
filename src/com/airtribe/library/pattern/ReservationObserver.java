
package com.airtribe.library.pattern;

import com.airtribe.library.model.Book;
import com.airtribe.library.model.Patron;

@FunctionalInterface
public interface ReservationObserver {
    void onBookAvailable(Book book, Patron patron);
}

