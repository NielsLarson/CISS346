/*
 * Name: Ella Moshay and Niels Larson
 * Date: 10/12/2025
 * Description: Assignment 01 Part B
 */
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.security.PrivateKey;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Utilities 
{
    static String getDateTimeStamp() 
	{
        // Get the current date and time
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy.MM.dd.H.m.s.a");
		String currentDateTime = formatter.format(new Date());

        return currentDateTime;
	}

    static void writeEncryptedMessageToFile(String priority, String encryptedMessage, String filename) throws Exception
    {
        // Open the file in append mode
        FileWriter fileWriter = new FileWriter(filename, true);
        String timestamp = getDateTimeStamp();
        // Write the timestamp, priority, and encrypted message to the file
        fileWriter.write(timestamp + "," + priority + "," + encryptedMessage + "\n");
        fileWriter.close();
    }
	
    static StringBuilder readEncryptedMessagesFromFile(String filename, PrivateKey privateKey) throws Exception
    {
        StringBuilder stringBuilder = new StringBuilder();
        // Open the file for reading
        BufferedReader bufferedReader = new BufferedReader(new FileReader(filename));
        String line = null;
        // Read each line from the file
        while ((line = bufferedReader.readLine()) != null) {
            // Split the line into timestamp, priority, and encrypted message
            String[] parts = line.split(",");
            // Check that there are exactly 3 parts
            if (parts.length == 3) {
                String timestamp = parts[0];
                String priority = parts[1];
                String encryptedMessage = parts[2];
                // Decrypt the message
                String decryptedMessage = RsaEncryptor.decryptMessageAsString(encryptedMessage, privateKey);
                stringBuilder.append("Timestamp: ").append(timestamp).append(", ");
                stringBuilder.append("Priority: ").append(priority).append(", ");
                stringBuilder.append("Decrypted Message: ").append(decryptedMessage).append("\n");
            }
        }
        // Close the reader
        bufferedReader.close();
        return stringBuilder;
    }

    static String consumeEncryptedMessageFromFile(String messagePriority, String filename, PrivateKey privateKey) throws Exception
    {
        List<String> lines = new ArrayList<>();
        StringBuilder consumedRecord = new StringBuilder();
        boolean messageFound = false;
        
        // Read all lines from the file
        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                // Split the line into timestamp, priority, and encrypted message
                String[] parts = line.split(",");
                
                // Check that there are exactly 3 parts and if priority matches
                if (parts.length == 3 && parts[1].equals(messagePriority) && !messageFound) {
                    // Found the first matching record - build formatted record
                    String timestamp = parts[0];
                    String priority = parts[1];
                    String encryptedMessage = parts[2];
                    String decryptedMessage = RsaEncryptor.decryptMessageAsString(encryptedMessage, privateKey);
                    
                    // Build the record using StringBuilder logic like readEncryptedMessagesFromFile
                    consumedRecord.append("Timestamp: ").append(timestamp).append(", ");
                    consumedRecord.append("Priority: ").append(priority).append(", ");
                    consumedRecord.append("Decrypted Message: ").append(decryptedMessage);
                    
                    messageFound = true;
                    // Don't add this line to the list (effectively deleting it)
                } else {
                    // Keep this line in the file
                    lines.add(line);
                }
            }
        }
        
        // Write the remaining lines back to the file
        try (FileWriter fileWriter = new FileWriter(filename)) {
            for (String line : lines) {
                fileWriter.write(line + "\n");
            }
        }
        
        // Return the formatted record or null if no message was found
        return messageFound ? consumedRecord.toString() : null;
    }
}