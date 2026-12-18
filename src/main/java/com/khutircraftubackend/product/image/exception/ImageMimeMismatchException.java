package com.khutircraftubackend.product.image.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@Getter
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ImageMimeMismatchException extends RuntimeException {

	private final String fileName;
	private final String declaredMimeType;
	private final String detectedMimeType;

	public ImageMimeMismatchException(
			String fileName,
			String declaredMimeType,
			String detectedMimeType
	) {
		super(String.format(
				"Невідповідність MIME-типу файла: %s (заявлено: %s, визначено: %s)",
				fileName,
				declaredMimeType,
				detectedMimeType
		));
		this.fileName = fileName;
		this.declaredMimeType = declaredMimeType;
		this.detectedMimeType = detectedMimeType;
	}
}
