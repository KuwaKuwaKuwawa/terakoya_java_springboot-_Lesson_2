package com.example.demo.controller;

import com.example.demo.model.Book;
import com.example.demo.model.BookRequest;
import com.example.demo.service.BookService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BookController {
  private final BookService bookService;

  public BookController(BookService bookService) {
    this.bookService = bookService;
  }

  @GetMapping("/books")
  public List<Book> getBooks() {
    return bookService.getBooks();
  }

  @PostMapping("/books")
  public Book addBook(@RequestBody BookRequest request) {
    return bookService.addBook(request);
  }

  // 書籍の編集
  @PutMapping("/books/{id}")
  public Book updateBook(@PathVariable int id, @RequestBody BookRequest request) {
    return bookService.updateBook(id, request) ? new Book(id, request.getTitle(), request.getAuthor()) : null;
  }

  // 書籍の削除
  @DeleteMapping("/books/{id}")
  public Book deleteBook(@PathVariable int id) {
    return bookService.deleteBook(id);

  }

  // 演習問題1-1：書籍の詳細情報を取得できるエンドポイントの作成
  @GetMapping("/books/{id}")
  public Book getBook(@PathVariable int id) {
    return bookService.getBook(id);
  }

  // 演習問題1-2：著者名で書籍を検索できるエンドポイントを作成
  @GetMapping("/books/search")
  public List<Book> searchBooksByAuthor(@RequestParam String author) {
    return bookService.searchBooksByAuthor(author);
  }
}
