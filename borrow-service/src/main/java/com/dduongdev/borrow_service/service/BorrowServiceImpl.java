package com.dduongdev.borrow_service.service; // Giả sử package name

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dduongdev.borrow_service.entity.Borrow;
import com.dduongdev.borrow_service.entity.BorrowStatus;
import com.dduongdev.borrow_service.exception.BorrowNotFoundException;
import com.dduongdev.borrow_service.exception.ForbiddenActionException;
import com.dduongdev.borrow_service.exception.InvalidBorrowStatusException;
import com.dduongdev.borrow_service.repository.BorrowRepository;

record BorrowRequestedEvent(Long borrowId, Long bookId, int quantity) implements Serializable {
}

record ReturnRequestedEvent(Long borrowId, Long bookId, int quantity) implements Serializable {
}

@Service
@Transactional
public class BorrowServiceImpl implements BorrowService {

	private static final Logger log = LoggerFactory.getLogger(BorrowServiceImpl.class);

	@Autowired
	private BorrowRepository borrowRepository;

	@Autowired
	private RabbitTemplate rabbitTemplate;

	private static final String EXCHANGE_NAME = "borrow.events";

	@Override
	public Borrow requestBorrow(Long userId, Long bookId, int quantity) {
		log.info("User {} is requesting to borrow {} item(s) of book {}", userId, quantity, bookId);

		Borrow borrow = new Borrow();
		borrow.setUserId(userId);
		borrow.setBookId(bookId);
		borrow.setQuantity(quantity);
		borrow.setStatus(BorrowStatus.PENDING);
		// createdAt được gán tự động

		Borrow savedBorrow = borrowRepository.save(borrow);

		// Phát sự kiện yêu cầu đặt chỗ sách
		BorrowRequestedEvent event = new BorrowRequestedEvent(savedBorrow.getId(), bookId, quantity);
		rabbitTemplate.convertAndSend(EXCHANGE_NAME, "borrow.requested", event);

		log.info("Borrow request created for userId {} with ID {}. Status: PENDING. Publishing BorrowRequestedEvent.",
				userId, savedBorrow.getId());
		return savedBorrow;
	}

	@Override
	public void requestReturn(Long userId, Long borrowId) {
		log.info("User {} is requesting to return borrowId {}", userId, borrowId);

		Borrow borrow = borrowRepository.findById(borrowId)
				.orElseThrow(() -> new BorrowNotFoundException("Borrow request with id " + borrowId + " not found."));

		// KIỂM TRA QUYỀN: userId có phải là chủ của borrowId không?
		if (!borrow.getUserId().equals(userId)) {
			log.warn("Forbidden attempt: User {} tried to return borrowId {} owned by user {}", userId, borrowId,
					borrow.getUserId());
			throw new ForbiddenActionException("You are not allowed to return this borrow request.");
		}

		// KIỂM TRA TRẠNG THÁI: Chỉ cho phép trả sách đã được duyệt (APPROVED)
		if (borrow.getStatus() != BorrowStatus.APPROVED) {
			log.warn("Invalid action: Attempted to return borrowId {} with status {}, but expected APPROVED.", borrowId,
					borrow.getStatus());
			throw new InvalidBorrowStatusException(
					"Only approved borrows can be returned. Current status is " + borrow.getStatus());
		}

		// Phát sự kiện yêu cầu trả sách (để BookService cộng lại số lượng)
		ReturnRequestedEvent event = new ReturnRequestedEvent(borrowId, borrow.getBookId(), borrow.getQuantity());
		rabbitTemplate.convertAndSend(EXCHANGE_NAME, "borrow.returned", event);
		log.info("Return request sent for borrowId {}. Waiting for confirmation from BookService.", borrowId);
	}

	@Override
	public List<Borrow> getMyBorrows(Long userId) {
		log.info("Fetching all borrow records for userId {}", userId);
		return borrowRepository.findByUserIdOrderByIdDesc(userId); // Giả sử đã thêm phương thức này vào Repository
	}

	// --- CÁC PHƯƠNG THỨC NÀY SẼ ĐƯỢC GỌI BỞI EVENT LISTENER ---

	@Override
	public void processBookReservation(Long borrowId) {
		log.info("Processing book reservation confirmation for borrowId {}", borrowId);
		Borrow borrow = borrowRepository.findById(borrowId).orElse(null);

		if (borrow != null && borrow.getStatus() == BorrowStatus.PENDING) {
			borrow.setStatus(BorrowStatus.APPROVED);
			borrowRepository.save(borrow);
			log.info("Borrow {} status updated to APPROVED.", borrowId);
		} else if (borrow != null) {
			log.warn(
					"Received reservation confirmation for borrowId {}, but its status is not PENDING. Current status: {}. No action taken.",
					borrowId, borrow.getStatus());
		} else {
			log.error(
					"Received reservation confirmation for a non-existent borrowId: {}. This indicates a data inconsistency.",
					borrowId);
		}
	}

	@Override
	public void processBookRejection(Long borrowId) {
		log.info("Processing book rejection for borrowId {}", borrowId);
		Borrow borrow = borrowRepository.findById(borrowId).orElse(null);

		if (borrow != null && borrow.getStatus() == BorrowStatus.PENDING) {
			borrow.setStatus(BorrowStatus.REJECTED);
			borrowRepository.save(borrow);
			log.info("Borrow {} status updated to REJECTED.", borrowId);
		} else if (borrow != null) {
			log.warn(
					"Received rejection for borrowId {}, but its status is not PENDING. Current status: {}. No action taken.",
					borrowId, borrow.getStatus());
		} else {
			log.error("Received rejection for a non-existent borrowId: {}.", borrowId);
		}
	}

	@Override
	public void processBookRestoration(Long borrowId) {
		log.info("Processing book restoration confirmation for borrowId {}", borrowId);
		Borrow borrow = borrowRepository.findById(borrowId).orElse(null);

		if (borrow != null && borrow.getStatus() == BorrowStatus.APPROVED) {
			borrow.setStatus(BorrowStatus.RETURNED);
			borrow.setReturnedAt(LocalDate.now());
			borrowRepository.save(borrow);
			log.info("Borrow {} status updated to RETURNED.", borrowId);
		} else if (borrow != null) {
			log.warn(
					"Received restoration confirmation for borrowId {}, but its status is not APPROVED. Current status: {}. No action taken.",
					borrowId, borrow.getStatus());
		} else {
			log.error("Received restoration confirmation for a non-existent borrowId: {}.", borrowId);
		}
	}
}