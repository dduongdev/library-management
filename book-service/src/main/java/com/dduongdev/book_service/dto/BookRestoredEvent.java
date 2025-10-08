package com.dduongdev.book_service.dto;

import java.io.Serializable;

public record BookRestoredEvent(Long borrowId) implements Serializable {

}
