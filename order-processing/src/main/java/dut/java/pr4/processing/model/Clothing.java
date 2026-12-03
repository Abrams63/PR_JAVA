package dut.java.pr4.processing.model;

import lombok.Builder;
import lombok.Getter;

@Getter
public class Clothing extends Product {
    private final String size;
    private final String material;

    @Builder
    public Clothing(String name, double price, String size, String material) {
        super(name, price);
        this.size = size;
        this.material = material;
    }

    @Override
    public String getCategory() {
        return "Одяг";
    }

    @Override
    public String details() {
        return "розмір " + size + ", " + material;
    }
}
