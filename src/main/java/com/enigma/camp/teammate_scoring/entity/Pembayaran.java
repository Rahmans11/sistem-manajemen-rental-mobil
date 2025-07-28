package com.enigma.camp.teammate_scoring.entity;

import com.enigma.camp.teammate_scoring.entity.enumeration.MetodePembayaran;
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

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pencatatan_pembayaran")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Pembayaran {

    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(length = 36)
    private String id;

    @ManyToOne
    @JoinColumn(name = "admin_id", nullable = false)
    private Admin admin;

    @OneToOne
    @JoinColumn(name = "pemesanan_id", nullable = false, unique = true)
    private Pemesanan pemesanan; // 1 pemesanan hanya boleh punya 1 pembayaran

    @Column(name = "sim_url", nullable = false)
    private String simUrl; // URL SIM dari Cloudinary

    @Enumerated(EnumType.STRING)
    @Column(name = "metode_pembayaran", nullable = false)
    private MetodePembayaran metodePembayaran;

    @Column(name = "nominal_pembayaran", nullable = false)
    private long nominalPembayaran;

    @Column(name = "tanggal_rental", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate tanggalRental;

    @Column(name = "tanggal_kembali", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate tanggalKembali;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
}
