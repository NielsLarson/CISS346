/*
 * Names: Ella Moshay, Niels Larson
 * Date: 9/29/2025
 * Description: Assignment 01 Part A - RSA Encryption – Write and Read Encrypted Messages Message Producer
 */

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.security.PrivateKey;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Utilities 
{
    static String getDateTimeStamp() 
	{
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy.MM.dd.H.m.s.a");
		String currentDateTime = formatter.format(new Date());

        return currentDateTime;
	}

    static void writeEncryptedMessageToFile(String priority, String encryptedMessage, String filename) throws Exception
    {
        FileWriter fileWriter = new FileWriter(filename, true);
        String timestamp = getDateTimeStamp();
        fileWriter.write(timestamp + "," + priority + "," + encryptedMessage + "\n");
        fileWriter.close();
    }
	
    static StringBuilder readEncryptedMessagesFromFile(String filename, PrivateKey privateKey) throws Exception
    {
        StringBuilder stringBuilder = new StringBuilder();
        BufferedReader bufferedReader = new BufferedReader(new FileReader(filename));
        String line = null;
        while ((line = bufferedReader.readLine()) != null) {
            String[] parts = line.split(",");
            if (parts.length == 3) {
                String timestamp = parts[0];
                String priority = parts[1];
                String encryptedMessage = parts[2];
                String decryptedMessage = RsaEncryptor.decryptMessageAsString(encryptedMessage, privateKey);
                stringBuilder.append("Timestamp: ").append(timestamp).append(", ");
                stringBuilder.append("Priority: ").append(priority).append(", ");
                stringBuilder.append("Decrypted Message: ").append(decryptedMessage).append("\n");
            }
        }
        bufferedReader.close();
        return stringBuilder;
    }
}
