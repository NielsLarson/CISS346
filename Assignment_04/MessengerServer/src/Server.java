/*
 * Name: Ella Moshay and Niels Larson
 * Date: 11/16/2025
 * Description: Assignment 04 - Server
 */
import javax.crypto.SecretKey;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.PrivateKey;
import java.util.Base64;

public class Server
{
    static final String NO_PRIORITY_1_MESSAGES = "NO_PRIORITY_1_MESSAGES";
    static final String NO_PRIORITY_2_MESSAGES = "NO_PRIORITY_2_MESSAGES";
    static final String NO_PRIORITY_3_MESSAGES = "NO_PRIORITY_3_MESSAGES";

    static final String PRODUCE_MESSAGE_STRING = "PRODUCE_MESSAGE";
    static final String CONSUME_MESSAGE_STRING = "CONSUME_MESSAGE";
    static final String SECRET_KEY_EXCHANGE_STRING = "SECRET_KEY_EXCHANGE_MESSAGE";

    static final String PRODUCE_MESSAGE = "0";
    static final String CONSUME_MESSAGE = "1";
    static final String SECRET_KEY_EXCHANGE = "2";

    static final String privateKeyFilename = "private.key";
    static final String encryptedMessagesTextFilename = "EncryptedMessages.txt";
    static final String decryptedMessagesTextFilename = "DecryptedMessages.txt";

    static SecretKey secretKey = null;

    public static void start(int port) throws Exception
    {
        System.out.println("Running server on port " + port + "...\n");

        boolean listenForConnections = true;

        ServerSocket serverSocket = new ServerSocket(port, 0, InetAddress.getLoopbackAddress());
        serverSocket.setReuseAddress(true);

        RsaEncryptor.createPublicPrivateKeyPair("public.key", "private.key");

        while (listenForConnections)
        {
            System.out.println("Waiting for the client connection...\n");

            Socket clientSocket = serverSocket.accept();

            InetAddress inetAddress = clientSocket.getInetAddress();
            String hostAddress = inetAddress.getHostAddress();

            System.out.println("Client connection received from " + hostAddress);

            InputStream inputStream = clientSocket.getInputStream();
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

            OutputStream outputStream = clientSocket.getOutputStream();
            PrintWriter printWriter = new PrintWriter(outputStream, true);

            String publicKeyContents =
                    Base64.getEncoder().encodeToString(
                            RsaEncryptor.readPublicKeyFromFile("public.key").getEncoded()
                    );
            printWriter.println(publicKeyContents);
            printWriter.flush();

            String messageType = bufferedReader.readLine();

            if (messageType.equals(SECRET_KEY_EXCHANGE))
            {
                System.out.println("Message type received: " + SECRET_KEY_EXCHANGE_STRING);
                System.out.println();

                String encryptedSecretKeyAsBase64String = bufferedReader.readLine();

                PrivateKey privateKey = RsaEncryptor.readPrivateKeyFromFile(privateKeyFilename);

                byte[] decryptedKeyBytes =
                        RsaEncryptor.decryptBase64StringAsByteArray(encryptedSecretKeyAsBase64String, privateKey);

                String serverKeyBase64 = Base64.getEncoder().encodeToString(decryptedKeyBytes);
                System.out.println("SERVER AES key (Base64): " + serverKeyBase64);

                secretKey = AesEncryptor.generateSecretKeyFromByteArray(decryptedKeyBytes);

                printWriter.println("Message type received: " + SECRET_KEY_EXCHANGE_STRING);
            }
            else if (messageType.equals(PRODUCE_MESSAGE))
            {
                System.out.println("Message type received: " + PRODUCE_MESSAGE_STRING);
                System.out.println();

                String priority = bufferedReader.readLine();
                String encryptedMessage = bufferedReader.readLine();

                Utilities.writeEncryptedMessageToFile(priority, encryptedMessage, encryptedMessagesTextFilename);

                String decryptedMessage = AesEncryptor.decrypt(encryptedMessage, secretKey);

                Utilities.writeDecryptedMessageToFile(decryptedMessage, decryptedMessagesTextFilename);

                printWriter.println("Message type received: " + PRODUCE_MESSAGE_STRING);
            }
            else if (messageType.equals(CONSUME_MESSAGE))
            {
                System.out.println("Message type received: " + CONSUME_MESSAGE_STRING);
                System.out.println();

                String priority = bufferedReader.readLine();

                String encryptedMessage =
                        Utilities.consumeEncryptedMessageFromFile(priority, encryptedMessagesTextFilename);

                printWriter.println(encryptedMessage);
            }

            printWriter.close();
            bufferedReader.close();
            clientSocket.close();
        }

        // Unreachable code
        serverSocket.close();
    }
}
