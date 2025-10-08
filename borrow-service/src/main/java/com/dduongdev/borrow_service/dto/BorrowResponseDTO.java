package com.dduongdev.borrow_service.dto;

import java.time.LocalDate;

import com.dduongdev.borrow_service.entity.Borrow;
import com.dduongdev.borrow_service.entity.BorrowStatus;

public record BorrowResponseDTO(Long id, Long userId, Long bookId, int quantity, BorrowStatus status,
		LocalDate createdAt, LocalDate returnedAt) {
	public static BorrowResponseDTO fromEntity(Borrow borrow) {
		return new BorrowResponseDTO(borrow.getId(), borrow.getUserId(), borrow.getBookId(), borrow.getQuantity(),
				borrow.getStatus(), borrow.getCreatedAt(), borrow.getReturnedAt());
	}
}