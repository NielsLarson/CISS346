/*
 * Name: Niels Larson and Ella Moshay
 * Date: 10/18/2025
 * Description: Assignment 01 Part C
 */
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
            // Establish connection to the server
            System.out.println("Connecting to server...");
            Socket socket = new Socket(inetAddress, port);  
            // Send message to server
            System.out.println("Sending packet to remote server...");
            OutputStream outputStream = socket.getOutputStream();
            PrintWriter writer = new PrintWriter(outputStream, true);
            writer.println(messageType);
            writer.println(priority);
            writer.println(encryptedMessage);
            // Receive response from server
            System.out.println("Waiting for server response...");
            InputStream inputStream = socket.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            serverResponse = reader.readLine();

            socket.close();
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
            // Establish connection to the server
            System.out.println("Connecting to server...");
            Socket socket = new Socket(inetAddress, port);
            // Send message to server
            System.out.println("Sending packet to remote server...");
            OutputStream outputStream = socket.getOutputStream();
            PrintWriter writer = new PrintWriter(outputStream, true);
            writer.println(messageType);
            writer.println(priority);
            // Receive response from server
            System.out.println("Waiting for server response...");
            InputStream inputStream = socket.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            serverResponse = reader.readLine();

            socket.close();
        } 
        catch (Exception ex)
        {
            String message = ex.getMessage();

            System.out.println(message);
        }

        return serverResponse;
    }
}