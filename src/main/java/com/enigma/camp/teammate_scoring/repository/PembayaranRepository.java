package com.enigma.camp.teammate_scoring.repository;

import java.util.Optional;

import com.enigma.camp.teammate_scoring.entity.enumeration.MetodePembayaran;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.enigma.camp.teammate_scoring.entity.Pembayaran;

@Repository
public interface PembayaranRepository extends JpaRepository<Pembayaran, String> {

    Optional<Pembayaran> findByPemesananId(String pemesananId);

    Page<Pembayaran> findByMetodePembayaran(MetodePembayaran metode, Pageable pageable);
}
