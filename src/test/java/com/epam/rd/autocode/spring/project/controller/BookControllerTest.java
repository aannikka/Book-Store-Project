package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.filters.BookFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest extends BaseControllerTest {

    @MockBean
    private BookService bookService;

    private BookDTO sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = new BookDTO(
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
    void getAllBooks_ShouldReturnListViewWithBooksAndPage() throws Exception {
        Page<BookDTO> bookPage = new PageImpl<>(List.of(sampleBook));
        when(bookService.getAllPagedAndFiltered(any(BookFilter.class), any(Pageable.class)))
                .thenReturn(bookPage);

        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/list"))
                .andExpect(model().attributeExists("books", "page"))
                .andExpect(model().attribute("books", bookPage.getContent()))
                .andExpect(model().attribute("page", bookPage));

        verify(bookService).getAllPagedAndFiltered(any(BookFilter.class), any(Pageable.class));
    }

    @Test
    void getBookByName_ShouldReturnDetailsView() throws Exception {
        when(bookService.getBookByName("Clean Code")).thenReturn(sampleBook);

        mockMvc.perform(get("/api/v1/books/{name}", "Clean Code"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/details"))
                .andExpect(model().attribute("book", sampleBook));

        verify(bookService).getBookByName("Clean Code");
    }

    @Test
    void showAddBookForm_ShouldReturnFormViewWithIsNewTrue() throws Exception {
        mockMvc.perform(get("/api/v1/books/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/form"))
                .andExpect(model().attributeExists("book"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    void addBook_WhenValid_ShouldSaveAndRedirect() throws Exception {
        mockMvc.perform(post("/api/v1/books/add")
                        .param("name", "Clean Code")
                        .param("genre", "Programming")
                        .param("ageGroup", "ADULT")
                        .param("price", "45.00")
                        .param("publicationDate", "2008-08-01")
                        .param("author", "Robert Martin")
                        .param("pages", "464")
                        .param("characteristics", "Hardcover")
                        .param("description", "A Handbook of Agile Software Craftsmanship")
                        .param("language", "ENGLISH"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/books"));

        verify(bookService).addBook(any(BookDTO.class));
    }

    @Test
    void addBook_WhenInvalid_ShouldReturnFormViewWithIsNewTrue() throws Exception {
        mockMvc.perform(post("/api/v1/books/add")
                        .param("name", "")
                        .param("price", "-10"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/form"))
                .andExpect(model().attribute("isNew", true))
                .andExpect(model().attributeHasErrors("book"));

        verify(bookService, never()).addBook(any());
    }

    @Test
    void showEditBookForm_ShouldReturnFormViewWithIsNewFalse() throws Exception {
        when(bookService.getBookByName("Clean Code")).thenReturn(sampleBook);

        mockMvc.perform(get("/api/v1/books/edit/{name}", "Clean Code"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/form"))
                .andExpect(model().attribute("book", sampleBook))
                .andExpect(model().attribute("isNew", false));

        verify(bookService).getBookByName("Clean Code");
    }

    @Test
    void updateBook_WhenValid_ShouldUpdateAndRedirect() throws Exception {
        mockMvc.perform(post("/api/v1/books/edit/{name}", "Clean Code")
                        .param("name", "Clean Code 2nd Ed")
                        .param("genre", "Programming")
                        .param("ageGroup", "ADULT")
                        .param("price", "50.00")
                        .param("publicationDate", "2008-08-01")
                        .param("author", "Robert Martin")
                        .param("pages", "464")
                        .param("characteristics", "Hardcover")
                        .param("description", "Updated description")
                        .param("language", "ENGLISH"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/books"));

        verify(bookService).updateBookByName(eq("Clean Code"), any(BookDTO.class));
    }

    @Test
    void updateBook_WhenInvalid_ShouldReturnFormViewWithIsNewFalse() throws Exception {
        mockMvc.perform(post("/api/v1/books/edit/{name}", "Clean Code")
                        .param("name", "")
                        .param("price", "-5"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/form"))
                .andExpect(model().attribute("isNew", false))
                .andExpect(model().attributeHasErrors("book"));

        verify(bookService, never()).updateBookByName(any(), any());
    }

    @Test
    void deleteBook_ShouldDeleteAndRedirect() throws Exception {
        mockMvc.perform(post("/api/v1/books/delete/{name}", "Clean Code"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/api/v1/books"));

        verify(bookService).deleteBookByName("Clean Code");
    }
}