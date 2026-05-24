package Server;

import Cafeproject.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Server {
    private static List<MenuItem> menu = new ArrayList<>();
    private static final String MENU_PATH = "src/data/Menu.csv";
    private static final String ORDERS_FILE = "orders.txt";

    public static void main(String[] args) {
        loadMenu(MENU_PATH);
        System.out.println("Menu loaded from " + MENU_PATH);
        System.out.println("Starting multi-threaded server on port " + 3672);

        ExecutorService executor = Executors.newCachedThreadPool();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down server...");
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
            }
            System.out.println("Goodbye!");
        }));

        try (ServerSocket serverSocket = new ServerSocket(3672)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getInetAddress());
                executor.execute(() -> handleClient(clientSocket));
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    private static void loadMenu(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 4) continue;
                
                String name = parts[0].trim();
                String type = parts[1].trim();
                double price = Double.parseDouble(parts[2].trim());
                String extra = parts[3].trim();

                if (type.equalsIgnoreCase("food")) {
                    menu.add(new Food(name, price, extra));
                } else {
                    menu.add(new Drink(name, price, extra));
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to load menu: " + e.getMessage());
        }
    }

    private static void handleClient(Socket clientSocket) {
        try (PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {

            // 1. Send menu
            StringBuilder menuMsg = new StringBuilder("MENU\n");
            for (MenuItem item : menu) {
                menuMsg.append(item.getName()).append(" ($").append(item.getPrice()).append("),");
            }
            out.println(menuMsg.toString());
            out.println("");

            // 2. Read order
            String orderLine = in.readLine();
            if (orderLine == null || orderLine.equalsIgnoreCase("exit")) return;

            // 3. Process order with Exception Handling (2, 3, 4)
            String[] orderParts = orderLine.split("\\|");
            String itemsStr = orderParts[0].trim();
            String discountCode = orderParts.length > 1 ? orderParts[1].trim() : "NONE";

            // Exception Handling 1: Empty Input
            if (itemsStr.isEmpty()) {
                out.println("RECEIPT|ERROR: Order is empty. Please type something.");
                return;
            }

            String[] itemPairs = itemsStr.split(",");
            Checkout order = new Checkout();
            order.setDiscountCode(discountCode);
            StringBuilder receiptContent = new StringBuilder("RECEIPT");
            boolean hasValidItem = false;

            for (int i = 0; i < itemPairs.length - 1; i += 2) {
                String itemName = itemPairs[i].trim();
                String qtyStr = itemPairs[i+1].trim();

                try {
                    // Exception Handling 2: Not a Number (NumberFormatException) (doesn't enter a number in quantity)
                    int qty = Integer.parseInt(qtyStr);
                    
                    if (qty <= 0) {
                        receiptContent.append("|ERROR: Quantity for ").append(itemName).append(" must be positive.");
                        continue;
                    }

                    // Exception Handling 3: Misspelled Name (Null Check)
                    MenuItem found = menu.stream()
                            .filter(m -> m.getName().equalsIgnoreCase(itemName))
                            .findFirst().orElse(null);
                    if (found != null) {
                        for (int q = 0; q < qty; q++) {
                            order.addItem(found);
                        }
                        receiptContent.append("|").append(qty).append("x ").append(found.getName())
                                      .append(" ($").append(String.format("%.2f", found.calculatePrice() * qty)).append(")");
                        hasValidItem = true;
                    } else {
                        receiptContent.append("|ERROR: Item '").append(itemName).append("' not found.");
                    }
                } catch (NumberFormatException e) {
                    receiptContent.append("|ERROR: '").append(qtyStr).append("' is not a valid number.");
                }
            }

            if (!hasValidItem) {
                receiptContent.append("|------------------|No valid items were found in your order.");
                out.println(receiptContent.toString());
                return;
            }

            double total = order.calcTotal();
            receiptContent.append("|------------------")
                          .append("|Total: $").append(String.format("%.2f", total))
                          .append("|Discount Applied: ").append(discountCode);

            // send receipt
            out.println(receiptContent.toString());
            
            // log order
            logOrder(clientSocket.getInetAddress().toString(), itemsStr, total);

        } catch (Exception e) {
            System.err.println("Client handler error: " + e.getMessage());
        } finally {
            try { clientSocket.close(); } catch (IOException ignored) {}
            System.out.println("Client disconnected.");
        }
    }

    private static synchronized void logOrder(String clientIp, String details, double total) {
        try (FileWriter fw = new FileWriter(ORDERS_FILE, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(new Date() + " | IP: " + clientIp + " | Order: " + details + " | Total: $" + String.format("%.2f", total));
        } catch (IOException e) {
            System.err.println("Could not log order: " + e.getMessage());
        }
    }
}
