package com.example.listadecompras.model;

import java.util.Date;

public class ShoppingItem {
    private int id;
    private String productName;
    private String status; // "pendiente" o "comprado"
    private Date date;

    public ShoppingItem() {
        this.date = new Date();
        this.status = "pendiente";
    }

    public ShoppingItem(String productName) {
        this.productName = productName;
        this.date = new Date();
        this.status = "pendiente";
    }

    public ShoppingItem(int id, String productName, String status, Date date) {
        this.id = id;
        this.productName = productName;
        this.status = status;
        this.date = date;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public boolean isPurchased() {
        return "comprado".equals(status);
    }

    public void markAsPurchased() {
        this.status = "comprado";
    }

    public void markAsPending() {
        this.status = "pendiente";
    }
}
