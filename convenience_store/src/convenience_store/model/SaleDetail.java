package convenience_store.model;

public class SaleDetail {
    private int detailId;
    private String saleId;
    private String productId;
    private String productName; // Thêm tên sản phẩm để hiển thị
    private int quantity;
    private double unitPrice;
    private double subtotal;
    
    // Constructor đầy đủ
    public SaleDetail(int detailId, String saleId, String productId, 
                      String productName, int quantity, double unitPrice, double subtotal) {
        this.detailId = detailId;
        this.saleId = saleId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }
    
    // Constructor không có detailId (cho insert)
    public SaleDetail(String saleId, String productId, String productName, 
                      int quantity, double unitPrice) {
        this.saleId = saleId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = quantity * unitPrice;
    }
    
    // Constructor rỗng
    public SaleDetail() {
    }
    
    // Getters và Setters
    public int getDetailId() {
        return detailId;
    }
    
    public void setDetailId(int detailId) {
        this.detailId = detailId;
    }
    
    public String getSaleId() {
        return saleId;
    }
    
    public void setSaleId(String saleId) {
        this.saleId = saleId;
    }
    
    public String getProductId() {
        return productId;
    }
    
    public void setProductId(String productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.subtotal = quantity * unitPrice; // Tự động tính lại
    }
    
    public double getUnitPrice() {
        return unitPrice;
    }
    
    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
        this.subtotal = quantity * unitPrice; // Tự động tính lại
    }
    
    public double getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
    
    @Override
    public String toString() {
        return "SaleDetail{" +
                "detailId=" + detailId +
                ", saleId='" + saleId + '\'' +
                ", productId='" + productId + '\'' +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", subtotal=" + subtotal +
                '}';
    }
}