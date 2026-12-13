package library.service;

import library.model.Book;
import library.model.Member;
import library.model.Reservation;

public class ConsoleMailer implements Mailer {

    @Override
    public void sendConfirmation(Member member, Book book) {
        System.out.println(
                "Reservation confirmation for "
                        + member.getName()
                        + " - "
                        + book.getTitle()
        );
    }

    @Override
    public void notifyAvailable(Reservation reservation) {
        System.out.println(
                "Book available for "
                        + reservation.getMember().getName()
        );
    }
}