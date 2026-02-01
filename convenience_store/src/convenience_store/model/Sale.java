package convenience_store.model;

import java.sql.Timestamp;

public class Sale {
    private String saleId;
    private Timestamp saleDate;
    private double totalAmount;
    private String employeeName;
    private String paymentMethod;
    
    // Constructor đầy đủ
    public Sale(String saleId, Timestamp saleDate, double totalAmount, 
                String employeeName, String paymentMethod) {
        this.saleId = saleId;
        this.saleDate = saleDate;
        this.totalAmount = totalAmount;
        this.employeeName = employeeName;
        this.paymentMethod = paymentMethod;
    }
    
    // Constructor rỗng
    public Sale() {
    }
    
    // Getters và Setters
    public String getSaleId() {
        return saleId;
    }
    
    public void setSaleId(String saleId) {
        this.saleId = saleId;
    }
    
    public Timestamp getSaleDate() {
        return saleDate;
    }
    
    public void setSaleDate(Timestamp saleDate) {
        this.saleDate = saleDate;
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public String getEmployeeName() {
        return employeeName;
    }
    
    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    @Override
    public String toString() {
        return "Sale{" +
                "saleId='" + saleId + '\'' +
                ", saleDate=" + saleDate +
                ", totalAmount=" + totalAmount +
                ", employeeName='" + employeeName + '\'' +
                ", paymentMethod='" + paymentMethod + '\'' +
                '}';
    }
}