package com.epam.rd.autocode.spring.project.mapper;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.BookItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookItemMapper {

    public BookItemDTO toDTO(BookItem bookItem) {
        String bookName = bookItem.getBook() != null ? bookItem.getBook().getName() : null;
        return new BookItemDTO(bookName, bookItem.getQuantity());
    }

    public BookItem toEntity(BookItemDTO bookItemDTO) {
        BookItem bookItem = new BookItem();
        bookItem.setQuantity(bookItemDTO.getQuantity());

        if (bookItemDTO.getBookName() != null) {
            Book book = new Book();
            book.setName(bookItemDTO.getBookName());
            bookItem.setBook(book);
        }

        return bookItem;
    }
}
