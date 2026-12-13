package library.model;

import java.time.LocalDate;

public class Loan {

    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    private Member member;
    private Copy copy;

    Loan(Member member, Copy copy, LocalDate loanDate) {
        this.member = member;
        this.copy = copy;
        this.loanDate = loanDate;
        this.dueDate = loanDate.plusDays(14);

        member.addLoan(this);
        copy.addLoan(this);
    }

    public void close(LocalDate date) {
        if (returnDate != null) {
            throw new IllegalStateException("Loan is already closed");
        }

        returnDate = date;
        copy.closeLoan();
    }

    public boolean isLate(LocalDate today) {
        return today.isAfter(dueDate)
                && (returnDate == null || returnDate.isAfter(dueDate));
    }

    boolean isActive() {
        return returnDate == null;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public Member getMember() {
        return member;
    }

    public Copy getCopy() {
        return copy;
    }
}