package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.filters.BookFilter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

@Controller
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public String getAllBooks(
            @ModelAttribute("bookFilter") BookFilter bookFilter,
            @PageableDefault(size = 5, sort = "author", direction = Sort.Direction.ASC) Pageable pageable,
            Model model) {

        Page<BookDTO> bookPage = bookService.getAllPagedAndFiltered(bookFilter, pageable);

        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("page", bookPage);

        return "books/list";
    }

    @GetMapping("/{name}")
    public String getBookByName(@PathVariable String name, Model model) {
        BookDTO book = bookService.getBookByName(name);
        model.addAttribute("book", book);
        return "books/details";
    }

    @GetMapping("/add")
    public String showAddBookForm(Model model) {
        model.addAttribute("book", new BookDTO());
        model.addAttribute("isNew", true);
        return "books/form";
    }

    @PostMapping("/add")
    public String addBook(@Valid @ModelAttribute("book") BookDTO bookDTO,
                          BindingResult bindingResult,
                          Model model) {
        if(bindingResult.hasErrors()){
            model.addAttribute("isNew", true);
            return "books/form";
        }
        bookService.addBook(bookDTO);
        return "redirect:/api/v1/books";
    }

    @GetMapping("/edit/{name}")
    public String showEditBookForm(@PathVariable String name, Model model) {
        BookDTO book = bookService.getBookByName(name);
        model.addAttribute("book", book);
        model.addAttribute("isNew", false);
        return "books/form";
    }

    @PostMapping("/edit/{name}")
    public String updateBook(@PathVariable String name,
                             @Valid @ModelAttribute ("book") BookDTO bookDTO,
                             BindingResult bindingResult,
                             Model model) {
        if(bindingResult.hasErrors()){
            model.addAttribute("isNew", false);
            return "books/form";
        }
        bookService.updateBookByName(name, bookDTO);
        return "redirect:/api/v1/books";
    }

    @PostMapping("/delete/{name}")
    public String deleteBook(@PathVariable String name) {
        bookService.deleteBookByName(name);
        return "redirect:/api/v1/books";
    }
}
