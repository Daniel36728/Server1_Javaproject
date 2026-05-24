package Cafeproject;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        // opening the port
        try (Socket socket = new Socket("localhost", 3672);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner sc = new Scanner(System.in)) {

            System.out.println("Connected to Cafe Server");

            // receive and display menu
            System.out.println("\n --- MENU ---");
            String line;
            while ((line = in.readLine()) != null) {
                if (line.equals("MENU")) continue;
                if (line.isEmpty()) break;
                String[] items = line.split(",");
                for (String item : items) {
                    if (!item.isEmpty()) System.out.println("• " + item);
                }
            }
            System.out.println(" ------------\n");

            // get order from user
            System.out.println("Enter order (ItemName,Qty,ItemName,Qty) or 'exit'");
            System.out.println("Optional: Add '|DISCOUNT' at the end");
            System.out.print("Your order: ");
            String orderInput = sc.nextLine();
            if (orderInput.equalsIgnoreCase("exit")) {
                out.println("exit");
                return;
            }
            // send order
            out.println(orderInput);
            // receive receipt
            String receipt = in.readLine();
            if (receipt != null) {
                System.out.println("\nRECEIPT\n" + receipt.replace("|", "\n"));
            } else {
                System.err.println("No response from server.");
            }
            //get error
        } catch (IOException e) {
            System.err.println("Connection failed: " + e.getMessage());
        }
    }
}