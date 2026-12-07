package com.a1acarwash.repository;

import com.a1acarwash.domain.Gerente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GerenteRepository extends JpaRepository<Gerente, Long> {
    boolean existsByEmailIgnoreCase(String email);
}
