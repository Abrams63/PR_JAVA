package dut.java.pr4.processing.model;

import lombok.Getter;

@Getter
public abstract class Product {
    private final String name;
    private final double price;

    protected Product(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public abstract String getCategory();

    public abstract String details();

    @Override
    public String toString() {
        return getCategory() + " «" + name + "» " + String.format("%.2f", price) + " грн (" + details() + ")";
    }
}
