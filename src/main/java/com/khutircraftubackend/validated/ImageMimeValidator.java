package com.khutircraftubackend.validated;

import com.khutircraftubackend.product.image.exception.ImageMimeMismatchException;
import com.khutircraftubackend.product.image.exception.ImageValidationException;
import org.apache.tika.Tika;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;

@Component
public class ImageMimeValidator {

    private static final Tika TIKA = new Tika();
    private static final String ERROR_MIME_TYPE = "Неприпустимий MIME-тип файлу: %s (тип: %s)";

    public void validateMimeTypes(List<MultipartFile> files, Set<String> allowedMimeType) {

        for (MultipartFile file : files) {
            String fileName = file.getOriginalFilename();
            String declaredMimeType = file.getContentType();

            if(!allowedMimeType.contains(declaredMimeType)){
                throw new ImageValidationException(String.format(
                        ERROR_MIME_TYPE, file.getOriginalFilename(), file.getContentType()));
            }

            try (InputStream input = file.getInputStream()) {
                String detectedMimeType = TIKA.detect(input);
                if (detectedMimeType == null ||
                        !allowedMimeType.contains(detectedMimeType)) {
                    throw new ImageMimeMismatchException(
                            fileName,
                            declaredMimeType,
                            detectedMimeType
                    );
                }
            } catch (IOException e) {
				throw new ImageValidationException(
                        String.format("Не вдалося визначити MIME-тип файлу: %s", fileName));
			}
		}
    }
}
