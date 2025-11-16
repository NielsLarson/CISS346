import javax.crypto.SecretKey;
import java.net.InetAddress;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;
import java.util.Scanner;

public class Program 
{
    public static void main(String[] args) 
    {
        final int port = 50444;
        final String EXIT_COMMAND = "10";
        final String PRODUCE_MESSAGE = "0";
        final String CONSUME_MESSAGE = "1";
        final String SECRET_KEY_EXCHANGE_MESSAGE = "2";

        try
        {
            Scanner keyboard = new Scanner(System.in);
            //String address = inetAddress.getHostAddress();
            InetAddress inetAddress = InetAddress.getLoopbackAddress();
            MessengerClient messengerClient = new MessengerClient(inetAddress, port);

            String publicKeyFilename = "public.key";
            String secretKeyFilename = "secret.key";

            AesEncryptor.generateSecretKey(secretKeyFilename);

            //Read secret key from file
            SecretKey secretKey = AesEncryptor.readSecretKeyFromFile(secretKeyFilename);

            byte[] secretKeyAsByteArray = secretKey.getEncoded();

            //Read server's public key from file
            PublicKey publicKey = RsaEncryptor.readPublicKeyFromFile(publicKeyFilename);

            //Use server's public key to encrypt the secret key as string
            String encryptedSecretKeyAsBase64String = RsaEncryptor.encryptMessageAsBase64String(secretKeyAsByteArray, publicKey);

            String serverResponse = messengerClient.sendEncryptedSecretKey(SECRET_KEY_EXCHANGE_MESSAGE, encryptedSecretKeyAsBase64String);

            System.out.print("Server response: " + serverResponse);
            System.out.println();
            System.out.println();

            System.out.print("Enter 0-Produce Message, 1-Consume Message, 10-Exit): ");
            String response = keyboard.nextLine();

            while(response.equals(EXIT_COMMAND) == false)
            {
                if (response.equals(PRODUCE_MESSAGE))
                {
                    System.out.print("Enter message priority (0-Low, 1-Medium, 2-High): ");
                    String priority = keyboard.nextLine();
    
                    System.out.print("Enter message: ");
                    String message = keyboard.nextLine();
    
                    //Use public key to encrypt the message as string
                    String encryptedMessage = AesEncryptor.encrypt(message, secretKey);
    
                    serverResponse = messengerClient.sendMessage(PRODUCE_MESSAGE, priority, encryptedMessage);

                    System.out.println("Server response: " + serverResponse);

                    System.out.println();
                }
                else if (response.equals(CONSUME_MESSAGE))
                {
                    System.out.print("Enter message priority (0-Low, 1-Medium, 2-High): ");
                    String priority = keyboard.nextLine();
                    
                    String encryptedMessage = messengerClient.getMessage(CONSUME_MESSAGE, priority);
                   
                    String decryptedMessage = AesEncryptor.decrypt(encryptedMessage, secretKey);

                    System.out.print("Decrypted message: ");
                    System.out.println(decryptedMessage);
                    System.out.println();
                }
                else System.out.println("Input error...");
               
                System.out.print("Enter 0-Produce Message, 1-Consume Message, 10-Exit): ");
                response = keyboard.nextLine();
            }

            keyboard.close();
        }
        catch (Exception ex)
        {
            System.out.println(ex.getMessage());
        }
    }
}
