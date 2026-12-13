package com.khutircraftubackend.upload;

import com.khutircraftubackend.mail.EmailSender;
import com.khutircraftubackend.product.image.exception.ImageMimeMismatchException;
import com.khutircraftubackend.user.UserEntity;
import com.khutircraftubackend.user.UserService;
import com.khutircraftubackend.validated.ImageMimeValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ImageUploadCoordinator {

	private final UserService userService;
	private final ImageMimeValidator imageMimeValidator;
	private final EmailSender emailSender;

	@Value("${allowed.mime.types}")
	private Set<String> allowedMimeTypes;

	@Value("${ADMIN_EMAIL}")
	private String adminEmail;


	public void validateAndNotify(List<MultipartFile> files, Principal principal) {

		try {
			imageMimeValidator.validateMimeTypes(files, allowedMimeTypes);
		} catch (ImageMimeMismatchException e) {

			UserEntity user = userService.findByEmail(principal.getName());

			String subject = "Виявлено невідповідність MIME-типу зображення";

			String body = """
					Виявлено підозрілий файл під час завантаження зображень.
					Користувач: %s (ID: %d)
					Файл: %s
					Заявлений MIME: %s
					MIME, визначений Tika: %s
					""".formatted
					(user.getEmail(),
							user.getId(),
							e.getFileName(),
							e.getDeclaredMimeType(),
							e.getDetectedMimeType());

			emailSender.sendSimpleMessage(adminEmail, subject, body);
			throw e;
		}
	}
}
