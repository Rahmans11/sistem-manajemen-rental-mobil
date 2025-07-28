package com.enigma.camp.teammate_scoring.repository;

import com.enigma.camp.teammate_scoring.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, String> {
    Optional<Admin> findByUsername(String username);
}
