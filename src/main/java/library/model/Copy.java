package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Copy {

    private String inventoryNumber;
    private CopyStatus status;
    private Book book;

    private List<Loan> loans;
    private Loan currentLoan;

    public Copy(String inventoryNumber, Book book) {
        this.inventoryNumber = inventoryNumber;
        this.book = book;
        this.status = CopyStatus.AVAILABLE;
        this.loans = new ArrayList<>();

        book.addCopy(this);
    }

    public boolean isAvailable() {
        return status == CopyStatus.AVAILABLE;
    }

    public Loan getCurrentLoan() {
        return currentLoan;
    }

    void addLoan(Loan loan) {
        loans.add(loan);
        currentLoan = loan;
        status = CopyStatus.BORROWED;
    }

    void closeLoan() {
        currentLoan = null;
        status = CopyStatus.AVAILABLE;
    }

    public void markLost() {
        if (!isAvailable()) {
            throw new IllegalStateException("Copy is not available");
        }

        status = CopyStatus.LOST;
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public CopyStatus getStatus() {
        return status;
    }

    public Book getBook() {
        return book;
    }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    public Reservation firstReservation() {
        return book.firstReservation();
    }
}