package com.cunha;

import java.util.Map;

public class BookStats {

    public long total;
    public Double averageRating;
    public Map<String, Long> countByGenre;
    public Map<Integer, Long> countByYear;
    public String mostProlificAuthor;

    public BookStats(long total, Double averageRating, Map<String, Long> countByGenre,
                     Map<Integer, Long> countByYear, String mostProlificAuthor) {
        this.total = total;
        this.averageRating = averageRating;
        this.countByGenre = countByGenre;
        this.countByYear = countByYear;
        this.mostProlificAuthor = mostProlificAuthor;
    }
}
