import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.PrivateKey;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Utilities {
    
    //Appends text to a file
    public static void appendToFile(String filename, String content) {
        try {
            Files.write(Paths.get(filename), content.getBytes(), 
                       StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception e) {
            System.out.println("Error writing to file: " + e.getMessage());
        }
    }
    
    //Writes an encrypted message with timestamp and priority to file
    public static void writeEncryptedMessageToFile(String priority, String encryptedMessage, String filename) {
        String timestamp = getDateTimeStamp();
        String record = String.format("%s|%s|%s\n", timestamp, priority, encryptedMessage);
        appendToFile(filename, record);
    }
    
    //Reads encrypted messages from file and returns decrypted content
    public static StringBuilder readEncryptedMessagesFromFile(String filename, PrivateKey privateKey) {
        StringBuilder records = new StringBuilder();
        try (Scanner fileScanner = new Scanner(new File(filename))) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    String timestamp = parts[0];
                    String priority = parts[1];
                    String encryptedMessage = parts[2];
                    
                    try {
                        String decryptedMessage = RsaEncryptor.decryptMessageAsString(encryptedMessage, privateKey);
                        String priorityText = getPriorityText(priority);
                        records.append(String.format("Timestamp: %s, Priority: %s, Message: %s\n", 
                                                    timestamp, priorityText, decryptedMessage));
                    } catch (Exception e) {
                        records.append(String.format("Timestamp: %s, Priority: %s, Message: [Decryption failed]\n", 
                                                    timestamp, priority));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error reading from file: " + e.getMessage());
        }
        return records;
    }
    
    //Generates a timestamp in the format YYYY.MM.DD.H.M.S.AMPM
    private static String getDateTimeStamp() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd.H.m.s.a");
        return now.format(formatter);
    }
    
    //Converts priority number to descriptive text
    private static String getPriorityText(String priority) {
        switch (priority) {
            case "0": return "Low";
            case "1": return "Medium";
            case "2": return "High";
            default: return priority;
        }
    }
    
    //Checks if a file exists
    public static boolean fileExists(String filename) {
        return Files.exists(Paths.get(filename));
    }
}
