package hospital.model.pharmacy;

import java.io.Serializable;

import hospital.persistence.Identifiable;

// Owner: Jehan
public class Medication implements Identifiable, Serializable {
    private String ID;
    private String name;
    private String category;
    private double unitPrice;
    private int stock;
    private int reorderLevel;

    public Medication(String ID, String name, String category, double unitPrice, int stock, int reorderLevel) {
        this.ID = ID;
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.stock = stock;
        this.reorderLevel = reorderLevel;
    }
    
    public boolean isLowStock(int value){
        return this.stock < value || this.stock == 0;
    }
    
    public void deduct(int value){
        if (value <= 0 || value > stock) throw new IllegalArgumentException("Not enough stock or invalid amount.");
        this.stock -= value;
    }
    
    public void addStock(int value){
     this.stock = this.stock + value;}
    
    // SETTERS & GETTERS

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getStock() {
        return stock;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setID(String ID) {
        this.ID = ID;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    @Override
    public String getId() {
          return ID;
    }
    
    
    
}
