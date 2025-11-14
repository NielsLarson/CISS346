import java.io.*;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.EncodedKeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

class AesEncryptor
{
    //Generates secret key for the AES algorithm.
    private static final String ENCRYPTION_ALGORITHM = "AES";

    //KEYSIZE is an algorithm-specific metric specified in number of bits.
    //Use a key size of at least 256 bits for strong security.
    private static final int KEYSIZE = 256;

    //API Note: It is recommended to use a transformation that fully specifies the algorithm, 
    //mode, and padding. By not doing so, the provider will use a default for the mode and 
    //padding which may not meet the security requirements of your application.
    //API Note: AES-GCM: This example uses AES (Advanced Encryption Standard) in GCM (Galois/Counter Mode), 
    //which provides both confidentiality and authentication.
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    
    private static final int INITIALIZATION_VECTOR_SIZE = 12; //12 bytes = 96 bits
    private static final int AUTHENTICATION_VECTOR_SIZE = 128; //128-bit auth tag
    private static final String ENCODED_PACKET_DELIMITER = "#";

    static void generateSecretKey(String secretKeyFilename) throws Exception
    {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(ENCRYPTION_ALGORITHM);

        keyGenerator.init(KEYSIZE);

        SecretKey secretKey = keyGenerator.generateKey();

        //Write private key to file
        writeSecretKeyToFile(secretKey, secretKeyFilename);
    }

    static String encrypt(String message, SecretKey secretKey) throws Exception 
    {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);

        //Generate a random 12-byte initialization vector (IV)
        //A random IV is used for each encryption operation, 
        //which ensures that the same plaintext will produce different ciphertexts.
        byte[] initializationVector = new byte[INITIALIZATION_VECTOR_SIZE]; 
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(initializationVector);

        //Initialize the cipher in encryption mode with the secret key and IV
        GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(AUTHENTICATION_VECTOR_SIZE, initializationVector); 
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmParameterSpec);

        byte[] messageAsBytes = message.getBytes();
        byte[] encryptedMessage = cipher.doFinal(messageAsBytes);

        //Encode the encrypted message using Base64
        String encodedEncryptedMessage = Base64.getEncoder().encodeToString(encryptedMessage);

        //Encode the IV using Base64
        String encodedInitializationVector = Base64.getEncoder().encodeToString(initializationVector);

        //Create encoded packet
        String encodedPacket = encodedEncryptedMessage + ENCODED_PACKET_DELIMITER + encodedInitializationVector;

        return encodedPacket;
    }

    static String decrypt(String encodedPacket, SecretKey secretKey) throws Exception 
    {
        final int ENCRYPTED_MESSAGE_INDEX = 0;
        final int INITIALIZATION_VECTOR_INDEX = 1;

        String[] encodedPacketFields = encodedPacket.split(ENCODED_PACKET_DELIMITER);

        byte[] encryptedMessage = Base64.getDecoder().decode(encodedPacketFields[ENCRYPTED_MESSAGE_INDEX]);

        byte[] initializationVector = Base64.getDecoder().decode(encodedPacketFields[INITIALIZATION_VECTOR_INDEX]);

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);

        GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(AUTHENTICATION_VECTOR_SIZE, initializationVector);

        cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmParameterSpec);

        byte[] decryptedMessageAsBytes = cipher.doFinal(encryptedMessage);

        String decryptedMessageAsString =  new String(decryptedMessageAsBytes);

        return decryptedMessageAsString;
    }

    static void writeSecretKeyToFile(SecretKey secreteKey, String filename) throws Exception
    {
        byte[] encodedKey = secreteKey.getEncoded();

        writeBytesToFile(encodedKey, filename);
    }

    static SecretKey readSecretKeyFromFile(String filename) throws Exception
    {
        byte[] keyBytes = readBytesFromFile(filename);

        SecretKey secretKey = generateSecretKeyFromByteArray(keyBytes);

        return secretKey;
    }

    public static SecretKey generateSecretKeyFromByteArray(byte[] keyBytes)
    {
        SecretKey secretKey = new SecretKeySpec(keyBytes, ENCRYPTION_ALGORITHM);

        return secretKey;
    }

    public static SecretKey generateSecretKeyFromBase64String(String secretKeyAsBase64String)
    {
        byte[] secretKeyAsByteArray = Base64.getDecoder().decode(secretKeyAsBase64String);

        SecretKey secretKey = generateSecretKeyFromByteArray(secretKeyAsByteArray);

        return secretKey;
    }

    public static void writeEncryptedMessageToFile(byte[] encryptedMessageBytes, String filename) throws Exception
    {
        writeBytesToFile(encryptedMessageBytes, filename);
    }

    public static void writeEncryptedMessageToFile(String encryptedMessage, String filename, boolean append) throws Exception
    {
        writeStringToFile(encryptedMessage, filename, append);
    }

    public static byte[] readEncryptedMessageFromFileAsBytes(String filename) throws Exception
    {
        byte[] encryptedFileBytes = readBytesFromFile(filename);

        return encryptedFileBytes;
    }

    public static String readEncryptedMessageFromFileAsString(String filename) throws Exception
    {
        String encryptedMessage = readLineFromFile(filename);

        return encryptedMessage;
    }

    private static void writeBytesToFile(byte[] bytes, String filename) throws Exception
    {
        FileOutputStream fileOutputStream = new FileOutputStream(filename);

        fileOutputStream.write(bytes);

        fileOutputStream.close();
    }

    private static void writeStringToFile(String string, String filename, boolean append) throws Exception
    {
        FileWriter fileWriter = new FileWriter(filename, append);

        fileWriter.write(string);
        fileWriter.write(System.lineSeparator());

        fileWriter.close();
    }

    private static byte[] readBytesFromFile(String filename) throws Exception
    {
        FileInputStream fileInputStream = new FileInputStream(filename);

        byte[] bytes = fileInputStream.readAllBytes();

        fileInputStream.close();

        return bytes;
    }

    public static String readLineFromFile(String filename) throws Exception
    {
        FileReader fileReader = new FileReader(filename);

        BufferedReader bufferedReader = new BufferedReader(fileReader);

        String fileline = bufferedReader.readLine();

        bufferedReader.close();

        return fileline;
    }
}