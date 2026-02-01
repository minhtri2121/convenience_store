package convenience_store.dao;

import convenience_store.model.Sale;
import convenience_store.model.SaleDetail;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {
    
    private ProductDAO productDAO;
    
    public SaleDAO() {
        productDAO = new ProductDAO();
    }
    
    // Tạo hóa đơn mới (bao gồm cả chi tiết) - ĐÃ SỬA LỖI
    public boolean createSale(Sale sale, List<SaleDetail> saleDetails) {
        Connection conn = null;
        PreparedStatement pstmtSale = null;
        PreparedStatement pstmtDetail = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Bắt đầu transaction
            
            // 1. Insert vào bảng sales
            String sqlSale = "INSERT INTO sales (sale_id, sale_date, total_amount, employee_name, payment_method) " +
                            "VALUES (?, ?, ?, ?, ?)";
            
            pstmtSale = conn.prepareStatement(sqlSale);
            pstmtSale.setString(1, sale.getSaleId());
            pstmtSale.setTimestamp(2, sale.getSaleDate());
            pstmtSale.setDouble(3, sale.getTotalAmount());
            pstmtSale.setString(4, sale.getEmployeeName());
            pstmtSale.setString(5, sale.getPaymentMethod());
            
            int saleResult = pstmtSale.executeUpdate();
            System.out.println("Insert sale result: " + saleResult);
            
            // 2. Insert vào bảng sale_details và cập nhật tồn kho
            String sqlDetail = "INSERT INTO sale_details (sale_id, product_id, quantity, unit_price, subtotal) " +
                              "VALUES (?, ?, ?, ?, ?)";
            
            pstmtDetail = conn.prepareStatement(sqlDetail);
            
            for (SaleDetail detail : saleDetails) {
                // Insert chi tiết
                pstmtDetail.setString(1, sale.getSaleId());
                pstmtDetail.setString(2, detail.getProductId());
                pstmtDetail.setInt(3, detail.getQuantity());
                pstmtDetail.setDouble(4, detail.getUnitPrice());
                pstmtDetail.setDouble(5, detail.getSubtotal());
                
                int detailResult = pstmtDetail.executeUpdate();
                System.out.println("Insert detail result: " + detailResult);
                
                // Giảm số lượng tồn kho
                String sqlUpdateStock = "UPDATE products SET quantity = quantity - ? WHERE product_id = ?";
                try (PreparedStatement pstmtStock = conn.prepareStatement(sqlUpdateStock)) {
                    pstmtStock.setInt(1, detail.getQuantity());
                    pstmtStock.setString(2, detail.getProductId());
                    int stockResult = pstmtStock.executeUpdate();
                    System.out.println("Update stock result: " + stockResult);
                }
            }
            
            conn.commit(); // Commit transaction
            System.out.println("Transaction committed successfully!");
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error in createSale:");
            e.printStackTrace();
            
            // Rollback nếu có lỗi
            if (conn != null) {
                try {
                    System.out.println("Rolling back transaction...");
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
            
        } finally {
            // Đóng resources
            try {
                if (pstmtDetail != null) pstmtDetail.close();
                if (pstmtSale != null) pstmtSale.close();
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    // Lấy tất cả hóa đơn
    public List<Sale> getAllSales() {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales ORDER BY sale_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Sale sale = new Sale();
                sale.setSaleId(rs.getString("sale_id"));
                sale.setSaleDate(rs.getTimestamp("sale_date"));
                sale.setTotalAmount(rs.getDouble("total_amount"));
                sale.setEmployeeName(rs.getString("employee_name"));
                sale.setPaymentMethod(rs.getString("payment_method"));
                
                sales.add(sale);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sales;
    }
    
    // Lấy hóa đơn theo ID
    public Sale getSaleById(String saleId) {
        String sql = "SELECT * FROM sales WHERE sale_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, saleId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Sale sale = new Sale();
                sale.setSaleId(rs.getString("sale_id"));
                sale.setSaleDate(rs.getTimestamp("sale_date"));
                sale.setTotalAmount(rs.getDouble("total_amount"));
                sale.setEmployeeName(rs.getString("employee_name"));
                sale.setPaymentMethod(rs.getString("payment_method"));
                return sale;
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // Lấy chi tiết hóa đơn
    public List<SaleDetail> getSaleDetails(String saleId) {
        List<SaleDetail> details = new ArrayList<>();
        String sql = "SELECT sd.*, p.product_name " +
                    "FROM sale_details sd " +
                    "JOIN products p ON sd.product_id = p.product_id " +
                    "WHERE sd.sale_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, saleId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                SaleDetail detail = new SaleDetail();
                detail.setDetailId(rs.getInt("detail_id"));
                detail.setSaleId(rs.getString("sale_id"));
                detail.setProductId(rs.getString("product_id"));
                detail.setProductName(rs.getString("product_name"));
                detail.setQuantity(rs.getInt("quantity"));
                detail.setUnitPrice(rs.getDouble("unit_price"));
                detail.setSubtotal(rs.getDouble("subtotal"));
                
                details.add(detail);
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return details;
    }
    
    // Lấy hóa đơn theo khoảng thời gian
    public List<Sale> getSalesByDateRange(Date startDate, Date endDate) {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE DATE(sale_date) BETWEEN ? AND ? ORDER BY sale_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, startDate);
            pstmt.setDate(2, endDate);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Sale sale = new Sale();
                sale.setSaleId(rs.getString("sale_id"));
                sale.setSaleDate(rs.getTimestamp("sale_date"));
                sale.setTotalAmount(rs.getDouble("total_amount"));
                sale.setEmployeeName(rs.getString("employee_name"));
                sale.setPaymentMethod(rs.getString("payment_method"));
                
                sales.add(sale);
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sales;
    }
    
    // Tính tổng doanh thu theo ngày
    public double getTotalRevenueByDate(Date date) {
        String sql = "SELECT SUM(total_amount) as total FROM sales WHERE DATE(sale_date) = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, date);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    // Tạo mã hóa đơn tự động
    public String generateSaleId() {
        String sql = "SELECT sale_id FROM sales ORDER BY sale_id DESC LIMIT 1";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                String lastId = rs.getString("sale_id");
                // HD001 -> 001 -> 2 -> HD002
                int number = Integer.parseInt(lastId.substring(2)) + 1;
                return String.format("HD%03d", number);
            } else {
                return "HD001"; // Hóa đơn đầu tiên
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // Nếu lỗi, tạo ID dựa trên timestamp
            return "HD" + System.currentTimeMillis() % 1000;
        }
    }
}