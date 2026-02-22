package streams;

import java.util.*;
import java.util.function.BinaryOperator;
import java.util.stream.Collector;

import static java.util.Comparator.comparing;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.*;

/**
 * Collectors are a special flavour of the more general {@code reduce}.
 * They handle the situation where a stream needs to be reduced into a
 * mutable collection.
 */
public class Collectors {

    enum Genre {SCI_FI, FANTASY, HORROR}

    record Book(String title, int pageCount, Genre genre) {}

    static Set<Book> library = Set.of(
            new Book("Too Like the Lightning", 450, Genre.SCI_FI),
            new Book("Dawn", 400, Genre.SCI_FI),
            new Book("IT", 600, Genre.HORROR),
            new Book("The Hobbit", 300, Genre.FANTASY),
            new Book("Leviathan Wakes", 500, Genre.SCI_FI),
            new Book("The Stand", 700, Genre.FANTASY),
            new Book("The Shining", 650, Genre.HORROR),
            new Book("The Forever War", 250, Genre.SCI_FI),
            new Book("A Game of Thrones", 550, Genre.FANTASY));

    static Set<Book> scienceFictionBooks() {
        return library.stream()
                .filter(book -> book.genre == Genre.SCI_FI)
                .collect(toSet());
    }

    static SequencedSet<Book> scienceFictionBooksSortedByName() {
        return library.stream()
                .filter(book -> book.genre == Genre.SCI_FI)
                .sorted(comparing(Book::title))
                .collect(toCollection(LinkedHashSet::new));
    }

    static Map<Genre, Book> longestBookOfEachGenre() {
        return library.stream()
                .collect(toMap(Book::genre, identity(), BinaryOperator.maxBy(comparing(Book::pageCount))));
    }

    static Map<Genre, Integer> totalPagesByGenre() {
        return library.stream()
                .collect(groupingBy(Book::genre, summingInt(Book::pageCount)));
    }

    static Map<Genre, IntSummaryStatistics> pageCountStatsByGenre() {
        return library.stream()
                .collect(groupingBy(Book::genre, summarizingInt(Book::pageCount)));
    }

    static Map<Genre, Set<Book>> booksLongerThan500PagesByGenre() {
        return library.stream()
                .collect(groupingBy(Book::genre, filtering(book -> book.pageCount() > 500, toSet())));
    }

    static Map<Genre, Set<String>> titlesOfBooksLongerThan500PagesByGenre() {
        return library.stream()
                .collect(groupingBy(
                        Book::genre,
                        filtering(book -> book.pageCount() > 500,
                                mapping(Book::title, toSet()))));
    }

    record LibraryStatistics(Genre preferredGenre, Book longestBook, Book shortestBook) {}

    static LibraryStatistics generateLibraryStatistics() {
        class LibraryStatsAccumulator {
            final Map<Genre, Set<Book>> booksByGenre = new HashMap<>();
            Book longestBook;
            Book shortestBook;
        }
        return library.stream()
                .sorted(comparing(Book::pageCount))
                .collect(Collector.of(
                        LibraryStatsAccumulator::new,
                        (acc, book) -> {
                            acc.booksByGenre.computeIfAbsent(book.genre(), k -> new HashSet<>()).add(book);

                            if (acc.longestBook == null || acc.longestBook.pageCount < book.pageCount) {
                                acc.longestBook = book;
                            }

                            if (acc.shortestBook == null || acc.shortestBook.pageCount > book.pageCount) {
                                acc.shortestBook = book;
                            }
                        },
                        (acc1, acc2) -> {
                            for (var entry : acc2.booksByGenre.entrySet()) {
                                acc1.booksByGenre.merge(
                                        entry.getKey(), entry.getValue(),
                                        (books1, books2) -> {
                                            books1.addAll(books2);
                                            return books1;
                                        });
                            }

                            if (acc1.longestBook == null || acc1.longestBook.pageCount < acc2.longestBook.pageCount) {
                                acc1.longestBook = acc2.longestBook;
                            }

                            if (acc1.shortestBook == null || acc1.shortestBook.pageCount > acc2.shortestBook.pageCount) {
                                acc1.shortestBook = acc2.shortestBook;
                            }

                            return acc1;
                        },
                        acc -> {
                            var prefGenre = acc.booksByGenre.entrySet().stream()
                                    .max(comparing(entry -> entry.getValue().size()))
                                    .map(Map.Entry::getKey)
                                    .orElse(null);
                            return new LibraryStatistics(prefGenre, acc.longestBook, acc.shortestBook);
                        }));
    }

    static void main() {
        IO.println(scienceFictionBooks());
        IO.println(scienceFictionBooksSortedByName());
        IO.println(longestBookOfEachGenre());
        IO.println(totalPagesByGenre());
        IO.println(pageCountStatsByGenre());
        IO.println(booksLongerThan500PagesByGenre());
        IO.println(titlesOfBooksLongerThan500PagesByGenre());
        IO.println(generateLibraryStatistics());
    }
}
