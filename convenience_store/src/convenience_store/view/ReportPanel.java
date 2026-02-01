package convenience_store.view;

import convenience_store.dao.SaleDAO;
import convenience_store.dao.ProductDAO;
import convenience_store.model.Sale;
import convenience_store.model.SaleDetail;
import convenience_store.model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.sql.Date;

public class ReportPanel extends JPanel {
    
    // Components
    private JTabbedPane tabbedPane;
    
    // Tab 1: Lịch sử hóa đơn
    private JTable salesTable;
    private DefaultTableModel salesTableModel;
    private JTable detailsTable;
    private DefaultTableModel detailsTableModel;
    
    // Tab 2: Thống kê doanh thu
    private JComboBox<String> cboReportType;
    private JLabel lblTotalRevenue;
    private JLabel lblTotalOrders;
    private JLabel lblAverageOrder;
    
    // Tab 3: Sản phẩm
    private JTable productReportTable;
    private DefaultTableModel productReportTableModel;
    
    // DAO
    private SaleDAO saleDAO;
    private ProductDAO productDAO;
    
    // Format
    private NumberFormat currencyFormat;
    private SimpleDateFormat dateFormat;
    
    public ReportPanel() {
        saleDAO = new SaleDAO();
        productDAO = new ProductDAO();
        currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
        dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        tabbedPane = new JTabbedPane();
        
        // Tab 1: Lịch sử hóa đơn
        tabbedPane.addTab("📋 Lịch sử hóa đơn", createSalesHistoryPanel());
        
        // Tab 2: Thống kê doanh thu
        tabbedPane.addTab("📊 Thống kê doanh thu", createRevenuePanel());
        
        // Tab 3: Báo cáo sản phẩm
        tabbedPane.addTab("📦 Báo cáo sản phẩm", createProductReportPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    // ==================== TAB 1: LỊCH SỬ HÓA ĐƠN ====================
    
    private JPanel createSalesHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel trên - Bảng danh sách hóa đơn
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Danh sách hóa đơn"));
        
        String[] salesColumns = {"Mã HĐ", "Ngày bán", "Tổng tiền", "Nhân viên", "Thanh toán"};
        salesTableModel = new DefaultTableModel(salesColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        salesTable = new JTable(salesTableModel);
        salesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        salesTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Sự kiện khi chọn hóa đơn
        salesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSaleDetails();
            }
        });
        
        JScrollPane salesScrollPane = new JScrollPane(salesTable);
        salesScrollPane.setPreferredSize(new Dimension(0, 250));
        topPanel.add(salesScrollPane, BorderLayout.CENTER);
        
        // Panel dưới - Chi tiết hóa đơn
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Chi tiết hóa đơn"));
        
        String[] detailColumns = {"Mã SP", "Tên sản phẩm", "Số lượng", "Đơn giá", "Thành tiền"};
        detailsTableModel = new DefaultTableModel(detailColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        detailsTable = new JTable(detailsTableModel);
        detailsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane detailsScrollPane = new JScrollPane(detailsTable);
        bottomPanel.add(detailsScrollPane, BorderLayout.CENTER);
        
        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topPanel, bottomPanel);
        splitPane.setDividerLocation(250);
        panel.add(splitPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRefresh = new JButton("🔄 Làm mới");
        btnRefresh.addActionListener(e -> loadSalesHistory());
        buttonPanel.add(btnRefresh);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadSalesHistory() {
        salesTableModel.setRowCount(0);
        detailsTableModel.setRowCount(0);
        
        List<Sale> sales = saleDAO.getAllSales();
        for (Sale sale : sales) {
            Object[] row = {
                sale.getSaleId(),
                dateFormat.format(sale.getSaleDate()),
                currencyFormat.format(sale.getTotalAmount()) + " đ",
                sale.getEmployeeName(),
                sale.getPaymentMethod()
            };
            salesTableModel.addRow(row);
        }
    }
    
    private void loadSaleDetails() {
        int selectedRow = salesTable.getSelectedRow();
        if (selectedRow == -1) {
            detailsTableModel.setRowCount(0);
            return;
        }
        
        String saleId = (String) salesTableModel.getValueAt(selectedRow, 0);
        detailsTableModel.setRowCount(0);
        
        List<SaleDetail> details = saleDAO.getSaleDetails(saleId);
        for (SaleDetail detail : details) {
            Object[] row = {
                detail.getProductId(),
                detail.getProductName(),
                detail.getQuantity(),
                currencyFormat.format(detail.getUnitPrice()) + " đ",
                currencyFormat.format(detail.getSubtotal()) + " đ"
            };
            detailsTableModel.addRow(row);
        }
    }
    
    // ==================== TAB 2: THỐNG KÊ DOANH THU ====================
    
    private JPanel createRevenuePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel trên - Chọn loại báo cáo
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Chọn khoảng thời gian"));
        
        filterPanel.add(new JLabel("Xem theo:"));
        cboReportType = new JComboBox<>(new String[]{"Hôm nay", "Tuần này", "Tháng này", "Tất cả"});
        cboReportType.addActionListener(e -> loadRevenueStats());
        filterPanel.add(cboReportType);
        
        JButton btnRefresh = new JButton("🔄 Làm mới");
        btnRefresh.addActionListener(e -> loadRevenueStats());
        filterPanel.add(btnRefresh);
        
        panel.add(filterPanel, BorderLayout.NORTH);
        
        // Panel giữa - Hiển thị thống kê
        JPanel statsPanel = new JPanel(new GridLayout(3, 2, 20, 20));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Tổng doanh thu
        JPanel revenuePanel = createStatCard("💰 Tổng doanh thu", "0 đ", new Color(34, 139, 34));
        lblTotalRevenue = (JLabel) ((JPanel) revenuePanel.getComponent(1)).getComponent(0);
        statsPanel.add(revenuePanel);
        
        // Tổng số đơn hàng
        JPanel ordersPanel = createStatCard("📦 Tổng đơn hàng", "0", new Color(30, 144, 255));
        lblTotalOrders = (JLabel) ((JPanel) ordersPanel.getComponent(1)).getComponent(0);
        statsPanel.add(ordersPanel);
        
        // Giá trị trung bình
        JPanel avgPanel = createStatCard("📊 Trung bình/đơn", "0 đ", new Color(255, 140, 0));
        lblAverageOrder = (JLabel) ((JPanel) avgPanel.getComponent(1)).getComponent(0);
        statsPanel.add(avgPanel);
        
        panel.add(statsPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setBackground(Color.WHITE);
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitle.setForeground(color);
        card.add(lblTitle, BorderLayout.NORTH);
        
        JPanel valuePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        valuePanel.setBackground(Color.WHITE);
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Arial", Font.BOLD, 28));
        lblValue.setForeground(color);
        valuePanel.add(lblValue);
        card.add(valuePanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void loadRevenueStats() {
        String reportType = (String) cboReportType.getSelectedItem();
        List<Sale> sales = null;
        
        try {
            Date today = new Date(System.currentTimeMillis());
            
            switch (reportType) {
                case "Hôm nay":
                    sales = saleDAO.getSalesByDateRange(today, today);
                    break;
                case "Tuần này":
                    // Tính ngày đầu tuần (Thứ 2)
                    java.util.Calendar cal = java.util.Calendar.getInstance();
                    cal.setTime(today);
                    cal.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.MONDAY);
                    Date startOfWeek = new Date(cal.getTimeInMillis());
                    sales = saleDAO.getSalesByDateRange(startOfWeek, today);
                    break;
                case "Tháng này":
                    // Tính ngày đầu tháng
                    java.util.Calendar cal2 = java.util.Calendar.getInstance();
                    cal2.setTime(today);
                    cal2.set(java.util.Calendar.DAY_OF_MONTH, 1);
                    Date startOfMonth = new Date(cal2.getTimeInMillis());
                    sales = saleDAO.getSalesByDateRange(startOfMonth, today);
                    break;
                case "Tất cả":
                    sales = saleDAO.getAllSales();
                    break;
            }
            
            if (sales != null) {
                double totalRevenue = 0;
                int totalOrders = sales.size();
                
                for (Sale sale : sales) {
                    totalRevenue += sale.getTotalAmount();
                }
                
                double avgOrder = totalOrders > 0 ? totalRevenue / totalOrders : 0;
                
                lblTotalRevenue.setText(currencyFormat.format(totalRevenue) + " đ");
                lblTotalOrders.setText(String.valueOf(totalOrders));
                lblAverageOrder.setText(currencyFormat.format(avgOrder) + " đ");
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tải thống kê: " + e.getMessage());
        }
    }
    
    // ==================== TAB 3: BÁO CÁO SẢN PHẨM ====================
    
    private JPanel createProductReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel trên
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Sản phẩm sắp hết hàng (< 20)"));
        
        String[] columns = {"Mã SP", "Tên sản phẩm", "Danh mục", "Tồn kho", "Giá bán"};
        productReportTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        productReportTable = new JTable(productReportTableModel);
        productReportTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Tô màu đỏ cho hàng có tồn kho thấp
        productReportTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                try {
                    int quantity = Integer.parseInt(table.getValueAt(row, 3).toString());
                    if (quantity < 10) {
                        c.setBackground(new Color(255, 200, 200)); // Đỏ nhạt
                    } else if (quantity < 20) {
                        c.setBackground(new Color(255, 255, 200)); // Vàng nhạt
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                    
                    if (isSelected) {
                        c.setBackground(table.getSelectionBackground());
                    }
                } catch (Exception e) {
                    c.setBackground(Color.WHITE);
                }
                
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(productReportTable);
        topPanel.add(scrollPane, BorderLayout.CENTER);
        
        panel.add(topPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRefresh = new JButton("🔄 Làm mới");
        btnRefresh.addActionListener(e -> loadLowStockProducts());
        buttonPanel.add(btnRefresh);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadLowStockProducts() {
        productReportTableModel.setRowCount(0);
        
        List<Product> products = productDAO.getLowStockProducts(20);
        for (Product product : products) {
            Object[] row = {
                product.getProductId(),
                product.getProductName(),
                product.getCategory(),
                product.getQuantity(),
                currencyFormat.format(product.getPrice()) + " đ"
            };
            productReportTableModel.addRow(row);
        }
    }
    
    // Load tất cả dữ liệu
    private void loadData() {
        loadSalesHistory();
        loadRevenueStats();
        loadLowStockProducts();
    }
}