package com.cunha;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class BookAnalyticsEngine {

    @Inject
    BookService bookService;

    private Map<String, Double> genreAvgRating;
    private Map<String, Long> authorBookCount;
    private Map<String, BigDecimal> genreAvgPrice;
    private List<Double> ratingPercentiles;
    private Map<String, Map<String, Long>> genreCoOccurrence;

    @PostConstruct
    void compute() {
        List<Book> all = bookService.findAll(null, null, null);

        genreAvgRating = all.stream()
                .filter(b -> b.genre != null && b.rating != null)
                .collect(Collectors.groupingBy(b -> b.genre,
                        Collectors.averagingDouble(b -> b.rating)));

        authorBookCount = all.stream()
                .collect(Collectors.groupingBy(b -> b.author, Collectors.counting()));

        genreAvgPrice = all.stream()
                .filter(b -> b.genre != null && b.price != null)
                .collect(Collectors.groupingBy(b -> b.genre,
                        Collectors.collectingAndThen(Collectors.toList(),
                            books -> books.stream()
                                .map(b -> b.price)
                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                                .divide(BigDecimal.valueOf(books.size()), 2, RoundingMode.HALF_UP))));

        List<Double> sorted = all.stream()
                .filter(b -> b.rating != null)
                .map(b -> b.rating)
                .sorted()
                .collect(Collectors.toList());
        ratingPercentiles = percentiles(sorted, 10, 25, 50, 75, 90, 95, 99);

        List<String> genres = all.stream()
                .filter(b -> b.genre != null)
                .map(b -> b.genre).distinct().collect(Collectors.toList());
        genreCoOccurrence = new LinkedHashMap<>();
        for (String g1 : genres) {
            Map<String, Long> row = new LinkedHashMap<>();
            for (String g2 : genres) {
                long shared = all.stream()
                        .filter(b -> g1.equals(b.genre) || g2.equals(b.genre)).count();
                row.put(g2, shared);
            }
            genreCoOccurrence.put(g1, row);
        }
    }

    public Map<String, Object> summary() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("genreAvgRating", genreAvgRating);
        out.put("authorBookCount", authorBookCount);
        out.put("genreAvgPrice", genreAvgPrice);
        out.put("ratingPercentiles", ratingPercentiles);
        out.put("genreCoOccurrence", genreCoOccurrence);
        return out;
    }

    private List<Double> percentiles(List<Double> sorted, int... ps) {
        List<Double> result = new ArrayList<>();
        for (int p : ps) {
            if (sorted.isEmpty()) { result.add(0.0); continue; }
            int idx = Math.max(0, (int) Math.ceil(p / 100.0 * sorted.size()) - 1);
            result.add(sorted.get(idx));
        }
        return result;
    }
}
