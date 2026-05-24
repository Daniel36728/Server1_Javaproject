package Cafeproject;
// child class 1
public class Food extends MenuItem {
    private String portion;

    public Food(String name, double price, String portion) {
        super(name, price);
        this.portion = portion;
    }
    @Override
    public double calculatePrice() {
        double total = getPrice();
        //size only increases if it's large.
        if (portion.equalsIgnoreCase("large")) {
            return total * 1.5;
        }
        return total;
    }
}
