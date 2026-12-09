package ro.rentalplatform.storage.privatefile;

/** Stocare privată pentru documente sensibile, criptate la repaus și șterse la cerere (VER-03). */
public interface PrivateDocumentStorage {

    String store(byte[] content);

    byte[] load(String storageRef);

    void delete(String storageRef);
}
