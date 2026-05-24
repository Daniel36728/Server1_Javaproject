package Server;

import java.io.*;
import java.util.*;

public class ReportGenerator {
    private static final String ORDERS_FILE = "src/Cafeproject/data/orders.txt";

    public static void main(String[] args) {
        File file = new File(ORDERS_FILE);
        if (!file.exists()) {
            System.out.println("No orders logged yet.");
            return;
        }

        double totalSales = 0;
        int orderCount = 0;
        Map<String, Integer> itemPopularity = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    orderCount++;
                    String[] parts = line.split("\\|");
                    String totalPart = parts[3].trim().replace("Total: $", "");
                    totalSales += Double.parseDouble(totalPart);

                    String orderDetails = parts[2].trim().replace("Order: ", "");
                    String[] items = orderDetails.split(",");
                    for (int i = 0; i < items.length - 1; i += 2) {
                        String name = items[i].trim();
                        int qty = Integer.parseInt(items[i+1].trim());
                        itemPopularity.put(name, itemPopularity.getOrDefault(name, 0) + qty);
                    }
                } catch (Exception e) {
                    // Skip malformed lines
                }
            }

            System.out.println("--- CAFE SALES REPORT ---");
            System.out.println("Generated on: " + new Date());
            System.out.println("Total Orders: " + orderCount);
            System.out.println("Total Revenue: $" + String.format("%.2f", totalSales));
            System.out.println("\nMost Popular Items:");
            itemPopularity.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .forEach(entry -> System.out.println("- " + entry.getKey() + ": " + entry.getValue() + " sold"));
            System.out.println("-------------------------");

        } catch (IOException e) {
            System.err.println("Error reading orders: " + e.getMessage());
        }
    }
}
