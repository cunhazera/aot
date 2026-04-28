package com.cunha;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class Book {

    public Long id;

    @NotBlank
    public String title;

    @NotBlank
    public String author;

    @Min(1000)
    @Max(2100)
    public int year;

    public String genre;
    public String isbn;
    public String description;

    @DecimalMin("0.0")
    @DecimalMax("9999.99")
    public BigDecimal price;

    @DecimalMin("0.0")
    @DecimalMax("5.0")
    public Double rating;
}
