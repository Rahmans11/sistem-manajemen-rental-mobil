package com.enigma.camp.teammate_scoring.repository;

import com.enigma.camp.teammate_scoring.entity.Pemesanan;
import com.enigma.camp.teammate_scoring.entity.enumeration.StatusPemesanan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PemesananRepository extends JpaRepository<Pemesanan, String> {

    Page<Pemesanan> findByStatus(StatusPemesanan status, Pageable pageable);

    Optional<Pemesanan> findByUserId(String userId);

    Page<Pemesanan> findByUserId(String userId, Pageable pageable);
}
