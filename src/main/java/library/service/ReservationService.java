package library.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

import library.model.Book;
import library.model.Member;
import library.model.Reservation;

public class ReservationService {

    private Catalog catalog;
    private Mailer mailer;
    private Clock clock;

    public ReservationService(
            Catalog catalog,
            Mailer mailer,
            Clock clock) {

        this.catalog = catalog;
        this.mailer = mailer;
        this.clock = clock;
    }

    public Optional<Reservation> reserve(Member member, String isbn) {

        Book book = catalog.findBook(isbn);

        if (book.availableCopies() > 0) {
            return Optional.empty();
        }

        Reservation reservation = member.reserve(
                book,
                LocalDate.now(clock)
        );

        mailer.sendConfirmation(member, book);

        return Optional.of(reservation);
    }
}