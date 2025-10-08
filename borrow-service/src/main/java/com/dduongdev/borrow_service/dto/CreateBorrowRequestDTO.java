package com.dduongdev.borrow_service.dto;

import jakarta.validation.constraints.Min;

public record CreateBorrowRequestDTO(@Min(value = 1, message = "bookId must be greater than or equal to 1") Long bookId,

		@Min(value = 1, message = "quantity must be at least 1") int quantity) {
}
