import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Scanner;

public class Program 
{
    public static void main(String[] args) 
    {
        Scanner keyboard = new Scanner(System.in);
       
        try
        {
            final String EXIT_COMMAND = "10";
            String publicKeyFilename = "public.key";
            String privateKeyFilename = "private.key";
            String textFilename = "EncryptedMessages.txt";

            //Read public key from file
            PublicKey publicKey = RsaEncryptor.readPublicKeyFromFile(publicKeyFilename);
        
            //Read private key from file
            PrivateKey privateKey = RsaEncryptor.readPrivateKeyFromFile(privateKeyFilename);
            
            System.out.print("Enter message priority (0-Low, 1-Medium, 2-High, 10-Exit): ");
            String response = keyboard.nextLine();

            String encryptedMessage = null;

            while(response.equals(EXIT_COMMAND) == false)
            {
        
                if (!response.equals("0") && !response.equals("1") && !response.equals("2") && !response.equals("10")) {
                System.out.println("Please enter 0, 1, 2, or 10");
                System.out.print("Enter message priority (0-Low, 1-Medium, 2-High, 10-Exit): ");
                response = keyboard.nextLine();
                continue;
                } else {
                String priority = response;

                System.out.print("Enter message: ");
                String message = keyboard.nextLine();

                //Use public key to encrypt the message as string
                encryptedMessage = RsaEncryptor.encryptMessageAsString(message, publicKey);

                //Write encrypted message to file
                Utilities.writeEncryptedMessageToFile(priority, encryptedMessage, textFilename);

                System.out.println();
                System.out.print("Enter message priority (0-Low, 1-Medium, 2-High, 10-Exit): ");
                response = keyboard.nextLine();
                }
            }

            keyboard.close();

            //Read records from file 
            StringBuilder records = Utilities.readEncryptedMessagesFromFile(textFilename, privateKey);

            // Consume the first high-priority message
            String consumedMessage = Utilities.consumeEncryptedMessageFromFile("2", textFilename, privateKey);
            if (consumedMessage != null) {
                System.out.println("Consumed high-priority message: " + consumedMessage);
            } else {
                System.out.println("No high-priority message found.");
            }

            //Output records
            System.out.println();
            System.out.println("Decrypted messages read from " + textFilename + "...\n");
            System.out.println(records.toString());
        }
        catch (Exception ex)
        {
            System.out.println(ex.getMessage());
        }
    }
}
