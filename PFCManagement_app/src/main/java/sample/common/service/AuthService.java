package sample.common.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import sample.common.dao.entity.Users;
import sample.common.dao.repository.UserDataRepository;
import sample.common.dao.repository.UserRepository;

@Service
public class AuthService {
	private final UserRepository userRepository;
	private final UserDataRepository userDataRepository;
	private final PasswordService passwordService;

	public AuthService(UserRepository userRepository,
			UserDataRepository userDataRepository,
			PasswordService passwordService) {
		this.userRepository = userRepository;
		this.userDataRepository = userDataRepository;
		this.passwordService = passwordService;
	}

	public UUID signup(String userName, String password) {
		if (userRepository.findByUserName(userName).isPresent()) {
			throw new IllegalArgumentException("User name already exists");
		}
		UUID userUuid = userRepository.createUser(userName, passwordService.hash(password));
		userDataRepository.createDefault(userUuid);
		return userUuid;
	}

	public Optional<Users> login(String userName, String rawPassword) {
		return userRepository.findByUserName(userName)
				.filter(user -> passwordService.matches(rawPassword, user.getPassword()));
	}

	public Optional<Users> findByUuid(UUID userUuid) {
		return userRepository.findByUuid(userUuid);
	}
}
