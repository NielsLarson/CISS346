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

            keyboard.close();

            //Read records from file 
            StringBuilder records = Utilities.readEncryptedMessagesFromFile(textFilename, privateKey);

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

    private static String getDateTimeStamp() {
        return "2025.01.01.0.0.0.AM"; // Placeholder for actual timestamp generation
    }

    private static void writeEncryptedMessageToFile(String priority, String encryptedMessage, String filename) {
        String timestamp = getDateTimeStamp();
        String record = String.format("%s|%s|%s\n", timestamp, priority, encryptedMessage);
        Utilities.appendToFile(filename, record);
    }

    private static StringBuilder readEncryptedMessagesFromFile(String filename, PrivateKey privateKey) {
        StringBuilder records = new StringBuilder();
        try (Scanner fileScanner = new Scanner(new java.io.File(filename))) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    String timestamp = parts[0];
                    String priority = parts[1];
                    String encryptedMessage = parts[2];
                    String decryptedMessage = RsaEncryptor.decryptMessageAsString(encryptedMessage, privateKey);
                    records.append(String.format("Timestamp: %s, Priority: %s, Message: %s\n", timestamp, priority, decryptedMessage));
                }
            }
        } catch (Exception e) {
            System.out.println("Error reading from file: " + e.getMessage());
        }
        return records;
    }
}
