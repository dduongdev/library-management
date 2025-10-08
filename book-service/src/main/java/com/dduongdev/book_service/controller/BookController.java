package com.dduongdev.book_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping; // Import PostMapping
import org.springframework.web.bind.annotation.RequestBody; // Import RequestBody
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dduongdev.book_service.dto.CreateBookRequestDTO; // Import DTO
import com.dduongdev.book_service.entity.Book;
import com.dduongdev.book_service.service.BookService;

@RestController
@RequestMapping("/api/books")
public class BookController {

	@Autowired
	private BookService bookService;

	@GetMapping
	public ResponseEntity<List<Book>> getAll() {
		return ResponseEntity.ok(bookService.getAllBooks());
	}

	@PostMapping("/create")
	public ResponseEntity<Book> createBook(@RequestBody CreateBookRequestDTO request) {
		Book createdBook = bookService.createBook(request);
		return new ResponseEntity<>(createdBook, HttpStatus.CREATED);
	}

}