package com.dduongdev.book_service.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dduongdev.book_service.dto.BookRejectedEvent;
import com.dduongdev.book_service.dto.BookReservedEvent;
import com.dduongdev.book_service.dto.BookRestoredEvent;
import com.dduongdev.book_service.dto.CreateBookRequestDTO;
import com.dduongdev.book_service.entity.Book;
import com.dduongdev.book_service.repository.BookRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class BookServiceImpl implements BookService {
	private static final Logger log = LoggerFactory.getLogger(BookServiceImpl.class);
	@Autowired
	private BookRepository bookRepository;
	@Autowired
	private RabbitTemplate rabbitTemplate;

	@Override
	public void reserveBooks(Long borrowId, Long bookId, int quantity) {
		Book book = bookRepository.findById(bookId).orElseThrow(() -> new RuntimeException("Book not found"));

		if (book.getQuantity() >= quantity) {
			book.setQuantity(book.getQuantity() - quantity);
			bookRepository.save(book);

			// Phát sự kiện THÀNH CÔNG
			rabbitTemplate.convertAndSend("book.events", "book.borrow.reserved", new BookReservedEvent(borrowId));
			log.info("Book {} reserved for borrowId {}.", bookId, borrowId);
		} else {
			// Phát sự kiện THẤT BẠI
			rabbitTemplate.convertAndSend("book.events", "book.borrow.rejected", new BookRejectedEvent(borrowId));
			log.warn("Book {} reservation rejected for borrowId {}. Insufficient stock.", bookId, borrowId);
		}
	}

	@Override
	public void restoreBooks(Long borrowId, Long bookId, int quantity) {
		Book book = bookRepository.findById(bookId).orElseThrow(() -> new RuntimeException("Book not found"));
		book.setQuantity(book.getQuantity() + quantity);
		bookRepository.save(book);

		// Phát sự kiện phản hồi
		rabbitTemplate.convertAndSend("book.events", "book.restored", new BookRestoredEvent(borrowId));
		log.info("Book {} quantity restored for borrowId {}.", bookId, borrowId);
	}

	@Override
	public List<Book> getAllBooks() {
		return bookRepository.findAll();
	}

	@Override
	public Book createBook(CreateBookRequestDTO request) {
		Book newBook = new Book();
		newBook.setName(request.name());
		newBook.setAuthor(request.author());
		newBook.setQuantity(request.quantity());
		Book savedBook = bookRepository.save(newBook);
		log.info("New book has been saved to the database with ID: {}", savedBook.getId());
		return savedBook;
	}
}
