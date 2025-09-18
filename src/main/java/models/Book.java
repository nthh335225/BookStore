package models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@AllArgsConstructor
@Getter
@Setter
public class Book {
    public Long id;
    public String title;
    public String author;
    public String publisher;
    public String isbn;
    public double price;
    public int stockQuantity;
    public String description;
    public Category category;

    public Book() {

    }
}
