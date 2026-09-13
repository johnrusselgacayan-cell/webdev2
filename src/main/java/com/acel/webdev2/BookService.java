package com.acel.webdev2;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

private final BookRepository bookRepository;

public BookService(BookRepository bookRepository) {
    this.bookRepository = bookRepository;
}

public Book save(Book book) {
    return bookRepository.save(book);
}

public List<Book> findAll() {
    return bookRepository.findAll();
}

public Optional<Book> findById(Long id) {
    return bookRepository.findById(id);
}

public void deleteById(Long id) {
    bookRepository.deleteById(id);
}

public boolean existsById(Long id) {
    return bookRepository.existsById(id);
}


}
