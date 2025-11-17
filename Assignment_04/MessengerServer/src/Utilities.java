/*
 * Name: Ella Moshay and Niels Larson
 * Date: 11/16/2025
 * Description: Assignment 04 - Utilities
 */
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;

public class Utilities 
{
    static String getDateTimeStamp() 
	{
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss.a");
        return sdf.format(new Date());
	}

    public static void writeEncryptedMessageToFile(String priority, String encryptedMessage, String filename) throws Exception
    {
        FileWriter writer = new FileWriter(filename, true);
        writer.write(priority + "," + encryptedMessage + System.lineSeparator());
        writer.close();
    }

    static void writeDecryptedMessageToFile(String decryptedMessage, String filename) throws Exception
    {
        PrintWriter pw = new PrintWriter(new FileWriter(filename, true));
        pw.println(decryptedMessage);
        pw.close();
    }

    public static String consumeEncryptedMessageFromFile(String priority, String filename) throws Exception
    {
        List<String> lines = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new FileReader(filename));

        String result = null;
        String line;

        while ((line = reader.readLine()) != null)
        {
            String[] parts = line.split(",", 2);
            if (parts.length == 2 && parts[0].equals(priority) && result == null)
            {
                result = parts[1];
            }
            else
            {
                lines.add(line);
            }
        }
        reader.close();

        FileWriter writer = new FileWriter(filename, false);
        for (String l : lines) writer.write(l + System.lineSeparator());
        writer.close();

        return result == null ? "" : result;
    }

}

