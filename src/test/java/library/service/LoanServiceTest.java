package library.service;

import library.model.Author;
import library.model.Book;
import library.model.Copy;
import library.model.Member;
import library.model.Reservation;

import library.model.StudentMember;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanServiceTest {

    private Catalog catalog;
    private MemberRegistry registry;
    private FakeMailer mailer;
    private TestClock clock;

    private Book book;
    private Copy copy;
    private StudentMember member;

    private LoanService service;

    @BeforeEach
    void setUp() {

        catalog = new Catalog();
        registry = new MemberRegistry();
        mailer = new FakeMailer();

        clock = new TestClock("2026-12-01T00:00:00Z");

        Author author = new Author("Author Name");

        book = new Book("ISBN1", "Java Book", 2024, author);

        catalog.addBook(book);

        copy = new Copy("C001", book);

        catalog.addCopy(copy);

        member = new StudentMember(
                "M001",
                "Student",
                "student@email.com",
                "Third Year"
        );

        registry.register(member);

        service = new LoanService(
                catalog,
                registry,
                mailer,
                clock
        );
    }

    @Test
    void loanShouldBeDueAfter14Days() {

        var loan = service.lendCopy("M001", "C001");

        assertEquals(
                LocalDate.of(2026, 12, 15),
                loan.getDueDate()
        );
    }

    @Test
    void unknownMemberShouldBeRefused() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.lendCopy("UNKNOWN", "C001")
        );
    }

    @Test
    void lateReturnShouldSuspendMemberForSevenDays() {

        service.lendCopy("M001", "C001");

        clock.advanceDays(20);

        service.returnCopy("C001");

        assertTrue(
                member.isSuspended(LocalDate.of(2026, 12, 21))
        );

        assertFalse(
                member.isSuspended(LocalDate.of(2026, 12, 28))
        );
    }

    @Test
    void returnOnDueDateShouldNotSuspendMember() {

        service.lendCopy("M001", "C001");

        clock.advanceDays(14);

        service.returnCopy("C001");

        assertFalse(
                member.isSuspended(LocalDate.of(2026, 12, 15))
        );
    }

    @Test
    void returnShouldNotifyFirstWaitingMember() {

        StudentMember waitingMember = new StudentMember(
                "M002",
                "Waiting Student",
                "waiting@email.com",
                "Second Year"
        );

        registry.register(waitingMember);

        service.lendCopy("M001", "C001");

        Reservation reservation = waitingMember.reserve(
                book,
                LocalDate.of(2026, 12, 2)
        );

        clock.advanceDays(5);

        service.returnCopy("C001");

        assertEquals(
                "available:M002",
                mailer.messages.get(0)
        );

        assertEquals(
                library.model.ReservationStatus.AVAILABLE,
                reservation.getStatus()
        );
    }
}