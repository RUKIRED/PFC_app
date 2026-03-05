package sample.common.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import sample.common.dao.entity.UserData;
import sample.common.dao.repository.UserDataRepository;
import sample.common.dao.repository.UserRepository;

@Service
public class UserDataService {
	private final UserDataRepository userDataRepository;
	private final UserRepository userRepository;
	private final PasswordService passwordService;

	public UserDataService(UserDataRepository userDataRepository,
			UserRepository userRepository,
			PasswordService passwordService) {
		this.userDataRepository = userDataRepository;
		this.userRepository = userRepository;
		this.passwordService = passwordService;
	}

	public UserData getUserData(UUID userUuid) {
		return userDataRepository.findByUserUuid(userUuid)
				.orElseThrow(() -> new IllegalArgumentException("user_data not found"));
	}

	public void updateSettings(UUID userUuid,
			String userName,
			String password,
			int proteinG,
			int fatG,
			int carbohydrateG,
			int calG,
			int height,
			Double targetWeight,
			Double targetFatPercentage) {
		String hashedPassword = (password == null || password.isBlank()) ? null : passwordService.hash(password);
		userRepository.updateUser(userUuid, userName, hashedPassword, height);
		userDataRepository.upsert(userUuid,
				proteinG,
				fatG,
				carbohydrateG,
				calG,
				targetWeight,
				targetFatPercentage);
	}
}
