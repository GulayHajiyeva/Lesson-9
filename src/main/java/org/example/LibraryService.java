package org.example;

import java.util.*;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.filtering;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;

public class LibraryService {
    private List<Book> books;
    private List<User> users;

    public LibraryService(List<Book> books, List<User> users) {
        this.books = books;
        this.users = users;
    }


    public void sortBooks() {
        books.stream()
                .sorted(
                        Comparator.comparing(Book::getRating).reversed()
                                .thenComparing(Book::getYear)
                                .thenComparing(Book::getTitle)
                )
                .forEach(System.out::println);
    }


    public void analyzeLibrary() {
        double avgRating = books.stream()
                .mapToDouble(Book::getRating)
                .average()
                .orElse(0);
        System.out.println("Reytinq ortalamasi: " + avgRating);


        List<Book> availableAfter2000 = books.stream()
                .filter(b -> b.getYear() > 2000 && b.isAvailable())
                .collect(toList());
        System.out.println("2000den sonrakilar: " + availableAfter2000);

        // 3. Most borrowed book
        Map<String, Long> borrowCount = users.stream()
                .flatMap(u -> u.getBorrowHistory().stream())
                .collect(groupingBy(r -> r.getBook().getTitle(), counting()));

        borrowCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresent(e -> System.out.println("En cox goturulen: " + e.getKey() + " (" + e.getValue() + " times)"));

        System.out.println("Hazirda oxunan:");
        Map<String, List<Book>> current = users.stream()
                .collect(toMap(
                        User::getName,
                        u -> u.getBorrowHistory().stream()
                                .filter(r -> r.getReturnedDate() == null)
                                .map(BorrowRecord::getBook)
                                .collect(toList())
                ));
        current.forEach((k, v) -> System.out.println(k + " -> " + v));


        System.out.println("1950den sonrakilar muellifler uzre:");
        Map<String, List<Book>> byAuthor = books.stream()
                .collect(groupingBy(
                        Book::getAuthor,
                        filtering(b -> b.getYear() > 1950, toList())
                ));
        byAuthor.forEach((a, list) -> System.out.println(a + " -> " + list));
    }


    public Optional<Book> findRecommendedBookForUser(User user) {
        if (user.getBorrowHistory() == null || user.getBorrowHistory().isEmpty())
            return Optional.empty();

        String topAuthor = user.getBorrowHistory().stream()
                .collect(groupingBy(r -> r.getBook().getAuthor(), counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        if (topAuthor == null) return Optional.empty();

        return books.stream()
                .filter(b -> b.getAuthor().equals(topAuthor))
                .filter(Book::isAvailable)
                .max(Comparator.comparing(Book::getRating));
    }



    public void uniqueAuthorsRead() {
        Set<String> authors = users.stream()
                .flatMap(u -> u.getBorrowHistory().stream())
                .map(r -> r.getBook().getAuthor())
                .collect(toSet());
        System.out.println("Muellifler " + authors);
    }


    public Optional<User> findTopReaderOfMonth(int month, int year) {

        // Hər user üçün həmin ayda borrow sayını hesablayırıq
        Map<User, Long> counts = new HashMap<>();

        for (User u : users) {
            long c = u.getBorrowHistory().stream()
                    .filter(r -> r.getBorrowedDate().getMonthValue() == month &&
                            r.getBorrowedDate().getYear() == year)
                    .count();
            if (c > 0) {
                counts.put(u, c);
            }
        }

        // heç kim borrow etməyibsə → empty
        if (counts.isEmpty()) {
            return Optional.empty();
        }

        // ən çox borrow edən user
        return counts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

}
