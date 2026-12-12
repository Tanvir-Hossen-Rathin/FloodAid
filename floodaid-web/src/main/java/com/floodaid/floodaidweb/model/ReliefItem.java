package com.floodaid.floodaidweb.model;

public class ReliefItem {
    private String name;
    private int quantity;
    private String unit;

    public ReliefItem() {}

    public ReliefItem(String name, int quantity, String unit) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
    }

    public void addQuantity(int amount) { quantity += amount; }

    public boolean reduceQuantity(int amount) {
        if (amount <= 0 || amount > quantity) return false;
        quantity -= amount;
        return true;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}