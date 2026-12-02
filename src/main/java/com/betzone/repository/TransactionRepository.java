package com.betzone.repository;

import com.betzone.entity.Transaction;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByPortefeuilleIdOrderByDateDescIdDesc(Long portefeuilleId, Pageable pageable);
}
