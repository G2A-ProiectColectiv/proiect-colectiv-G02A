package ro.rentalplatform.storage.privatefile;

import org.springframework.stereotype.Service;
import ro.rentalplatform.common.exception.NotFoundException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Salvează documentele de verificare criptate AES-GCM în {@code private-uploads/},
 * director care nu este servit static (VER-03).
 */
@Service
public class EncryptedLocalDiskDocumentStorage implements PrivateDocumentStorage {

    private final Path rootDir;
    private final EncryptionService encryptionService;

    public EncryptedLocalDiskDocumentStorage(PrivateStorageProperties properties,
                                             EncryptionService encryptionService) {
        this.rootDir = Path.of(properties.getRoot()).toAbsolutePath().normalize();
        this.encryptionService = encryptionService;
    }

    @Override
    public String store(byte[] content) {
        byte[] encrypted = encryptionService.encrypt(content);
        String storageRef = UUID.randomUUID() + ".enc";
        Path target = resolveSafe(storageRef);

        try {
            Files.createDirectories(rootDir);
            Files.write(target, encrypted);
        } catch (IOException ex) {
            throw new IllegalStateException("Documentul nu a putut fi salvat pe disc.", ex);
        }
        return storageRef;
    }

    @Override
    public byte[] load(String storageRef) {
        Path target = resolveSafe(storageRef);
        if (!Files.exists(target)) {
            throw new NotFoundException("Documentul nu mai este disponibil.");
        }
        try {
            byte[] encrypted = Files.readAllBytes(target);
            return encryptionService.decrypt(encrypted);
        } catch (IOException ex) {
            throw new IllegalStateException("Documentul nu a putut fi citit de pe disc.", ex);
        }
    }

    @Override
    public void delete(String storageRef) {
        if (storageRef == null || storageRef.isBlank()) {
            return;
        }
        Path target = resolveSafe(storageRef);
        try {
            Files.deleteIfExists(target);
        } catch (IOException ex) {
            throw new IllegalStateException("Documentul nu a putut fi șters de pe disc.", ex);
        }
    }

    private Path resolveSafe(String storageRef) {
        Path target = rootDir.resolve(storageRef).normalize();
        if (!target.startsWith(rootDir)) {
            throw new IllegalArgumentException("Referință invalidă pentru document.");
        }
        return target;
    }
}
