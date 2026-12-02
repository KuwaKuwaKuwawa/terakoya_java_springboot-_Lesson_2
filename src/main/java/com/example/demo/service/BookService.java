package com.example.demo.service;

import com.example.demo.model.Book;
import com.example.demo.model.BookRequest;
import com.example.demo.repository.BookRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BookService {
  private final BookRepository bookRepository;

  public BookService(BookRepository bookRepository) {
    this.bookRepository = bookRepository;
  }

  public List<Book> getBooks() {
    return bookRepository.findAll();
  }

  public Book addBook(BookRequest request) {
    return bookRepository.save(request.getTitle(), request.getAuthor());
  }

  // 書籍の編集
  public boolean updateBook(int id, BookRequest request) {
    return bookRepository.update(id, request.getTitle(), request.getAuthor());
  }

  // 書籍の削除
  public Book deleteBook(int id) {
    return bookRepository.deleteById(id);
  }

  // 演習問題1-1：書籍の詳細情報を取得できるエンドポイントの作成
  public Book getBook(int id) {
    return bookRepository.findById(id);
  }

  // 演習問題1-2：著者名で書籍を検索できるエンドポイントを作成
  public List<Book> searchBooksByAuthor(String author) {
    return bookRepository.findByAuthor(author);
  }
}
