package com.dduongdev.borrow_service.service;

import java.util.List;

import com.dduongdev.borrow_service.entity.Borrow;

public interface BorrowService {
	Borrow requestBorrow(Long userId, Long bookId, int quantity);

	void requestReturn(Long userId, Long borrowId);

	List<Borrow> getMyBorrows(Long userId);

	void processBookReservation(Long borrowId);

	void processBookRejection(Long borrowId);

	void processBookRestoration(Long borrowId);
}