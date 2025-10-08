package com.dduongdev.book_service.config;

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
	public final static String BOOK_BORROW_REQUESTED_QUEUE = "q.book.borrow-requested";
	public final static String BOOK_RETURN_REQUESTED_QUEUE = "q.book.return-requested";

	@Bean
	public TopicExchange bookEventsExchange() {
		return new TopicExchange("book.events");
	}

	@Bean
	public TopicExchange borrowEventsExchange() {
		return new TopicExchange("borrow.events");
	}

	@Bean
	public Queue borrowRequestedQueue() {
		return new Queue(BOOK_BORROW_REQUESTED_QUEUE);
	}

	@Bean
	public Binding borrowRequestedBinding() {
		return BindingBuilder.bind(borrowRequestedQueue()).to(borrowEventsExchange()).with("borrow.requested");
	}

	@Bean
	public Queue returnRequestedQueue() {
		return new Queue(BOOK_RETURN_REQUESTED_QUEUE);
	}

	@Bean
	public Binding returnRequestedBinding() {
		return BindingBuilder.bind(returnRequestedQueue()).to(borrowEventsExchange()).with("borrow.returned");
	}

	@Bean
	public MessageConverter jsonMessageConverter() {
		return new Jackson2JsonMessageConverter();
	}
}