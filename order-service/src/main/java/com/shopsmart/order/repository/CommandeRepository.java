package com.shopsmart.order.repository;

import com.shopsmart.order.domain.Commande;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommandeRepository extends JpaRepository<Commande, Long> { }
