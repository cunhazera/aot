package com.cunha;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class BookSearchIndex {

    @Inject
    BookService bookService;

    private final Map<String, Set<Long>> invertedIndex = new HashMap<>();
    private final Map<String, Double> idfScores = new HashMap<>();

    @PostConstruct
    void build() {
        List<Book> all = bookService.findAll(null, null, null);

        for (Book book : all) {
            index(book.id, tokenize(book.title));
            index(book.id, tokenize(book.author));
            if (book.description != null) index(book.id, tokenize(book.description));
            if (book.genre != null)       index(book.id, tokenize(book.genre));
        }

        int docCount = all.size();
        invertedIndex.forEach((token, ids) ->
            idfScores.put(token, Math.log((1.0 + docCount) / (1.0 + ids.size())))
        );
    }

    public List<Long> search(String query) {
        Map<Long, Double> scores = new HashMap<>();
        for (String token : tokenize(query)) {
            double idf = idfScores.getOrDefault(token, 0.0);
            invertedIndex.getOrDefault(token, Set.of())
                    .forEach(id -> scores.merge(id, idf, Double::sum));
        }
        return scores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private void index(Long bookId, List<String> tokens) {
        for (String token : tokens)
            invertedIndex.computeIfAbsent(token, k -> new HashSet<>()).add(bookId);
    }

    private List<String> tokenize(String text) {
        if (text == null) return List.of();
        return Arrays.stream(text.toLowerCase().split("[^a-z0-9]+"))
                .filter(t -> t.length() > 2)
                .distinct()
                .collect(Collectors.toList());
    }
}
