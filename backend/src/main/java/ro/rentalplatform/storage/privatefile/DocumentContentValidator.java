package ro.rentalplatform.storage.privatefile;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import ro.rentalplatform.common.exception.BadRequestException;

import java.io.IOException;

/** Validează documentele de verificare (JPG, PNG sau PDF, verificate după conținut, max 10 MB — VER-01). */
@Component
public class DocumentContentValidator {

    private final PrivateStorageProperties properties;

    public DocumentContentValidator(PrivateStorageProperties properties) {
        this.properties = properties;
    }

    public ValidatedDocument validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Documentul este gol.");
        }
        if (file.getSize() > properties.getMaxSize()) {
            throw new BadRequestException("Documentul nu poate depăși 10 MB.");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new BadRequestException("Documentul nu a putut fi citit.");
        }

        if (bytes.length == 0) {
            throw new BadRequestException("Documentul este gol.");
        }
        if (bytes.length > properties.getMaxSize()) {
            throw new BadRequestException("Documentul nu poate depăși 10 MB.");
        }

        String contentType = detectContentType(bytes);
        if (contentType == null) {
            throw new BadRequestException("Sunt acceptate doar documente JPG, PNG sau PDF valide.");
        }
        return new ValidatedDocument(bytes, contentType);
    }

    private static String detectContentType(byte[] bytes) {
        if (bytes.length >= 3
                && bytes[0] == (byte) 0xFF
                && bytes[1] == (byte) 0xD8
                && bytes[2] == (byte) 0xFF) {
            return "image/jpeg";
        }
        if (bytes.length >= 8
                && bytes[0] == (byte) 0x89
                && bytes[1] == 0x50
                && bytes[2] == 0x4E
                && bytes[3] == 0x47
                && bytes[4] == 0x0D
                && bytes[5] == 0x0A
                && bytes[6] == 0x1A
                && bytes[7] == 0x0A) {
            return "image/png";
        }
        if (bytes.length >= 5
                && bytes[0] == '%'
                && bytes[1] == 'P'
                && bytes[2] == 'D'
                && bytes[3] == 'F'
                && bytes[4] == '-') {
            return "application/pdf";
        }
        return null;
    }

    public record ValidatedDocument(byte[] bytes, String contentType) {
    }
}
