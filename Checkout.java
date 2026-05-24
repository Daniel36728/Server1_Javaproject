package Cafeproject;
import java.util.*;
// interface to apply a discount if a discount code is entered.
interface Discountable {
    String[] DISCOUNT_CODES = {"I demand a discount", "Discount123"};
    double applyDiscount(double subtotal);
}

public class Checkout implements Discountable {
    //list of the items entered by the user
    private List<MenuItem> items;
    private String discountCode = "NONE";
    //if no discount codes are entered, the discount code initializes to NONE, not equal to one of the discount codes.
    public Checkout() {
        this.items = new ArrayList<>();
    }

    public void addItem(MenuItem item) {
        items.add(item);
    }

    public void setDiscountCode(String code) {
        this.discountCode = code;
    } //user input

    public double calcTotal() {
        double subtotal = 0.0;
        //add the price of each entered item together
        for (MenuItem item : items) {
            subtotal += item.calculatePrice();
        }
        return applyDiscount(subtotal);
    }

    @Override
    public double applyDiscount(double subtotal) {
        //check if the entered discount code matches the available discount codes
        if (discountCode.equals(DISCOUNT_CODES[0]) || discountCode.equals(DISCOUNT_CODES[1])) {
            return subtotal * 0.5; // 50% discount
        }
        return subtotal;
    }
    //display items
    public List<MenuItem> getItems() {
        return items;
    }
}
