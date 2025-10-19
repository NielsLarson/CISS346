/*
 * Name: Ella Moshay and Niels Larson
 * Date: 10/18/2025
 * Description: Assignment 01 Part C
 */




import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.Buffer;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Utilities 
{
    static String getDateTimeStamp() 
	{
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
        Date date = new Date(); 
        return formatter.format(date);
	}

    static void writeEncryptedMessageToFile(String priority, String encryptedMessage, String filename) throws Exception
    {
        FileWriter fileWriter = new FileWriter(filename, true);
        PrintWriter printWriter = new PrintWriter(fileWriter);
        String timestamp = getDateTimeStamp();
        printWriter.println(timestamp);
        printWriter.println(priority + ":" + encryptedMessage);
        printWriter.println(""); // Third line (empty) to match the 3-line removal logic
        printWriter.close();
        fileWriter.close();
    }

    static String consumeEncryptedMessageFromFile(String messagePriority, String filename) throws Exception
    {
        File inputFile = new File(filename);
        if (!inputFile.exists()) 
        {
            return null;
        }
        
        String[] lines = new String[100]; // Initial capacity
        int lineCount = 0;
        BufferedReader reader = new BufferedReader(new FileReader(inputFile));
        String line;
        while ((line = reader.readLine()) != null)
        {
            if (lineCount >= lines.length) {
                // Resize array if needed
                String[] newLines = new String[lines.length * 2];
                for (int j = 0; j < lines.length; j++) {
                    newLines[j] = lines[j];
                }
                lines = newLines;
            }
            lines[lineCount] = line;
            lineCount++;
        }
        reader.close();
        String encryptedMessage = null;
        boolean messageFound = false;

        for (int i = 0; i < lineCount; i++)
        {
            if (i + 2 < lineCount)
            {
                String priorityLine = lines[i + 1];
                if (priorityLine.startsWith(messagePriority + ":"))
                {
                    encryptedMessage = priorityLine.substring((messagePriority + ":").length());
                    messageFound = true;
                    // Shift remaining lines to remove the 3 lines (timestamp, priority, message)
                    for (int j = i; j < lineCount - 3; j++) {
                        lines[j] = lines[j + 3];
                    }
                    lineCount -= 3;
                    break;
                }
            }
        }

        if (messageFound)
        {
            FileOutputStream outputStream = new FileOutputStream(inputFile, false);
            PrintWriter writer = new PrintWriter(outputStream);
            for (int i = 0; i < lineCount; i++)
            {
                writer.println(lines[i]);
            }
            writer.close();
            outputStream.close();
        }
        return encryptedMessage;
    }
}
