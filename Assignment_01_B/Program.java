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
            final String PRODUCE_MESSAGE = "0";
            final String CONSUME_MESSAGE = "1"; 
            final String DISPLAY_ENCRYPTED_MESSAGE_FILE = "2";
            String publicKeyFilename = "public.key";
            String privateKeyFilename = "private.key";
            String textFilename = "EncryptedMessages.txt";

            //Generate public-private key pair
            RsaEncryptor.createPublicPrivateKeyPair(publicKeyFilename, privateKeyFilename);

            //Read public key from file
            PublicKey publicKey = RsaEncryptor.readPublicKeyFromFile(publicKeyFilename);
        
            //Read private key from file
            PrivateKey privateKey = RsaEncryptor.readPrivateKeyFromFile(privateKeyFilename);
            
            System.out.print("Enter 0-Produce Message, 1-Consume Message, 2-Display Encrypted Message File, 10-Exit): ");
            String response = keyboard.nextLine();

            String encryptedMessage = null;

            while(response.equals(EXIT_COMMAND) == false)
            {
                if (response.equals(PRODUCE_MESSAGE))
                {
                    System.out.print("Enter message priority (0-Low, 1-Medium, 2-High): ");
                    String priority = keyboard.nextLine();
    
                    System.out.print("Enter message: ");
                    String message = keyboard.nextLine();
    
                    //Use public key to encrypt the message as string
                    encryptedMessage = RsaEncryptor.encryptMessageAsString(message, publicKey);
    
                    //Write encrypted message to file as String
                    Utilities.writeEncryptedMessageToFile(priority, encryptedMessage, textFilename);

                    System.out.println();
                }
                else if (response.equals(CONSUME_MESSAGE))
                {
                    System.out.print("Enter message priority (0-Low, 1-Medium, 2-High): ");
                    String priority = keyboard.nextLine();

                    String consumedRecord = Utilities.consumeEncryptedMessageFromFile(priority, textFilename, privateKey);
                    
                    System.out.println();
                    System.out.println("Consumed record read from " + textFilename + "...");
                    System.out.println(consumedRecord);
                    System.out.println();
                }
                else if (response.equals(DISPLAY_ENCRYPTED_MESSAGE_FILE))
                {
                    //Read records from file 
                    StringBuilder records = Utilities.readEncryptedMessagesFromFile(textFilename, privateKey);

                    //Output records
                    System.out.println();
                    System.out.println("Decrypted messages read from " + textFilename + "...\n");
                    System.out.println(records.toString());
                }
                else System.out.println("Input error...");
               
                System.out.print("Enter 0-Produce Message, 1-Consume Message, 2-Display Encrypted Message File, 10-Exit): ");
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
