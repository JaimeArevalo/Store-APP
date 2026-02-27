package com.store.inventory.repository;

import com.store.inventory.domain.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PurchaseRepository extends JpaRepository<Purchase, UUID> {

    Optional<Purchase> findByIdempotencyKey(String idempotencyKey);
}
