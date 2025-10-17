import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

public class MessengerClient
{
    private InetAddress inetAddress;
    private int port;

    public MessengerClient(InetAddress inetAddress, int port)
    {
        this.inetAddress = inetAddress;
        this.port = port;
    }

    public String sendMessage(String messageType, String priority, String encryptedMessage)
    {
        String serverResponse = null;

        try 
        {
            














        } 
        catch (Exception ex)
        {
            String message = ex.getMessage();

            System.out.println(message);
        }
       
        return serverResponse;
    }

    public String getMessage(String messageType, String priority)
    {
        String serverResponse = null;

        try 
        {
            







        } 
        catch (Exception ex)
        {
            String message = ex.getMessage();

            System.out.println(message);
        }
       
        return serverResponse;
    }
}