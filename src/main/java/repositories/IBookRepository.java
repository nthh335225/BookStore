package repositories;

import models.Book;

public interface IBookRepository {
    public void update(Book book);
    public Book getBook(Long id);
}
