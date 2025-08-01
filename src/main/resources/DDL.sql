-- TABLE ADMIN
CREATE TABLE admin (
	id varchar(255) Primary key not null,
    username VARCHAR(255) Unique Not Null,
    password VARCHAR(255) NOT NULL,
    nama VARCHAR(100) NOT NULL,
    nomor_telepon VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
) ENGINE INNODB;

-- TABLE USER
CREATE TABLE user (
	id varchar(255) Primary key not null,
    username VARCHAR(255) Unique Not Null,
    password VARCHAR(255) NOT NULL,
    nama VARCHAR(100) NOT NULL,
    nomor_telepon VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
) ENGINE INNODB;

-- TABLE MOBIL
CREATE TABLE mobil(
	id VARCHAR(255) PRIMARY KEY NOT NULL,
	nama VARCHAR(255) NOT NULL,
	gambar_mobil VARCHAR(255) NOT NULL,
	plat_nomor VARCHAR(10) NOT NULL UNIQUE,
	tipe_mobil ENUM('kecil', 'sedang', 'besar') NOT NULL,
	harga_sewa BIGINT NOT NULL,
	status ENUM('tersedia', 'pending') NOT NULL,
	created_at TIMESTAMP NOT NULL,
	updated_at TIMESTAMP NOT NULL
)Engine innoDB;

-- TABLE PEMESANAN RENTAL
CREATE TABLE pemesanan_rental (
	id VARCHAR(255) PRIMARY KEY UNIQUE NOT NULL,
	user_id VARCHAR(255) NOT NULL,
	mobil_id VARCHAR(255) NOT NULL,
    sim VARCHAR(255) NOT NULL,
	durasi_hari INT NOT NULL,
	biaya_sewa BIGINT NOT NULL,
	status ENUM('pending', 'proses', 'selesai', 'cancel') NOT NULL,
	created_at TIMESTAMP NOT NULL,
	updated_at TIMESTAMP NOT NULL,
	FOREIGN KEY (user_id) REFERENCES user(id),
	FOREIGN KEY (mobil_id) REFERENCES mobil(id)
)ENGINE INNODB;

-- TABLE PENCATATAN_PEMBAYARAN
Create Table pencatatan_pembayaran(
	id VARCHAR(255) Primary Key Not null,
    admin_id VARCHAR(255) NOT NULL,
    pemesanan_id VARCHAR(255) NOT NULL UNIQUE,
    metode_pembayaran enum('tunai','transfer','qris') Not null,
    nominal_pembayaran BIGINT NOT NULL,
    tanggal_rental DATE NOT NULL,
    tanggal_kembali DATE NOT NULL,
	created_at TIMESTAMP NOT NULL,
	updated_at TIMESTAMP NOT NULL,
	FOREIGN KEY (admin_id) REFERENCES admin(id),
	FOREIGN KEY (pemesanan_id) REFERENCES pemesanan_rental(id)
)ENGINE INNODB;
