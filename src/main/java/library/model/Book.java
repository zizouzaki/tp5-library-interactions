package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Book {

    private String isbn;
    private String title;
    private int year;

    private List<Author> authors;
    private List<Copy> copies;
    private List<Reservation> reservations;

    public Book(String isbn, String title, int year, Author author) {
        this.isbn = isbn;
        this.title = title;
        this.year = year;

        this.authors = new ArrayList<>();
        this.copies = new ArrayList<>();
        this.reservations = new ArrayList<>();

        addAuthor(author);
    }

    public void addAuthor(Author author) {
        if (!authors.contains(author)) {
            authors.add(author);
            author.addBook(this);
        }
    }

    void addCopy(Copy copy) {
        copies.add(copy);
    }

    void addReservation(Reservation reservation) {
        reservations.add(reservation);

        reservations.sort((r1, r2) ->
                r1.getDate().compareTo(r2.getDate()));
    }

    public Reservation firstReservation() {
        for (Reservation reservation : reservations) {
            if (reservation.getStatus() == ReservationStatus.WAITING) {
                return reservation;
            }
        }

        return null;
    }

    public int availableCopies() {
        int count = 0;

        for (Copy copy : copies) {
            if (copy.isAvailable()) {
                count++;
            }
        }

        return count;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    public List<Author> getAuthors() {
        return Collections.unmodifiableList(authors);
    }

    public List<Copy> getCopies() {
        return Collections.unmodifiableList(copies);
    }

    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }
}