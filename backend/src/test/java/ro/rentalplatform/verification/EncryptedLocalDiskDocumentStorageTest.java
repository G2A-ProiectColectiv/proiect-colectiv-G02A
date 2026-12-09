package ro.rentalplatform.verification;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ro.rentalplatform.storage.privatefile.AesGcmEncryptionService;
import ro.rentalplatform.storage.privatefile.EncryptedLocalDiskDocumentStorage;
import ro.rentalplatform.storage.privatefile.PrivateStorageProperties;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EncryptedLocalDiskDocumentStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void storedFileIsEncryptedOnDiskAndDecryptsWithSameKeyOnly() throws Exception {
        PrivateStorageProperties props = new PrivateStorageProperties();
        props.setRoot(tempDir.toString());
        props.setEncryptionKey("TestEncryptionKeyThatIsLongEnough123!");

        EncryptedLocalDiskDocumentStorage storage = new EncryptedLocalDiskDocumentStorage(
                props, new AesGcmEncryptionService(props)
        );

        byte[] plaintext = "CONTINUT-SENSIBIL-CARTE-IDENTITATE-123456".getBytes(StandardCharsets.UTF_8);
        String ref = storage.store(plaintext);

        Path diskFile = tempDir.resolve(ref);
        assertTrue(Files.exists(diskFile));
        byte[] diskBytes = Files.readAllBytes(diskFile);
        assertFalse(Arrays.equals(plaintext, diskBytes));
        assertFalse(new String(diskBytes, StandardCharsets.ISO_8859_1).contains("SENSIBIL"));

        assertArrayEquals(plaintext, storage.load(ref));

        PrivateStorageProperties wrongProps = new PrivateStorageProperties();
        wrongProps.setRoot(tempDir.toString());
        wrongProps.setEncryptionKey("AnotherKeyThatShouldNotDecryptAnything!");
        EncryptedLocalDiskDocumentStorage wrongStorage = new EncryptedLocalDiskDocumentStorage(
                wrongProps, new AesGcmEncryptionService(wrongProps)
        );
        assertThrows(IllegalStateException.class, () -> wrongStorage.load(ref));

        storage.delete(ref);
        assertFalse(Files.exists(diskFile));
    }
}
