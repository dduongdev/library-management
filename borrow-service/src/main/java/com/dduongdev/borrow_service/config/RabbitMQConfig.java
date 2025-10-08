package com.dduongdev.borrow_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
	public static final String BORROW_BOOK_RESERVED_QUEUE = "q.borrow.book-reserved";
	public static final String BORROW_BOOK_REJECTED_QUEUE = "q.borrow.book-rejected";
	public static final String BORROW_BOOK_RESTORED_QUEUE = "q.borrow.book-restored";

	@Bean
	public TopicExchange borrowEventsExchange() {
		return new TopicExchange("borrow.events");
	}

	@Bean
	public TopicExchange bookEventsExchange() {
		return new TopicExchange("book.events");
	}

	@Bean
	public Queue bookReservedQueue() {
		return new Queue(BORROW_BOOK_RESERVED_QUEUE);
	}

	@Bean
	public Binding bookReservedBinding() {
		return BindingBuilder.bind(bookReservedQueue()).to(bookEventsExchange()).with("book.borrow.reserved");
	}

	@Bean
	public Queue bookRejectedQueue() {
		return new Queue(BORROW_BOOK_REJECTED_QUEUE);
	}

	@Bean
	public Binding bookRejectedBinding() {
		return BindingBuilder.bind(bookRejectedQueue()).to(bookEventsExchange()).with("book.borrow.rejected");
	}

	@Bean
	public Queue bookRestoredQueue() {
		return new Queue(BORROW_BOOK_RESTORED_QUEUE);
	}

	@Bean
	public Binding bookRestoredBinding() {
		return BindingBuilder.bind(bookRestoredQueue()).to(bookEventsExchange()).with("book.restored");
	}

	@Bean
	public MessageConverter jsonMessageConverter() {
		return new Jackson2JsonMessageConverter();
	}
}