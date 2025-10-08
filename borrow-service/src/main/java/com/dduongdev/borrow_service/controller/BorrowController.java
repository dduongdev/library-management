package com.dduongdev.borrow_service.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal; // Import annotation này
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dduongdev.borrow_service.dto.BorrowResponseDTO;
import com.dduongdev.borrow_service.dto.CreateBorrowRequestDTO;
import com.dduongdev.borrow_service.entity.Borrow;
import com.dduongdev.borrow_service.service.BorrowService;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {

	@Autowired
	private BorrowService borrowService;

	@PostMapping
	public ResponseEntity<BorrowResponseDTO> requestBorrow(@RequestBody CreateBorrowRequestDTO request,
			@AuthenticationPrincipal Jwt jwt) {

		Long userId = Long.parseLong(jwt.getSubject());

		Borrow createdBorrow = borrowService.requestBorrow(userId, request.bookId(), request.quantity());

		return new ResponseEntity<>(BorrowResponseDTO.fromEntity(createdBorrow), HttpStatus.CREATED);
	}

	@PutMapping("/{id}/return")
	public ResponseEntity<Void> requestReturn(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {

		Long userId = Long.parseLong(jwt.getSubject());
		borrowService.requestReturn(userId, id);

		return ResponseEntity.accepted().build();
	}

	@GetMapping("/my-borrows")
	public ResponseEntity<List<BorrowResponseDTO>> getMyBorrows(@AuthenticationPrincipal Jwt jwt) {
		Long userId = Long.parseLong(jwt.getSubject());
		List<Borrow> borrows = borrowService.getMyBorrows(userId);

		List<BorrowResponseDTO> response = borrows.stream().map(BorrowResponseDTO::fromEntity)
				.collect(Collectors.toList());
		return ResponseEntity.ok(response);
	}
}