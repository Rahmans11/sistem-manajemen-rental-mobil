package com.enigma.camp.teammate_scoring.entity;

import com.enigma.camp.teammate_scoring.entity.enumeration.StatusMobil;
import com.enigma.camp.teammate_scoring.entity.enumeration.TipeMobil;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "mobil")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Mobil {

    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(length = 36)
    private String id;

    @Column(nullable = false)
    private String nama;

    @Column(name = "plat_nomor", nullable = false, unique = true)
    private String platNomor;

    @Column(name = "gambar_mobil", nullable = false)
    private String gambarMobil; // URL dari Cloudinary

    @Enumerated(EnumType.STRING)
    @Column(name = "tipe_mobil", nullable = false)
    private TipeMobil tipeMobil;

    @Column(name = "harga_sewa", nullable = false)
    private long hargaSewa; // Harga sewa per 24 jam

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusMobil status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
}
