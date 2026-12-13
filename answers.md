# Answers to Questions – TP5

**(a) What is the difference between the system sequence diagram of Part A and the diagram of Part B? Which system operation of the SSD does lendCopy implement?**

The system sequence diagram (SSD) shows the interactions between the external actor and the system as a black box. The design sequence diagram shows the internal interactions between objects.

The operation `lendCopy(memberNumber, inventoryNumber)` implements the system operation of registering a loan.

**(b) Why is the clock given to the services instead of calling LocalDate.now() in the classes?**

The clock is given to the services to control the current date during tests. This makes tests predictable and allows us to simulate the passing of days without depending on the real system date.

**(c) Why is notifyAvailable drawn as an asynchronous message? How could it really be asynchronous in Java?**

It is asynchronous because the service does not need to wait for the notification to finish before continuing its work.

In Java, it could be implemented using a separate thread or an ExecutorService.

**(d) In return-copy.puml, how does LoanService reach the member? Which dependency does this create?**

LoanService reaches the member through the current loan using `getMember()`.

This creates a dependency between LoanService and Member, through Loan.

**(e) Why does reserve return an Optional<Reservation> rather than a String, as in TD 5, or null?**

Optional<Reservation> clearly represents the possible absence of a reservation.

It is safer than returning null and provides the reservation object directly instead of returning a String message.

**(f) Why do the tests use FakeMailer rather than ConsoleMailer?**

FakeMailer records messages instead of sending or printing real messages.

It allows us to check notifications and confirmations during tests without depending on the console or external services.

**(g) What is missing so that the returned copy is really kept aside for the member who reserved the book, as in the state machine of TD 6?**

The system needs an additional mechanism to associate the returned copy with the member who reserved it and prevent other members from borrowing it.

It should also manage a collection period and release the copy if the member does not collect it in time.