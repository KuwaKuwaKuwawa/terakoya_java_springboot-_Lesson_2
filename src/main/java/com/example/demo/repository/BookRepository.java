package com.example.demo.repository;

import com.example.demo.model.Book;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class BookRepository {
  private static final String URL = "jdbc:sqlite:./books.db";

  public BookRepository() {
    try (Connection conn = DriverManager.getConnection(URL);
        Statement stmt = conn.createStatement()) {
      stmt.executeUpdate("CREATE TABLE IF NOT EXISTS books ("
          + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
          + "title TEXT NOT NULL, author TEXT NOT NULL)");
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public List<Book> findAll() {
    List<Book> books = new ArrayList<>();
    String sql = "SELECT id, title, author FROM books";
    try (Connection conn = DriverManager.getConnection(URL);
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {
      while (rs.next()) {
        books.add(new Book(rs.getInt("id"),
            rs.getString("title"), rs.getString("author")));
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
    return books;
  }

  public Book save(String title, String author) {
    String sql = "INSERT INTO books (title, author) VALUES (?, ?)";
    try (Connection conn = DriverManager.getConnection(URL);
        PreparedStatement ps = conn.prepareStatement(sql,
            Statement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, title);
      ps.setString(2, author);
      ps.executeUpdate();
      try (ResultSet keys = ps.getGeneratedKeys()) {
        if (keys.next()) {
          return new Book(keys.getInt(1), title, author);
        }
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
    return null;
  }

  // 書籍の編集
  public boolean update(int id, String title, String author) {
    String sql = "UPDATE books SET title = ?, author = ? WHERE id = ?";
    try (Connection conn = DriverManager.getConnection(URL);
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, title);
      ps.setString(2, author);
      ps.setInt(3, id);
      return ps.executeUpdate() > 0;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public Book deleteById(int id) {
    try (Connection conn = DriverManager.getConnection(URL);
        PreparedStatement find = conn.prepareStatement(
            "SELECT id, title, author FROM books WHERE id = ?");
        PreparedStatement delete = conn.prepareStatement(
            "DELETE FROM books WHERE id = ?")) {
      find.setInt(1, id);
      Book book;
      try (ResultSet rs = find.executeQuery()) {
        if (!rs.next()) {
          return null;
        }
        book = new Book(rs.getInt("id"), rs.getString("title"), rs.getString("author"));
      }

      delete.setInt(1, id);
      return delete.executeUpdate() > 0 ? book : null;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  // 演習問題1-1：書籍の詳細情報を取得できるエンドポイントの作成
  public Book findById(int id) {
    String sql = "SELECT id, title, author FROM books WHERE id = ?";
    try (Connection conn = DriverManager.getConnection(URL);
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Book(rs.getInt("id"), rs.getString("title"), rs.getString("author"));
        }
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
    return null;
  }

  // 演習問題1-2：著者名で書籍を検索できるエンドポイントを作成
  public List<Book> findByAuthor(String author) {
    List<Book> books = new ArrayList<>();
    String sql = "SELECT id, title, author FROM books WHERE author LIKE ?";
    try (Connection conn = DriverManager.getConnection(URL);
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, "%" + author + "%");
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          books.add(new Book(rs.getInt("id"), rs.getString("title"), rs.getString("author")));
        }
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
    return books;
  }
}
