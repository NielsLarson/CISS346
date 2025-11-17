/*
 * Name: Ella Moshay and Niels Larson
 * Date: 11/16/2025
 * Description: Assignment 04 - Client
 */
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;
import java.security.PublicKey;
import java.util.Base64;

public class MessengerClient
{
    private InetAddress inetAddress;
    private int port;

    public MessengerClient(InetAddress inetAddress, int port)
    {
        this.inetAddress = inetAddress;
        this.port = port;
    }

    private PublicKey readServerPublicKey(Socket socket) throws Exception
    {
        BufferedReader keyReader =
                new BufferedReader(new InputStreamReader(socket.getInputStream()));

        String publicKeyAsBase64 = keyReader.readLine();
        byte[] keyBytes = Base64.getDecoder().decode(publicKeyAsBase64);

        return RsaEncryptor.getPublicKeyFromBytes(keyBytes);
    }

    public String sendEncryptedSecretKey(String messageType, String rawSecretKeyBase64)
    {
        String serverResponse = null;

        try
        {
            Socket socket = new Socket(inetAddress, port);

            PublicKey serverPublicKey = readServerPublicKey(socket);

            byte[] rawSecretKeyBytes = Base64.getDecoder().decode(rawSecretKeyBase64);

            String encryptedSecretKey =
                    RsaEncryptor.encryptMessageAsBase64String(rawSecretKeyBytes, serverPublicKey);

            String packet = messageType + "\n" + encryptedSecretKey;

            PrintWriter printWriter = new PrintWriter(socket.getOutputStream(), true);
            printWriter.println(packet);

            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(socket.getInputStream()));

            serverResponse = getServerResponse(reader);

            socket.close();
        }
        catch (Exception ex)
        {
            System.out.println(ex.getMessage());
        }

        return serverResponse;
    }

    public String sendMessage(String messageType, String priority, String encryptedMessage)
    {
        String serverResponse = null;

        try
        {
            Socket socket = new Socket(inetAddress, port);

            readServerPublicKey(socket);

            String packet = messageType + "\n" + priority + "\n" + encryptedMessage;

            PrintWriter printWriter = new PrintWriter(socket.getOutputStream(), true);
            printWriter.println(packet);

            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(socket.getInputStream()));

            serverResponse = getServerResponse(reader);

            socket.close();
        }
        catch (Exception ex)
        {
            System.out.println(ex.getMessage());
        }

        return serverResponse;
    }

    public String getMessage(String messageType, String priority)
    {
        String serverResponse = null;

        try
        {
            Socket socket = new Socket(inetAddress, port);

            readServerPublicKey(socket);

            String packet = messageType + "\n" + priority;

            PrintWriter printWriter = new PrintWriter(socket.getOutputStream(), true);
            printWriter.println(packet);

            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(socket.getInputStream()));

            serverResponse = getServerResponse(reader);

            socket.close();
        }
        catch (Exception ex)
        {
            System.out.println(ex.getMessage());
        }

        return serverResponse;
    }

    private static String getServerResponse(BufferedReader bufferedReader) throws Exception
    {
        StringBuilder stringBuilder = new StringBuilder();

        String fileline = bufferedReader.readLine();

        while (fileline != null)
        {
            stringBuilder.append(fileline);
            fileline = bufferedReader.readLine();
        }

        return stringBuilder.toString();
    }
}
