/*
 * Name: Ella Moshay and Niels Larson
 * Date: 10/30/2025
 * Description: Assignment 02 Part B
 */
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("Enter 0-Get Signed Document, 10-Exit: ");
                int choice = scanner.nextInt();
                scanner.nextLine();
                if (choice == 10) break;

                System.out.print("Enter document name: ");
                String documentName = scanner.nextLine();
                // Connect to server
                System.out.println("\nConnecting to server...");
                Socket socket = new Socket("127.0.0.1", 50444);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                // Send document name to server
                System.out.println("Sending packet to remote server...");
                out.println(documentName);
                // Read response from server
                System.out.println("Reading response from remote server...");
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                String receivedPackage = sb.toString();
                // Output package components
                DigitalSignaturePackage.outputPackageComponents(receivedPackage);
                // Verify the package
                boolean valid = DigitalSignaturePackage.verifyPackage(receivedPackage);
                System.out.println("Digital signature is valid: " + valid + "\n");

                socket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}