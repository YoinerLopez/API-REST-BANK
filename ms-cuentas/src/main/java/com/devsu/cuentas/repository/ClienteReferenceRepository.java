package com.devsu.cuentas.repository;

import com.devsu.cuentas.domain.ClienteReference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClienteReferenceRepository extends JpaRepository<ClienteReference, String> {
}
