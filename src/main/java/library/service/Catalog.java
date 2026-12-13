
package library.service;

import library.model.Book;
import library.model.Copy;

import java.util.HashMap;
import java.util.Map;

public class Catalog {

    private Map<String, Book> books = new HashMap<>();
    private Map<String, Copy> copies = new HashMap<>();

    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
    }

    public void addCopy(Copy copy) {
        copies.put(copy.getInventoryNumber(), copy);
    }

    public void addCopy(String isbn, String inventoryNumber) {
        Book book = findBook(isbn);
        Copy copy = new Copy(inventoryNumber, book);
        addCopy(copy);
    }

    public Book findBook(String isbn) {
        Book book = books.get(isbn);

        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }

        return book;
    }

    public Copy findCopy(String inventoryNumber) {
        Copy copy = copies.get(inventoryNumber);

        if (copy == null) {
            throw new IllegalArgumentException("Copy not found");
        }

        return copy;
    }
}
