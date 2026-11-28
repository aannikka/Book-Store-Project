package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.mapper.BookMapper;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.filters.BookFilter;
import com.epam.rd.autocode.spring.project.querydsl.QPredicate;
import com.querydsl.core.types.Predicate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.MockedStatic;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookMapper bookMapper;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book sampleBook;
    private BookDTO sampleBookDTO;

    @BeforeEach
    void setUp() {
        sampleBook = Book.builder()
                .id(1L)
                .name("Clean Code")
                .genre("Programming")
                .ageGroup(AgeGroup.ADULT)
                .price(new BigDecimal("45.00"))
                .publicationDate(LocalDate.of(2008, 8, 1))
                .author("Robert Martin")
                .pages(464)
                .characteristics("Hardcover")
                .description("A Handbook of Agile Software Craftsmanship")
                .language(Language.ENGLISH)
                .build();

        sampleBookDTO = new BookDTO(
                "Clean Code",
                "Programming",
                AgeGroup.ADULT,
                new BigDecimal("45.00"),
                LocalDate.of(2008, 8, 1),
                "Robert Martin",
                464,
                "Hardcover",
                "A Handbook of Agile Software Craftsmanship",
                Language.ENGLISH
        );
    }

    @Test
    void getAllBooks_ShouldReturnMappedBookList() {
        when(bookRepository.findAll()).thenReturn(List.of(sampleBook));
        when(bookMapper.toDTO(sampleBook)).thenReturn(sampleBookDTO);

        List<BookDTO> result = bookService.getAllBooks();

        assertEquals(1, result.size());
        assertEquals(sampleBookDTO, result.get(0));
        verify(bookRepository).findAll();
        verify(bookMapper).toDTO(sampleBook);
    }

    @Test
    void getBookByName_WhenBookExists_ShouldReturnBookDTO() {
        when(bookRepository.getBookByName("Clean Code")).thenReturn(Optional.of(sampleBook));
        when(bookMapper.toDTO(sampleBook)).thenReturn(sampleBookDTO);

        BookDTO result = bookService.getBookByName("Clean Code");

        assertEquals(sampleBookDTO, result);
        verify(bookRepository).getBookByName("Clean Code");
    }

    @Test
    void getBookByName_WhenBookDoesNotExist_ShouldThrowNotFoundException() {
        when(bookRepository.getBookByName("Unknown")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> bookService.getBookByName("Unknown"));
        verify(bookMapper, never()).toDTO(any());
    }

    @Test
    void updateBookByName_WhenBookExists_ShouldUpdateFieldsSaveAndReturnDTO() {
        BookDTO updateRequest = new BookDTO(
                "Clean Code 2nd Ed",
                "Software Engineering",
                AgeGroup.TEEN,
                new BigDecimal("55.00"),
                LocalDate.of(2020, 5, 10),
                "Robert C. Martin",
                500,
                "Paperback",
                "Updated description",
                Language.UKRAINIAN
        );

        when(bookRepository.getBookByName("Clean Code")).thenReturn(Optional.of(sampleBook));
        when(bookRepository.save(sampleBook)).thenReturn(sampleBook);
        when(bookMapper.toDTO(sampleBook)).thenReturn(updateRequest);

        BookDTO result = bookService.updateBookByName("Clean Code", updateRequest);

        assertEquals(updateRequest, result);
        assertEquals("Clean Code 2nd Ed", sampleBook.getName());
        assertEquals("Software Engineering", sampleBook.getGenre());
        assertEquals(AgeGroup.TEEN, sampleBook.getAgeGroup());
        assertEquals(new BigDecimal("55.00"), sampleBook.getPrice());
        assertEquals(LocalDate.of(2020, 5, 10), sampleBook.getPublicationDate());
        assertEquals("Robert C. Martin", sampleBook.getAuthor());
        assertEquals(500, sampleBook.getPages());
        assertEquals("Paperback", sampleBook.getCharacteristics());
        assertEquals("Updated description", sampleBook.getDescription());
        assertEquals(Language.UKRAINIAN, sampleBook.getLanguage());

        verify(bookRepository).save(sampleBook);
    }

    @Test
    void updateBookByName_WhenBookDoesNotExist_ShouldThrowNotFoundException() {
        when(bookRepository.getBookByName("Unknown")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> bookService.updateBookByName("Unknown", sampleBookDTO));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void deleteBookByName_WhenBookExists_ShouldDeleteBookItemsFirstAndThenBook() {
        when(bookRepository.getBookByName("Clean Code")).thenReturn(Optional.of(sampleBook));

        bookService.deleteBookByName("Clean Code");

        InOrder inOrder = inOrder(bookRepository);
        inOrder.verify(bookRepository).deleteBookItemsByBook(sampleBook);
        inOrder.verify(bookRepository).delete(sampleBook);
    }

    @Test
    void deleteBookByName_WhenBookDoesNotExist_ShouldThrowNotFoundException() {
        when(bookRepository.getBookByName("Unknown")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> bookService.deleteBookByName("Unknown"));
        verify(bookRepository, never()).deleteBookItemsByBook(any());
        verify(bookRepository, never()).delete(any());
    }

    @Test
    void addBook_ShouldMapSaveAndReturnDTO() {
        when(bookMapper.toEntity(sampleBookDTO)).thenReturn(sampleBook);
        when(bookRepository.save(sampleBook)).thenReturn(sampleBook);
        when(bookMapper.toDTO(sampleBook)).thenReturn(sampleBookDTO);

        BookDTO result = bookService.addBook(sampleBookDTO);

        assertEquals(sampleBookDTO, result);
        verify(bookMapper).toEntity(sampleBookDTO);
        verify(bookRepository).save(sampleBook);
        verify(bookMapper).toDTO(sampleBook);
    }

    @Test
    void getAllPagedAndFiltered_WhenFilterHasOnlyDefaultValues_ShouldCallFindAllWithDefaultPagesPredicate() {
        Pageable pageable = PageRequest.of(0, 5);
        BookFilter emptyFilter = mock(BookFilter.class);
        Page<Book> bookPage = new PageImpl<>(List.of(sampleBook), pageable, 1);

        when(bookRepository.findAll(any(Predicate.class), eq(pageable))).thenReturn(bookPage);
        when(bookMapper.toDTO(sampleBook)).thenReturn(sampleBookDTO);

        Page<BookDTO> result = bookService.getAllPagedAndFiltered(emptyFilter, pageable);

        ArgumentCaptor<Predicate> predicateCaptor = ArgumentCaptor.forClass(Predicate.class);
        verify(bookRepository).findAll(predicateCaptor.capture(), eq(pageable));

        assertEquals(1, result.getTotalElements());
        assertEquals(sampleBookDTO, result.getContent().get(0));
        assertEquals("book.pages >= 0 && book.pages <= 0", predicateCaptor.getValue().toString());
    }

    @Test
    void getAllPagedAndFiltered_WhenFilterHasCriteria_ShouldIncludeCriteriaInPredicate() {
        Pageable pageable = PageRequest.of(0, 5);
        BookFilter filter = mock(BookFilter.class);
        when(filter.author()).thenReturn("Martin");
        when(filter.priceFrom()).thenReturn(new BigDecimal("20.00"));

        Page<Book> bookPage = new PageImpl<>(List.of(sampleBook), pageable, 1);

        when(bookRepository.findAll(any(Predicate.class), eq(pageable))).thenReturn(bookPage);
        when(bookMapper.toDTO(sampleBook)).thenReturn(sampleBookDTO);

        Page<BookDTO> result = bookService.getAllPagedAndFiltered(filter, pageable);

        ArgumentCaptor<Predicate> predicateCaptor = ArgumentCaptor.forClass(Predicate.class);
        verify(bookRepository).findAll(predicateCaptor.capture(), eq(pageable));

        String predicateString = predicateCaptor.getValue().toString();
        assertEquals(1, result.getTotalElements());
        assertTrue(predicateString.contains("book.author"));
        assertTrue(predicateString.contains("book.price >= 20.00"));
    }

    @Test
    void getAllPagedAndFiltered_WhenPredicateIsNull_ShouldCallFindAllWithPageableOnly() {
        Pageable pageable = PageRequest.of(0, 5);
        BookFilter emptyFilter = mock(BookFilter.class);
        Page<Book> bookPage = new PageImpl<>(List.of(sampleBook), pageable, 1);

        try (MockedStatic<QPredicate> mockedQPredicate = mockStatic(QPredicate.class)) {
            QPredicate builder = mock(QPredicate.class, RETURNS_SELF);
            mockedQPredicate.when(QPredicate::builder).thenReturn(builder);
            when(builder.buildAnd()).thenReturn(null);

            when(bookRepository.findAll(pageable)).thenReturn(bookPage);
            when(bookMapper.toDTO(sampleBook)).thenReturn(sampleBookDTO);

            Page<BookDTO> result = bookService.getAllPagedAndFiltered(emptyFilter, pageable);

            assertEquals(1, result.getTotalElements());
            assertEquals(sampleBookDTO, result.getContent().get(0));
            verify(bookRepository).findAll(pageable);
            verify(bookRepository, never()).findAll(any(Predicate.class), any(Pageable.class));
        }
    }

    @Test
    void addBook_WhenBookAlreadyExists_ShouldThrowAlreadyExistException() {
        when(bookRepository.getBookByName(sampleBookDTO.getName())).thenReturn(Optional.of(sampleBook));

        assertThrows(AlreadyExistException.class, () -> bookService.addBook(sampleBookDTO));

        verify(bookRepository, never()).save(any());
    }
}