package com.epam.rd.autocode.spring.project.repo;

import com.epam.rd.autocode.spring.project.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long>, QuerydslPredicateExecutor<Book> {
    @Query(value = "SELECT b FROM Book b WHERE b.name = :book_name")
    Optional<Book> getBookByName(@Param(value = "book_name") String name);

    @Modifying
    @Query("DELETE FROM BookItem bi WHERE bi.book = :book")
    void deleteBookItemsByBook(@Param("book") Book book);
}

