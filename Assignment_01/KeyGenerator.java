public class KeyGenerator {
    public static void main(String[] args) {
        try {
            RsaEncryptor.createPublicPrivateKeyPair("public.key", "private.key");
            System.out.println("Key pair generated successfully!");
            System.out.println("Generated files: public.key and private.key");
        } catch (Exception e) {
            System.out.println("Error generating keys: " + e.getMessage());
        }
    }
}
