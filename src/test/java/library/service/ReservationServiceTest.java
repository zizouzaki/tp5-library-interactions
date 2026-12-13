package library.service;

import library.model.Author;
import library.model.Book;
import library.model.Copy;
import library.model.StudentMember;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ReservationServiceTest {

    private Catalog catalog;
    private FakeMailer mailer;
    private TestClock clock;

    private Book book;
    private Copy copy;

    private StudentMember member;
    private StudentMember otherMember;

    private ReservationService reservationService;

    @BeforeEach
    void setUp() {

        catalog = new Catalog();
        mailer = new FakeMailer();

        clock = new TestClock("2026-12-01T00:00:00Z");

        Author author = new Author("Author Name");

        book = new Book("ISBN1", "Java Book", 2024, author);

        catalog.addBook(book);

        copy = new Copy("C001", book);

        catalog.addCopy(copy);

        member = new StudentMember(
                "M001",
                "Student One",
                "one@email.com",
                "Third Year"
        );

        otherMember = new StudentMember(
                "M002",
                "Student Two",
                "two@email.com",
                "Second Year"
        );

        reservationService = new ReservationService(
                catalog,
                mailer,
                clock
        );
    }

    @Test
    void noReservationWhenCopyIsAvailable() {

        Optional<library.model.Reservation> result =
                reservationService.reserve(member, "ISBN1");

        assertTrue(result.isEmpty());

        assertTrue(mailer.messages.isEmpty());
    }

    @Test
    void reservationAndConfirmationWhenAllCopiesAreBorrowed() {

        member.borrow(
                copy,
                LocalDate.of(2026, 12, 1)
        );

        var result = reservationService.reserve(
                otherMember,
                "ISBN1"
        );

        assertTrue(result.isPresent());

        assertEquals(
                "confirmation:M002:ISBN1",
                mailer.messages.get(0)
        );
    }

    @Test
    void secondReservationOfSameBookShouldBeRefused() {

        member.borrow(
                copy,
                LocalDate.of(2026, 12, 1)
        );

        reservationService.reserve(member, "ISBN1");

        assertThrows(
                IllegalStateException.class,
                () -> reservationService.reserve(member, "ISBN1")
        );
    }

    @Test
    void borrowingReservedBookShouldFulfillReservation() {

        member.borrow(
                copy,
                LocalDate.of(2026, 12, 1)
        );

        var result = reservationService.reserve(
                otherMember,
                "ISBN1"
        );

        var reservation = result.orElseThrow();

        reservation.copyReturned();

        Copy secondCopy = new Copy("C002", book);

        otherMember.borrow(
                secondCopy,
                LocalDate.of(2026, 12, 5)
        );

        assertEquals(
                library.model.ReservationStatus.FULFILLED,
                reservation.getStatus()
        );
    }
}