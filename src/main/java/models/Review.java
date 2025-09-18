package models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@Getter
@Setter
public class Review {
    public Long id;
    public Long userId;
    public Book book;
    public int rating;
    public String comment;
    public LocalDateTime createdAt;
}