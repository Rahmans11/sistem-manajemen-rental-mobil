package com.enigma.camp.teammate_scoring.repository;

import com.enigma.camp.teammate_scoring.entity.Mobil;
import com.enigma.camp.teammate_scoring.entity.enumeration.StatusMobil;
import com.enigma.camp.teammate_scoring.entity.enumeration.TipeMobil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MobilRepository extends JpaRepository<Mobil, String> {
    Page<Mobil> findByStatusAndTipeMobil(StatusMobil status, TipeMobil tipeMobil, Pageable pageable);

    Page<Mobil> findByStatus(StatusMobil status, Pageable pageable);

    Page<Mobil> findByTipeMobil(TipeMobil tipeMobil, Pageable pageable);

    Optional<Mobil> findByPlatNomor(String platNomor); // untuk validasi unique

}
