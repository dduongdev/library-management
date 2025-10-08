package com.dduongdev.book_service.dto;

import java.io.Serializable;

public record BookReservedEvent(Long borrowId) implements Serializable {
}