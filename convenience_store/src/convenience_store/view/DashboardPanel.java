package convenience_store.view;

import convenience_store.dao.ProductDAO;
import convenience_store.dao.SaleDAO;
import convenience_store.model.Product;
import convenience_store.model.Sale;
import convenience_store.util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class DashboardPanel extends JPanel {
    
    private SaleDAO saleDAO;
    private ProductDAO productDAO;
    private NumberFormat currencyFormat;
    
    private JLabel lblTodayRevenue;
    private JLabel lblTodayOrders;
    private JLabel lblTotalProducts;
    private JLabel lblLowStock;
    
    private JTable lowStockTable;
    private DefaultTableModel lowStockTableModel;
    
    public DashboardPanel() {
        saleDAO = new SaleDAO();
        productDAO = new ProductDAO();
        currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
        
        initComponents();
        loadDashboardData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIHelper.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(UIHelper.BG_PRIMARY);
        JLabel titleLabel = UIHelper.createTitleLabel("Tổng quan hệ thống");
        headerPanel.add(titleLabel);
        add(headerPanel, BorderLayout.NORTH);
        
        // Center - Stats Cards + Low Stock
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(UIHelper.BG_PRIMARY);
        
        // Stats Cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setBackground(UIHelper.BG_PRIMARY);
        statsPanel.setPreferredSize(new Dimension(0, 150));
        
        statsPanel.add(createStatCard("Doanh thu hôm nay", "0 đ", UIHelper.SUCCESS_COLOR, "lblTodayRevenue"));
        statsPanel.add(createStatCard("Đơn hàng hôm nay", "0", UIHelper.INFO_COLOR, "lblTodayOrders"));
        statsPanel.add(createStatCard("Tổng sản phẩm", "0", UIHelper.PRIMARY_COLOR, "lblTotalProducts"));
        statsPanel.add(createStatCard("Sắp hết hàng", "0", UIHelper.DANGER_COLOR, "lblLowStock"));
        
        centerPanel.add(statsPanel, BorderLayout.NORTH);
        
        // Low Stock Table
        JPanel tablePanel = UIHelper.createPanel("Sản phẩm sắp hết hàng (< 20)");
        tablePanel.setLayout(new BorderLayout());
        
        String[] columns = {"Mã SP", "Tên sản phẩm", "Danh mục", "Tồn kho", "Giá bán"};
        lowStockTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        lowStockTable = new JTable(lowStockTableModel);
        UIHelper.styleTable(lowStockTable);
        
        // Custom header style - màu đen
        lowStockTable.getTableHeader().setForeground(Color.BLACK);
        lowStockTable.getTableHeader().setBackground(new Color(200, 220, 240));
        lowStockTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Custom renderer cho tồn kho thấp
        lowStockTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    try {
                        int quantity = Integer.parseInt(table.getValueAt(row, 3).toString());
                        if (quantity < 10) {
                            c.setBackground(new Color(255, 200, 200)); // Đỏ nhạt
                        } else if (quantity < 20) {
                            c.setBackground(new Color(255, 255, 200)); // Vàng nhạt
                        } else {
                            c.setBackground(Color.WHITE);
                        }
                    } catch (Exception e) {
                        c.setBackground(Color.WHITE);
                    }
                }
                
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(lowStockTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        centerPanel.add(tablePanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
        
        // Footer - Refresh button
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(UIHelper.BG_PRIMARY);
        
        JButton btnRefresh = UIHelper.createPrimaryButton("Làm mới");
        btnRefresh.addActionListener(e -> loadDashboardData());
        footerPanel.add(btnRefresh);
        
        add(footerPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createStatCard(String title, String value, Color color, String labelName) {
        JPanel card = UIHelper.createCard();
        card.setLayout(new BorderLayout(10, 10));
        
        // Icon và Title
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(UIHelper.BG_SECONDARY);
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UIHelper.FONT_NORMAL);
        lblTitle.setForeground(UIHelper.TEXT_SECONDARY);
        topPanel.add(lblTitle);
        
        card.add(topPanel, BorderLayout.NORTH);
        
        // Value
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        centerPanel.setBackground(UIHelper.BG_SECONDARY);
        
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblValue.setForeground(color);
        centerPanel.add(lblValue);
        
        // Lưu reference để update sau
        switch (labelName) {
            case "lblTodayRevenue":
                lblTodayRevenue = lblValue;
                break;
            case "lblTodayOrders":
                lblTodayOrders = lblValue;
                break;
            case "lblTotalProducts":
                lblTotalProducts = lblValue;
                break;
            case "lblLowStock":
                lblLowStock = lblValue;
                break;
        }
        
        card.add(centerPanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void loadDashboardData() {
        // 1. Doanh thu hôm nay
        Date today = new Date(System.currentTimeMillis());
        double todayRevenue = saleDAO.getTotalRevenueByDate(today);
        lblTodayRevenue.setText(currencyFormat.format(todayRevenue) + " đ");
        
        // 2. Số đơn hàng hôm nay
        List<Sale> todaySales = saleDAO.getSalesByDateRange(today, today);
        lblTodayOrders.setText(String.valueOf(todaySales.size()));
        
        // 3. Tổng số sản phẩm
        List<Product> allProducts = productDAO.getAllProducts();
        lblTotalProducts.setText(String.valueOf(allProducts.size()));
        
        // 4. Sản phẩm sắp hết hàng
        List<Product> lowStockProducts = productDAO.getLowStockProducts(20);
        lblLowStock.setText(String.valueOf(lowStockProducts.size()));
        
        // 5. Load bảng sản phẩm sắp hết
        lowStockTableModel.setRowCount(0);
        for (Product product : lowStockProducts) {
            Object[] row = {
                product.getProductId(),
                product.getProductName(),
                product.getCategory(),
                product.getQuantity(),
                currencyFormat.format(product.getPrice()) + " đ"
            };
            lowStockTableModel.addRow(row);
        }
    }
    
    // Public method để refresh từ bên ngoài
    public void refresh() {
        loadDashboardData();
    }
}