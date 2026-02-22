package streams;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Gatherer;

import static java.util.stream.Collectors.toSet;
import static java.util.stream.Gatherers.windowSliding;

public class Gatherers {

    enum Genre {SCI_FI, FANTASY, HORROR}

    record Book(String title, int pageCount, Genre genre) {
    }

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

    static Set<Book> oneBookPerGenre() {
        return library.stream()
                .gather(Gatherer.ofSequential(
                        HashSet::new,
                        (HashSet<Genre> genres, Book book, Gatherer.Downstream<? super Book> downstream) -> {
                            if (genres.add(book.genre())) {
                                return downstream.push(book);
                            } else {
                                return true;
                            }
                        }))
                .collect(toSet());
    }

    static Set<String> titlesOfLongestBookOfEachGenre() {
        return library.stream()
                .gather(Gatherer.of(
                        HashMap::new,
                        Gatherer.Integrator.ofGreedy((state, book, downstream) -> {
                            state.compute(book.genre(), (k, v) -> v == null || v.pageCount() < book.pageCount() ? book : v);
                            return true;
                        }),
                        (state1, state2) -> {
                            for (var entry : state2.entrySet()) {
                                state1.merge(
                                        entry.getKey(), entry.getValue(),
                                        (book1, book2) -> book1.pageCount() > book2.pageCount() ? book1 : book2);
                            }
                            return state1;
                        },
                        (Map<Genre, Book> state, Gatherer.Downstream<? super Book> downstream) ->
                                state.values().forEach(downstream::push)))
                .map(Book::title)
                .collect(toSet());
    }

    static long adventOfCode2021Day01() {
        // As the submarine drops below the surface of the ocean, it automatically performs a sonar sweep
        // of the nearby sea floor. On a small screen, the sonar sweep report (your puzzle input) appears:
        // each line is a measurement of the sea floor depth as the sweep looks further and further away
        // from the submarine.
        //
        // For example, suppose you had the following report:
        var puzzleInput = """
                199
                200
                208
                210
                200
                207
                240
                269
                260
                263
                """;

        // This report indicates that, scanning outward from the submarine, the sonar sweep found depths
        // of 199, 200, 208, 210, and so on.
        //
        // The first order of business is to figure out how quickly the depth increases,
        // just so you know what you're dealing with - you never know if the keys will get carried into
        // deeper water by an ocean current or a fish or something.
        //
        // To do this, count the number of times a depth measurement increases from the previous measurement.
        // (There is no measurement before the first measurement.)
        // In the example above, the changes are as follows:
        //
        // 199 (N/A - no previous measurement)
        // 200 (increased)
        // 208 (increased)
        // 210 (increased)
        // 200 (decreased)
        // 207 (increased)
        // 240 (increased)
        // 269 (increased)
        // 260 (decreased)
        // 263 (increased)
        return puzzleInput.lines()
                .map(Long::parseLong)
                .gather(windowSliding(2))
                .filter(window -> window.getFirst() < window.getLast())
                .count();
    }

    static void main() {
        IO.println(oneBookPerGenre());
        IO.println(titlesOfLongestBookOfEachGenre());
        IO.println(adventOfCode2021Day01());
    }
}
