package com.dduongdev.borrow_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dduongdev.borrow_service.entity.Borrow;

public interface BorrowRepository extends JpaRepository<Borrow, Long> {
	List<Borrow> findByUserIdOrderByIdDesc(Long userId);
}