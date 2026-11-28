package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.mapper.BookMapper;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.QBook;
import com.epam.rd.autocode.spring.project.querydsl.QPredicate;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;

import com.epam.rd.autocode.spring.project.service.filters.BookFilter;
import com.querydsl.core.types.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    @Transactional(readOnly=true)
    @Override
    public List<BookDTO> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(bookMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly=true)
    @Override
    public BookDTO getBookByName(String name) {
        return bookRepository.getBookByName(name)
                .map(bookMapper::toDTO)
                .orElseThrow(() -> new NotFoundException("Book with name " + name + " not found"));
    }

    @Transactional
    @Override
    public BookDTO updateBookByName(String name, BookDTO book) {
        Book existingBook = bookRepository.getBookByName(name)
                .orElseThrow(() -> new NotFoundException("Book with name " + name + " not found"));

        existingBook.setName(book.getName());
        existingBook.setGenre(book.getGenre());
        existingBook.setAgeGroup(book.getAgeGroup());
        existingBook.setPrice(book.getPrice());
        existingBook.setPublicationDate(book.getPublicationDate());
        existingBook.setAuthor(book.getAuthor());
        existingBook.setPages(book.getPages());
        existingBook.setCharacteristics(book.getCharacteristics());
        existingBook.setDescription(book.getDescription());
        existingBook.setLanguage(book.getLanguage());

        return bookMapper.toDTO(bookRepository.save(existingBook));
    }

    @Transactional
    @Override
    public void deleteBookByName(String name) {
        Book book = bookRepository.getBookByName(name)
                .orElseThrow(() -> new NotFoundException("Book with name " + name + " not found"));
        bookRepository.deleteBookItemsByBook(book);
        bookRepository.delete(book);
    }

    @Transactional
    @Override
    public BookDTO addBook(BookDTO book) {
        if (bookRepository.getBookByName(book.getName()).isPresent()) {
            throw new AlreadyExistException("Book with name " + book.getName() + " already exists");
        }
        return bookMapper.toDTO(bookRepository.save(bookMapper.toEntity(book)));
    }

    @Transactional(readOnly = true)
    public Page<BookDTO> getAllPagedAndFiltered(BookFilter bookFilter, Pageable pageable) {
        QBook qBook = QBook.book;
        Predicate predicate = QPredicate.builder()
                .append(bookFilter.ageGroup(), qBook.ageGroup::eq)
                .append(bookFilter.author(), qBook.author::containsIgnoreCase)
                .append(bookFilter.language(), qBook.language::eq)
                .append(bookFilter.genre(), qBook.genre::containsIgnoreCase)
                .append(bookFilter.name(), qBook.name::containsIgnoreCase)
                .append(bookFilter.pagesFrom(), qBook.pages::goe)
                .append(bookFilter.pagesTo(), qBook.pages::loe)
                .append(bookFilter.priceFrom(), qBook.price::goe)
                .append(bookFilter.priceTo(), qBook.price::loe)
                .append(bookFilter.characteristics(), qBook.characteristics::containsIgnoreCase)
                .append(bookFilter.description(), qBook.description::containsIgnoreCase)
                .buildAnd();

        Page<Book> books = (predicate != null)
                ? bookRepository.findAll(predicate, pageable)
                : bookRepository.findAll(pageable);

        return books.map(bookMapper::toDTO);
    }
}
