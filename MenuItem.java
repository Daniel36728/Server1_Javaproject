package Cafeproject;
// parent class
public abstract class MenuItem {
    private String name;
    private double price;
    public MenuItem(String name, double price) {
        this.name = name;
        this.price = price;
    }
    // getter functions and abstract function to calculate price depending on size and portion
    public String getName() {
        return name;
    }
    public double getPrice() {
        return price;
    }
    public abstract double calculatePrice();
}
