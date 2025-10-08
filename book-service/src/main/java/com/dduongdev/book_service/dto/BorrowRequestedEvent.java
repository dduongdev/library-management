package com.dduongdev.book_service.dto;

import java.io.Serializable;

public record BorrowRequestedEvent(Long borrowId, Long bookId, int quantity) implements Serializable {

}
