package com.dduongdev.book_service.dto;

import java.io.Serializable;

public record BookRejectedEvent(Long borrowId) implements Serializable {
}
