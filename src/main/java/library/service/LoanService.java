package library.service;

import java.time.Clock;
import java.time.LocalDate;

import library.model.Copy;
import library.model.Loan;
import library.model.Member;
import library.model.Reservation;

public class LoanService {

    private static final int SUSPENSION_DAYS = 7;

    private Catalog catalog;
    private MemberRegistry registry;
    private Mailer mailer;
    private Clock clock;

    public LoanService(
            Catalog catalog,
            MemberRegistry registry,
            Mailer mailer,
            Clock clock) {

        this.catalog = catalog;
        this.registry = registry;
        this.mailer = mailer;
        this.clock = clock;
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    public Loan lendCopy(String memberNumber, String inventoryNumber) {

        Member member = registry.find(memberNumber);

        Copy copy = catalog.findCopy(inventoryNumber);

        return member.borrow(copy, today());
    }

    public void returnCopy(String inventoryNumber) {

        Copy copy = catalog.findCopy(inventoryNumber);

        Loan loan = copy.getCurrentLoan();

        if (loan == null) {
            throw new IllegalStateException("Copy has no active loan");
        }

        LocalDate today = today();

        loan.close(today);

        if (loan.isLate(today)) {
            loan.getMember().suspend(
                    today.plusDays(SUSPENSION_DAYS)
            );
        }

        Reservation reservation = copy.firstReservation();

        if (reservation != null) {
            reservation.copyReturned();
            mailer.notifyAvailable(reservation);
        }
    }
}