

import org.example.Book;
import org.example.BorrowRecord;
import org.example.LibraryService;
import org.example.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class LibraryServiceTest {

    private List<Book> books;
    private List<User> users;
    private LibraryService service;

    private Book b1, b2, b3, b4;
    private User u1, u2;

    @BeforeEach
    void setUp() {
        b1 = new Book("A", "Author1", 1999, 4.5, true);
        b2 = new Book("B", "Author1", 2005, 4.9, true);
        b3 = new Book("C", "Author2", 2001, 3.0, false);
        b4 = new Book("D", "Author2", 2010, 4.9, true);

        books = new ArrayList<>(List.of(b1, b2, b3, b4));

        BorrowRecord r1 = new BorrowRecord(b1,
                LocalDate.of(2024, 5, 1), null);
        BorrowRecord r2 = new BorrowRecord(b2,
                LocalDate.of(2024, 5, 3), LocalDate.of(2024, 5, 10));
        BorrowRecord r3 = new BorrowRecord(b4,
                LocalDate.of(2024, 5, 7), null);


        u1 = new User("Ali", 20, new ArrayList<>(List.of(r1, r2)));
        u2 = new User("Veli", 22, new ArrayList<>(List.of(r3)));

        users = new ArrayList<>(List.of(u1, u2));

        service = new LibraryService(books, users);
    }


    @Test
    void testFindRecommendedBookForUser() {
        Optional<Book> result = service.findRecommendedBookForUser(u1);

        assertTrue(result.isPresent());
        assertEquals("B", result.get().getTitle());
    }

    @Test
    void testFindRecommendedBookForUser_noHistory() {
        User empty = new User("Test", 19, new ArrayList<>());
        assertTrue(service.findRecommendedBookForUser(empty).isEmpty());
    }

    @Test
    void testFindRecommendedBookForUser_noAvailableBooks() {
        b1.setAvailable(false);
        b2.setAvailable(false);


        Optional<Book> result = service.findRecommendedBookForUser(u1);
        assertTrue(result.isEmpty());
    }


    @Test
    void testUniqueAuthorsRead() {
        Set<String> expected = Set.of("Author1", "Author2");

        Set<String> computed = users.stream()
                .flatMap(u -> u.getBorrowHistory().stream())
                .map(r -> r.getBook().getAuthor())
                .collect(java.util.stream.Collectors.toSet());

        assertEquals(expected, computed);
    }


    @Test
    void testFindTopReaderOfMonth() {
        Optional<User> result = service.findTopReaderOfMonth(5, 2024);

        assertTrue(result.isPresent());
        assertEquals("Ali", result.get().getName());
    }

    @Test
    void testFindTopReaderOfMonth_empty() {
        Optional<User> result = service.findTopReaderOfMonth(1, 1990);
        assertTrue(result.isEmpty());
    }
}