package com.acel.webdev2;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.validation.BindingResult;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/view")
public class BookViewController {

    private final List<Book> books = new ArrayList<>();

    public BookViewController() {
        books.add(new Book(1L, "The Hobbit", "J.R.R. Tolkien"));
        books.add(new Book(2L, "Harry Potter", "J.K. Rowling"));
        books.add(new Book(3L, "The Alchemist", "Paulo Coelho"));
    }

    @GetMapping("/book-list")
    public String showBooks(Model model) {
        model.addAttribute("books", books);
        return "books";
    }

    @GetMapping("/book-detail/{id}")
    public String showBookDetail(
            @PathVariable("id") Long id,
            Model model) {

        Book book = books.stream()
                .filter(b -> b.getId().equals(id))
                .findFirst()
                .orElse(null);

        model.addAttribute("book", book);

        return "book-detail";
    }

    @GetMapping("/book-form")
    public String showBookForm(Model model) {
        model.addAttribute("book", new Book());
        return "book-form";
    }

    @PostMapping("/book-form")
    public String submitBookForm(
            @Valid @ModelAttribute Book book,
            BindingResult result) {

        if (result.hasErrors()) {
            return "book-form";
        }

        books.add(book);

        return "redirect:/view/book-list";
    }
}