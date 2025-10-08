package com.dduongdev.borrow_service.listener;

import java.io.Serializable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.dduongdev.borrow_service.config.RabbitMQConfig;
import com.dduongdev.borrow_service.service.BorrowService;

record BookReservedEvent(Long borrowId) implements Serializable {
}

record BookRejectedEvent(Long borrowId) implements Serializable {
}

record BookRestoredEvent(Long borrowId) implements Serializable {
}

@Component
public class BookEventListener {

	private static final Logger log = LoggerFactory.getLogger(BookEventListener.class);

	@Autowired
	private BorrowService borrowService;

	@RabbitListener(queues = RabbitMQConfig.BORROW_BOOK_RESERVED_QUEUE)
	public void handleBookReserved(BookReservedEvent event) {
		log.info("Received BookReservedEvent for borrowId: {}", event.borrowId());
		try {
			borrowService.processBookReservation(event.borrowId());
		} catch (Exception e) {
			log.error("Failed to process BookReservedEvent for borrowId: {}. Error: {}", event.borrowId(),
					e.getMessage(), e);
			throw e;
		}
	}

	@RabbitListener(queues = RabbitMQConfig.BORROW_BOOK_REJECTED_QUEUE)
	public void handleBookRejected(BookRejectedEvent event) {
		log.info("Received BookRejectedEvent for borrowId: {}", event.borrowId());
		try {
			borrowService.processBookRejection(event.borrowId());
		} catch (Exception e) {
			log.error("Failed to process BookRejectedEvent for borrowId: {}. Error: {}", event.borrowId(),
					e.getMessage(), e);
			throw e;
		}
	}

	@RabbitListener(queues = RabbitMQConfig.BORROW_BOOK_RESTORED_QUEUE)
	public void handleBookRestored(BookRestoredEvent event) {
		log.info("Received BookRestoredEvent for borrowId: {}", event.borrowId());
		try {
			borrowService.processBookRestoration(event.borrowId());
		} catch (Exception e) {
			log.error("Failed to process BookRestoredEvent for borrowId: {}. Error: {}", event.borrowId(),
					e.getMessage(), e);
			throw e;
		}
	}
}