package sample.common.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PasswordService {
	private final String hashAlgorithm;

	public PasswordService(@Value("${password.hash.code:SHA-256}") String hashAlgorithm) {
		this.hashAlgorithm = hashAlgorithm;
	}

	public String hash(String rawPassword) {
		try {
			MessageDigest digest = MessageDigest.getInstance(hashAlgorithm);
			byte[] hashed = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder();
			for (byte b : hashed) {
				sb.append(String.format("%02x", b));
			}
			return sb.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("Unsupported hash algorithm: " + hashAlgorithm, e);
		}
	}

	public boolean matches(String rawPassword, String hashedPassword) {
		return hash(rawPassword).equals(hashedPassword);
	}
}
