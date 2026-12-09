package ro.rentalplatform.storage.privatefile;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/** Criptare AES-256-GCM cu IV aleator de 12 octeți și etichetă de autentificare de 128 biți. */
@Service
public class AesGcmEncryptionService implements EncryptionService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LENGTH_BYTES = 12;
    private static final int TAG_LENGTH_BITS = 128;

    private final PrivateStorageProperties properties;
    private final SecureRandom secureRandom = new SecureRandom();

    public AesGcmEncryptionService(PrivateStorageProperties properties) {
        this.properties = properties;
    }

    @Override
    public byte[] encrypt(byte[] plaintext) {
        if (plaintext == null) {
            throw new IllegalArgumentException("Conținutul de criptat nu poate fi nul.");
        }
        SecretKey key = resolveKey();
        byte[] iv = new byte[IV_LENGTH_BYTES];
        secureRandom.nextBytes(iv);

        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] encrypted = cipher.doFinal(plaintext);

            ByteBuffer buffer = ByteBuffer.allocate(IV_LENGTH_BYTES + encrypted.length);
            buffer.put(iv);
            buffer.put(encrypted);
            return buffer.array();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Eroare la criptarea documentului.", ex);
        }
    }

    @Override
    public byte[] decrypt(byte[] ciphertext) {
        if (ciphertext == null || ciphertext.length <= IV_LENGTH_BYTES) {
            throw new IllegalStateException("Documentul criptat este invalid.");
        }
        SecretKey key = resolveKey();
        ByteBuffer buffer = ByteBuffer.wrap(ciphertext);
        byte[] iv = new byte[IV_LENGTH_BYTES];
        buffer.get(iv);
        byte[] encrypted = new byte[buffer.remaining()];
        buffer.get(encrypted);

        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            return cipher.doFinal(encrypted);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Documentul nu a putut fi decriptat.", ex);
        }
    }

    private SecretKey resolveKey() {
        String raw = properties.getEncryptionKey();
        if (raw == null || raw.isBlank()) {
            throw new IllegalStateException("Cheia de criptare VERIFICATION_ENCRYPTION_KEY nu este configurată.");
        }
        byte[] keyBytes;
        try {
            byte[] decoded = Base64.getDecoder().decode(raw.trim());
            keyBytes = decoded.length == 32 ? decoded : sha256(raw.trim());
        } catch (IllegalArgumentException ex) {
            keyBytes = sha256(raw.trim());
        }
        return new SecretKeySpec(keyBytes, "AES");
    }

    private static byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 indisponibil.", ex);
        }
    }
}
