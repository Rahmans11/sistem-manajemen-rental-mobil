package com.enigma.camp.teammate_scoring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.security.SecureRandom;
import java.util.Base64;

@SpringBootApplication
public class SistemManajemenRentalApplication {

	public static void main(String[] args) {

//		String hashed = new BCryptPasswordEncoder().encode("rahasia");
//		System.out.println("Generated Password BCrypt form: " + hashed);
//		// for generate password Hash by bcrypt
//
//		byte[] key = new byte[32]; // 256-bit key
//		new SecureRandom().nextBytes(key);
//		String base64Key = Base64.getEncoder().encodeToString(key);
//		System.out.println("Generated JWT Key: " + base64Key);
//		// for generate secret key by base64 form

		try {
			SpringApplication.run(SistemManajemenRentalApplication.class, args);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
