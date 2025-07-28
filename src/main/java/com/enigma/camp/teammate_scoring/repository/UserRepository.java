package com.enigma.camp.teammate_scoring.repository;

import com.enigma.camp.teammate_scoring.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUsername(String username);
    Optional<User> findById(String id);
    boolean existsByUsername(String username);
    boolean existsByNomorTelepon(String nomorTelepon);
}
// note: program ini diupdate saat menambahkan fitur get user by id