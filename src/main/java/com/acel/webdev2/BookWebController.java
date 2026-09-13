package com.acel.webdev2;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/library")
public class BookWebController {

private final BookService bookService;

public BookWebController(BookService bookService) {
    this.bookService = bookService;
}

@GetMapping
public String listBooks(Model model) {
    model.addAttribute("books", bookService.findAll());
    return "books";
}

@GetMapping("/new")
public String showCreateForm(Model model) {
    model.addAttribute("book", new Book());
    return "book-form";
}

@PostMapping("/save")
public String saveBook(
        @Valid @ModelAttribute("book") Book book,
        BindingResult bindingResult) {

    if (bindingResult.hasErrors()) {
        return "book-form";
    }

    bookService.save(book);
    return "redirect:/library";
}

@GetMapping("/edit/{id}")
public String showEditForm(
        @PathVariable Long id,
        Model model) {

    return bookService.findById(id)
            .map(book -> {
                model.addAttribute("book", book);
                return "book-form";
            })
            .orElse("redirect:/library");
}

@GetMapping("/delete/{id}")
public String deleteBook(@PathVariable Long id) {
    bookService.deleteById(id);
    return "redirect:/library";
}


}
