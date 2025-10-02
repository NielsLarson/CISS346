/*
 * Names: Ella Moshay, Niels Larson
 * Date: 9/29/2025
 * Description: Assignment 01 Part A - Key Generator – Generate Public/Private Key Pair
 */

public class KeyGenerator {
    public static void main(String[] args) {
        try {
            // Generate a public/private key pair and save them to files
            RsaEncryptor.createPublicPrivateKeyPair("public.key", "private.key");
            System.out.println("Key pair generated successfully!");
            System.out.println("Generated files: public.key and private.key");
        } catch (Exception e) {
            System.out.println("Error generating keys: " + e.getMessage());
        }
    }
}
