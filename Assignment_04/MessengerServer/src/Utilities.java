import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;

public class Utilities 
{
    static String getDateTimeStamp() 
	{
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss.a");
        return sdf.format(new Date());
	}

    static void writeEncryptedMessageToFile(String priority, String encryptedMessage, String filename) throws Exception
    {
        PrintWriter pw = new PrintWriter(new FileWriter(filename, true));

        pw.println(getDateTimeStamp());
        pw.println(priority);
        pw.println(encryptedMessage);

        pw.close();
    }

    static void writeDecryptedMessageToFile(String decryptedMessage, String filename) throws Exception
    {
        PrintWriter pw = new PrintWriter(new FileWriter(filename, true));
        pw.println(decryptedMessage);
        pw.close();
    }

    static String consumeEncryptedMessageFromFile(String priority, String filename) throws Exception
    {
        File file = new File(filename);

        if (!file.exists())
            return "NO_PRIORITY_" + priority + "_MESSAGES";

        BufferedReader br = new BufferedReader(new FileReader(file));

        ArrayList<String> lines = new ArrayList<>();

        String line;
        while ((line = br.readLine()) != null)
            lines.add(line);

        br.close();

        // Records are in groups of 3 lines: timestamp, priority, encryptedMessage
        for (int i = 0; i < lines.size(); i += 3)
        {
            String filePriority = lines.get(i + 1);

            if (filePriority.equals(priority))
            {
                String encryptedMessage = lines.get(i + 2);

                // Remove this record
                lines.remove(i);     // timestamp
                lines.remove(i);     // priority
                lines.remove(i);     // encrypted message

                // Rewrite file without the consumed entry
                PrintWriter pw = new PrintWriter(new FileWriter(filename));
                for (String s : lines)
                    pw.println(s);
                pw.close();

                return encryptedMessage;
            }
        }

        return "NO_PRIORITY_" + priority + "_MESSAGES";
    }
}

