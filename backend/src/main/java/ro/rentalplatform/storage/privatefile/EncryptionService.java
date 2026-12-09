package ro.rentalplatform.storage.privatefile;

/** Contract pentru criptarea și decriptarea documentelor sensibile (VER-03). */
public interface EncryptionService {

    byte[] encrypt(byte[] plaintext);

    byte[] decrypt(byte[] ciphertext);
}
