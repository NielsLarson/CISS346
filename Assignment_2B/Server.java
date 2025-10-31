/*
 * Name: Ella Moshay and Niels Larson
 * Date: 10/30/2025
 * Description: Assignment 02 Part B
 */
import java.io.*;
import java.net.*;
import java.security.*;

public class Server {
    public static void main(String[] args) {
        int port = 50444;
        System.out.println("Running server on port " + port + "...");
        // Start server socket
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            // Generate RSA key pair
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(2048);
            KeyPair keyPair = keyGen.generateKeyPair();
            PrivateKey privateKey = keyPair.getPrivate();
            PublicKey publicKey = keyPair.getPublic();

            while (true) {
                System.out.println("Waiting for the client connection...");
                Socket socket = serverSocket.accept();
                System.out.println("Client connection received from " + socket.getInetAddress());
                // Set up input and output streams
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                String documentName = in.readLine();
                System.out.println("Document name received: " + documentName);
                // Read the document content
                String message = DigitalSignature.readMessageFromFile(documentName);
                // Create digital signature
                byte[] signature = DigitalSignature.create(message.getBytes(), privateKey);
                // Create digital certificate
                DigitalCertificate cert = new DigitalCertificate(
                    "Never Crash Software Services",
                    "NCSS.com",
                    "support@ncss.com",
                    publicKey
                );
                // Create digital signature package
                String packageMsg = DigitalSignaturePackage.createPackage(message, signature, cert);
                // Send the package to the client
                out.println(packageMsg);
                System.out.println("Sending signed document...\n");

                socket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
