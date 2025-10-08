package com.dduongdev.book_service.dto;

import java.io.Serializable;

public record ReturnRequestedEvent(Long borrowId, Long bookId, int quantity) implements Serializable {

}
