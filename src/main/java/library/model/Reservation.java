package library.model;

import java.time.LocalDate;

public class Reservation {

    private Member member;
    private Book book;
    private LocalDate date;
    private ReservationStatus status;

    public Reservation(Member member, Book book, LocalDate date) {
        this.member = member;
        this.book = book;
        this.date = date;
        this.status = ReservationStatus.WAITING;

        member.addReservation(this);
        book.addReservation(this);
    }

    public void copyReturned() {
        if (status == ReservationStatus.WAITING) {
            status = ReservationStatus.AVAILABLE;
        }
    }

    public void cancel() {
        if (isOpen()) {
            status = ReservationStatus.CANCELLED;
        }
    }

    public void fulfill() {
        if (status == ReservationStatus.AVAILABLE) {
            status = ReservationStatus.FULFILLED;
        }
    }

    public boolean isOpen() {
        return status == ReservationStatus.WAITING
                || status == ReservationStatus.AVAILABLE;
    }

    public Member getMember() {
        return member;
    }

    public Book getBook() {
        return book;
    }

    public LocalDate getDate() {
        return date;
    }

    public ReservationStatus getStatus() {
        return status;
    }
}