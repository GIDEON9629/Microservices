package com.shopsmart.product.repository;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import com.shopsmart.product.domain.Produit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProduitRepository extends JpaRepository<Produit, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Produit> findLockedById(Long id);
}
