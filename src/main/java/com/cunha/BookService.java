package com.cunha;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@ApplicationScoped
public class BookService {

    @Inject
    ObjectMapper objectMapper;

    private final AtomicLong idSeq = new AtomicLong(11);
    private final List<Book> books = new ArrayList<>(seed());

    public List<Book> findAll(String author, String genre, Integer year) {
        return books.stream()
                .filter(b -> author == null || b.author.toLowerCase().contains(author.toLowerCase()))
                .filter(b -> genre == null || b.genre != null && b.genre.equalsIgnoreCase(genre))
                .filter(b -> year == null || b.year == year)
                .collect(Collectors.toList());
    }

    public Book findById(Long id) {
        return books.stream().filter(b -> b.id.equals(id)).findFirst()
                .orElseThrow(() -> new NotFoundException("Book " + id + " not found"));
    }

    public Book create(Book book) {
        book.id = idSeq.getAndIncrement();
        books.add(book);
        return book;
    }

    public Book update(Long id, Book updated) {
        Book existing = findById(id);
        existing.title = updated.title;
        existing.author = updated.author;
        existing.year = updated.year;
        existing.genre = updated.genre;
        existing.isbn = updated.isbn;
        existing.description = updated.description;
        existing.price = updated.price;
        existing.rating = updated.rating;
        return existing;
    }

    public void delete(Long id) {
        books.removeIf(b -> b.id.equals(id));
    }

    public BookStats stats() {
        Map<String, Long> countByGenre = books.stream()
                .filter(b -> b.genre != null)
                .collect(Collectors.groupingBy(b -> b.genre, Collectors.counting()));

        Map<Integer, Long> countByYear = books.stream()
                .collect(Collectors.groupingBy(b -> b.year, Collectors.counting()));

        String mostProlificAuthor = books.stream()
                .collect(Collectors.groupingBy(b -> b.author, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        double avgRating = books.stream()
                .filter(b -> b.rating != null)
                .mapToDouble(b -> b.rating)
                .average()
                .orElse(0.0);

        return new BookStats(books.size(), avgRating, countByGenre, countByYear, mostProlificAuthor);
    }

    public String exportAsJson(List<Book> books) {
        try {
            ObjectMapper mapper = objectMapper.copy().enable(SerializationFeature.INDENT_OUTPUT);
            ArrayNode array = mapper.createArrayNode();
            for (Book book : books) {
                ObjectNode node = mapper.createObjectNode();
                node.put("id", book.id);
                node.put("title", book.title);
                node.put("author", book.author);
                node.put("year", book.year);
                if (book.genre != null) node.put("genre", book.genre);
                if (book.rating != null) node.put("rating", book.rating);
                array.add(node);
            }
            return mapper.writeValueAsString(array);
        } catch (Exception e) {
            throw new RuntimeException("Failed to export books", e);
        }
    }

    public List<Book> importFromJson(String json) {
        try {
            List<Book> imported = objectMapper.readValue(json, new TypeReference<>() {});
            imported.forEach(b -> {
                b.id = idSeq.getAndIncrement();
                books.add(b);
            });
            return imported;
        } catch (Exception e) {
            throw new RuntimeException("Failed to import books", e);
        }
    }

    private static List<Book> seed() {
        List<Book> list = new ArrayList<>();
        long id = 1;
        list.add(book(id++, "Effective Java", "Joshua Bloch", 2018, "Programming", "978-0134685991",
                "Best practices for the Java platform.", new BigDecimal("45.99"), 4.8));
        list.add(book(id++, "Clean Code", "Robert C. Martin", 2008, "Programming", "978-0132350884",
                "A handbook of agile software craftsmanship.", new BigDecimal("35.99"), 4.6));
        list.add(book(id++, "The Pragmatic Programmer", "David Thomas", 2019, "Programming", "978-0135957059",
                "Your journey to mastery.", new BigDecimal("49.99"), 4.7));
        list.add(book(id++, "Java Concurrency in Practice", "Brian Goetz", 2006, "Programming", "978-0321349606",
                "Concurrency patterns and best practices.", new BigDecimal("55.00"), 4.9));
        list.add(book(id++, "Design Patterns", "Gang of Four", 1994, "Architecture", "978-0201633610",
                "Elements of reusable object-oriented software.", new BigDecimal("59.99"), 4.5));
        list.add(book(id++, "Domain-Driven Design", "Eric Evans", 2003, "Architecture", "978-0321125217",
                "Tackling complexity in the heart of software.", new BigDecimal("52.00"), 4.4));
        list.add(book(id++, "Refactoring", "Martin Fowler", 2018, "Programming", "978-0134757599",
                "Improving the design of existing code.", new BigDecimal("47.99"), 4.6));
        list.add(book(id++, "The Clean Coder", "Robert C. Martin", 2011, "Career", "978-0137081073",
                "A code of conduct for professional programmers.", new BigDecimal("29.99"), 4.3));
        list.add(book(id++, "Working Effectively with Legacy Code", "Michael Feathers", 2004, "Programming", "978-0131177055",
                "Techniques for working with untested code.", new BigDecimal("44.00"), 4.5));
        list.add(book(id, "Release It!", "Michael Nygard", 2018, "Architecture", "978-1680502398",
                "Design and deploy production-ready software.", new BigDecimal("39.99"), 4.4));
        return list;
    }

    private static Book book(long id, String title, String author, int year, String genre,
                             String isbn, String description, BigDecimal price, double rating) {
        Book b = new Book();
        b.id = id;
        b.title = title;
        b.author = author;
        b.year = year;
        b.genre = genre;
        b.isbn = isbn;
        b.description = description;
        b.price = price;
        b.rating = rating;
        return b;
    }
}
