package com.example.smi002;

public class InvoiceItem {
    public int itemId;
    public String itemName;
    public double quantity;
    public double price;

    public InvoiceItem(int itemId, String itemName, double quantity, double price) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.price = price;
    }

    public double getTotal() {
        return quantity * price;
    }
}
