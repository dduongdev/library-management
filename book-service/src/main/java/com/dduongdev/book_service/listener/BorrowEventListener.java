package com.dduongdev.book_service.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.dduongdev.book_service.config.RabbitMQConfig;
import com.dduongdev.book_service.dto.BorrowRequestedEvent;
import com.dduongdev.book_service.dto.ReturnRequestedEvent;
import com.dduongdev.book_service.service.BookService;

@Component
public class BorrowEventListener {
	@Autowired
	private BookService bookService;

	@RabbitListener(queues = RabbitMQConfig.BOOK_BORROW_REQUESTED_QUEUE)
	public void handleBorrowRequested(BorrowRequestedEvent event) {
		bookService.reserveBooks(event.borrowId(), event.bookId(), event.quantity());
	}

	@RabbitListener(queues = RabbitMQConfig.BOOK_RETURN_REQUESTED_QUEUE)
	public void handleReturnRequested(ReturnRequestedEvent event) {
		bookService.restoreBooks(event.borrowId(), event.bookId(), event.quantity());
	}
}
