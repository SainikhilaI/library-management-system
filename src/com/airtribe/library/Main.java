// src/com/airtribe/library/Main.java
package com.airtribe.library;

import com.airtribe.library.exception.LibraryException;
import com.airtribe.library.model.Book;
import com.airtribe.library.model.LoanRecord;
import com.airtribe.library.model.Patron;
import com.airtribe.library.service.LibraryService;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public final class Main {
    public static void main(String[] args) {
        LibraryService service = new LibraryService();
        service.addBook(new Book("9780134685991", "Effective Java", "Joshua Bloch", "Java", 2018, "MAIN", 1));
        service.addBook(new Book("9780132350884", "Clean Code", "Robert C. Martin", "Java", 2008, "NORTH", 2));
        service.addPatron(new Patron("P1", "Asha", "asha@example.com", Patron.MembershipType.STUDENT));
        service.addPatron(new Patron("P2", "Ravi", "ravi@example.com", Patron.MembershipType.STANDARD));

        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n1 List | 2 Search | 3 Checkout | 4 Return | 5 Reserve | 6 Transfer | 7 Recommend"
                        + " | 8 Add Book | 9 Add Patron | 10 Patrons | 11 History | 0 Exit");
                System.out.print("> ");
                String op = sc.nextLine().trim();
                try {
                    switch (op) {
                        case "1":
                            printBooks(service.listBooks());
                            break;
                        case "2":
                            System.out.print("Query (ISBN/title/author/genre): ");
                            printBooks(service.searchBooks(sc.nextLine()));
                            break;
                        case "3":
                            System.out.print("ISBN: ");
                            String isbn = sc.nextLine();
                            System.out.print("Patron ID: ");
                            String pid = sc.nextLine();
                            System.out.print("Branch: ");
                            String br = sc.nextLine();
                            LoanRecord loan = service.checkout(isbn, pid, br, LocalDate.now());
                            System.out.println("Loan " + loan.getLoanId() + " due " + loan.getDueDate());
                            break;
                        case "4":
                            System.out.print("Loan ID: ");
                            String lid = sc.nextLine();
                            System.out.println("Fine: " + service.returnBook(lid, LocalDate.now().plusDays(15)));
                            break;
                        case "5":
                            System.out.print("ISBN: ");
                            String rIsbn = sc.nextLine();
                            System.out.print("Patron ID: ");
                            String rPid = sc.nextLine();
                            service.reserve(rIsbn, rPid);
                            System.out.println("Reserved.");
                            break;
                        case "6":
                            System.out.print("ISBN: ");
                            String tIsbn = sc.nextLine();
                            System.out.print("From: ");
                            String from = sc.nextLine();
                            System.out.print("To: ");
                            String to = sc.nextLine();
                            service.transferBook(tIsbn, from, to);
                            System.out.println("Transferred.");
                            break;
                        case "7":
                            System.out.print("Patron ID: ");
                            printBooks(service.recommend(sc.nextLine(), 3));
                            break;
                        case "8":
                            System.out.print("ISBN: ");
                            String newIsbn = sc.nextLine();
                            System.out.print("Title: ");
                            String title = sc.nextLine();
                            System.out.print("Author: ");
                            String author = sc.nextLine();
                            System.out.print("Genre: ");
                            String genre = sc.nextLine();
                            System.out.print("Year: ");
                            int year = Integer.parseInt(sc.nextLine().trim());
                            System.out.print("Branch: ");
                            String newBranch = sc.nextLine();
                            System.out.print("Copies: ");
                            int copies = Integer.parseInt(sc.nextLine().trim());
                            Book created = service.createBook(newIsbn, title, author, genre, year, newBranch, copies);
                            System.out.println("Added: " + created);
                            break;
                        case "9":
                            System.out.print("Patron ID: ");
                            String pId = sc.nextLine().trim();
                            System.out.print("Name: ");
                            String pName = sc.nextLine().trim();
                            System.out.print("Email: ");
                            String pEmail = sc.nextLine().trim();
                            System.out.print("Type (STANDARD/STUDENT): ");
                            Patron.MembershipType type = Patron.MembershipType.valueOf(
                                    sc.nextLine().trim().toUpperCase());
                            Patron added = service.addPatron(new Patron(pId, pName, pEmail, type));
                            System.out.println("Registered: " + added);
                            break;
                        case "10":
                            List<Patron> allPatrons = service.listPatrons();
                            if (allPatrons.isEmpty()) {
                                System.out.println("No patrons registered.");
                            } else {
                                allPatrons.forEach(System.out::println);
                            }
                            break;
                        case "11":
                            System.out.print("Patron ID: ");
                            List<LoanRecord> history = service.getPatronHistory(sc.nextLine().trim());
                            if (history.isEmpty()) {
                                System.out.println("No borrowing history for this patron.");
                            } else {
                                history.forEach(System.out::println);
                            }
                            break;
                        case "0":
                            return;
                        default:
                            System.out.println("Choose 0-11.");
                    }
                } catch (NumberFormatException ex) {
                    System.out.println("Enter a valid number for year or copies.");
                } catch (IllegalArgumentException ex) {
                    System.out.println("Invalid membership type. Enter STANDARD or STUDENT.");
                } catch (LibraryException ex) {
                    System.out.println("Error: " + ex.getMessage());
                }
            }
        }
    }

    private static void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books matched.");
        } else {
            books.forEach(System.out::println);
        }
    }
}
