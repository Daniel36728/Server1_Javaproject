package Cafeproject;
// child class 2
public class Drink extends MenuItem {
    private String size;

    public Drink(String name, double price, String size) {
        super(name, price);
        this.size = size;
    }

    @Override
    public double calculatePrice() {
        double total = getPrice();
        //change price depending on size.
        if (size.equalsIgnoreCase("large")) {
            return total * 1.4;
        } else if (size.equalsIgnoreCase("medium")) {
            return total * 1.25;
        }
        return total;
    }
}
