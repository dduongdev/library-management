package com.dduongdev.book_service.service;

import java.util.List;

import com.dduongdev.book_service.dto.CreateBookRequestDTO;
import com.dduongdev.book_service.entity.Book;

public interface BookService {
	List<Book> getAllBooks();

	Book createBook(CreateBookRequestDTO request);

	void reserveBooks(Long borrowId, Long bookId, int quantity);

	void restoreBooks(Long borrowId, Long bookId, int quantity);
}
