package hospital.model.billing;

// Owner: Jehan

import java.time.LocalDateTime;

public class Payment implements java.io.Serializable {
    private double amount;
    private LocalDateTime date;
    private String method;

    public Payment(double amount, LocalDateTime date, String method) {
        this.amount = amount;
        this.date = date;
        this.method = method;
    }
    
    // SETTERS & GETTERS 

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getMethod() {
        return method;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public void setMethod(String method) {
        this.method = method;
    }
    
}
