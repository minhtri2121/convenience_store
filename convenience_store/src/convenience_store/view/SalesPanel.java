package convenience_store.view;

import convenience_store.dao.ProductDAO;
import convenience_store.dao.SaleDAO;
import convenience_store.model.Product;
import convenience_store.model.Sale;
import convenience_store.model.SaleDetail;
import convenience_store.util.InvoicePrinter;
import convenience_store.util.SimplePDFExporter;
import convenience_store.util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SalesPanel extends JPanel {
    
    // Components
    private JPanel productsGridPanel;
    private JTextField txtSearch;
    private JComboBox<String> cboCategory;
    private JTable cartTable;
    private DefaultTableModel cartTableModel;
    private JLabel lblTotal;
    private JTextField txtCashReceived;
    private JLabel lblChange;
    private JButton btnPayment, btnNewSale, btnPrint, btnExportPDF;
    
    // DAO
    private ProductDAO productDAO;
    private SaleDAO saleDAO;
    
    // Data
    private List<Product> allProducts;
    private List<Product> filteredProducts;
    private Map<String, SaleDetail> cartItems; // Key: productId, Value: SaleDetail
    
    // Last sale info
    private Sale lastSale;
    private List<SaleDetail> lastSaleDetails;
    private double lastCashReceived;
    private double lastChange;
    
    // Format
    private NumberFormat currencyFormat;
    
    public SalesPanel() {
        productDAO = new ProductDAO();
        saleDAO = new SaleDAO();
        cartItems = new HashMap<>();
        currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
        
        initComponents();
        loadProducts();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIHelper.BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Left: Products Grid
        JPanel leftPanel = createProductsPanel();
        
        // Right: Cart & Payment
        JPanel rightPanel = createCartPanel();
        rightPanel.setPreferredSize(new Dimension(450, 0));
        
        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(850);
        splitPane.setResizeWeight(0.65);
        splitPane.setBorder(null);
        
        add(splitPane, BorderLayout.CENTER);
    }
    
    // ==================== LEFT PANEL: PRODUCTS ====================
    
    private JPanel createProductsPanel() {
        JPanel panel = UIHelper.createPanel("Chọn sản phẩm");
        panel.setLayout(new BorderLayout(10, 10));
        
        // Top: Search & Filter
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(UIHelper.BG_SECONDARY);
        
        JLabel lblSearch = new JLabel("Tìm kiếm:");
        lblSearch.setFont(UIHelper.FONT_BOLD);
        filterPanel.add(lblSearch);
        
        txtSearch = UIHelper.createTextField();
        txtSearch.setPreferredSize(new Dimension(250, 35));
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                filterProducts();
            }
        });
        filterPanel.add(txtSearch);
        
        JLabel lblCategory = new JLabel("Danh mục:");
        lblCategory.setFont(UIHelper.FONT_BOLD);
        filterPanel.add(lblCategory);
        
        cboCategory = new JComboBox<>();
        cboCategory.setFont(UIHelper.FONT_NORMAL);
        cboCategory.setPreferredSize(new Dimension(180, 35));
        cboCategory.addActionListener(e -> filterProducts());
        filterPanel.add(cboCategory);
        
        JButton btnRefresh = UIHelper.createSecondaryButton("Làm mới");
        btnRefresh.setPreferredSize(new Dimension(120, 35));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            cboCategory.setSelectedIndex(0);
            loadProducts();
        });
        filterPanel.add(btnRefresh);
        
        panel.add(filterPanel, BorderLayout.NORTH);
        
        // Center: Products Grid
        productsGridPanel = new JPanel(new GridLayout(0, 3, 15, 15));
        productsGridPanel.setBackground(UIHelper.BG_SECONDARY);
        
        JScrollPane scrollPane = new JScrollPane(productsGridPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadProducts() {
        allProducts = productDAO.getAllProducts();
        filteredProducts = new ArrayList<>(allProducts);
        
        // Load categories
        loadCategories();
        
        // Display products
        displayProducts();
    }
    
    private void loadCategories() {
        cboCategory.removeAllItems();
        cboCategory.addItem("-- Tất cả --");
        
        List<String> categories = new ArrayList<>();
        for (Product product : allProducts) {
            String category = product.getCategory();
            if (category != null && !category.isEmpty() && !categories.contains(category)) {
                categories.add(category);
            }
        }
        
        for (String category : categories) {
            cboCategory.addItem(category);
        }
    }
    
    private void filterProducts() {
        String searchText = txtSearch.getText().toLowerCase().trim();
        String selectedCategory = (String) cboCategory.getSelectedItem();
        
        filteredProducts.clear();
        
        for (Product product : allProducts) {
            boolean matchSearch = searchText.isEmpty() || 
                                 product.getProductName().toLowerCase().contains(searchText) ||
                                 product.getProductId().toLowerCase().contains(searchText);
            
            boolean matchCategory = selectedCategory == null || 
                                   selectedCategory.equals("-- Tất cả --") ||
                                   selectedCategory.equals(product.getCategory());
            
            if (matchSearch && matchCategory) {
                filteredProducts.add(product);
            }
        }
        
        displayProducts();
    }
    
    private void displayProducts() {
        productsGridPanel.removeAll();
        
        for (Product product : filteredProducts) {
            JPanel productCard = createProductCard(product);
            productsGridPanel.add(productCard);
        }
        
        // Adjust grid columns based on number of products
        int columns = Math.min(filteredProducts.size(), 3);
        if (columns == 0) columns = 1;
        ((GridLayout)productsGridPanel.getLayout()).setColumns(columns);
        
        productsGridPanel.revalidate();
        productsGridPanel.repaint();
    }
    
    private JPanel createProductCard(Product product) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIHelper.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Product info
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        
        // Product name
        JLabel lblName = new JLabel(product.getProductName());
        lblName.setFont(UIHelper.FONT_BOLD);
        lblName.setForeground(UIHelper.TEXT_PRIMARY);
        lblName.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(lblName);
        
        infoPanel.add(Box.createVerticalStrut(5));
        
        // Product ID
        JLabel lblId = new JLabel("Mã: " + product.getProductId());
        lblId.setFont(UIHelper.FONT_SMALL);
        lblId.setForeground(UIHelper.TEXT_SECONDARY);
        lblId.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(lblId);
        
        infoPanel.add(Box.createVerticalStrut(5));
        
        // Price
        JLabel lblPrice = new JLabel(currencyFormat.format(product.getPrice()) + " đ");
        lblPrice.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblPrice.setForeground(UIHelper.SUCCESS_COLOR);
        lblPrice.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(lblPrice);
        
        infoPanel.add(Box.createVerticalStrut(5));
        
        // Stock
        JLabel lblStock = new JLabel("Tồn kho: " + product.getQuantity());
        lblStock.setFont(UIHelper.FONT_SMALL);
        if (product.getQuantity() < 10) {
            lblStock.setForeground(UIHelper.DANGER_COLOR);
        } else if (product.getQuantity() < 20) {
            lblStock.setForeground(UIHelper.WARNING_COLOR);
        } else {
            lblStock.setForeground(UIHelper.TEXT_SECONDARY);
        }
        lblStock.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(lblStock);
        
        card.add(infoPanel, BorderLayout.CENTER);
        
        // Add button
        JButton btnAdd = new JButton("+ Thêm");
        btnAdd.setFont(UIHelper.FONT_BOLD);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setBackground(UIHelper.PRIMARY_COLOR);
        btnAdd.setBorderPainted(false);
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdd.addActionListener(e -> addToCart(product));
        
        btnAdd.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnAdd.setBackground(UIHelper.PRIMARY_DARK);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnAdd.setBackground(UIHelper.PRIMARY_COLOR);
            }
        });
        
        card.add(btnAdd, BorderLayout.SOUTH);
        
        // Hover effect for card
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UIHelper.PRIMARY_COLOR, 2),
                    BorderFactory.createEmptyBorder(11, 11, 11, 11)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UIHelper.BORDER_COLOR, 1),
                    BorderFactory.createEmptyBorder(12, 12, 12, 12)
                ));
            }
        });
        
        return card;
    }
    
    // ==================== RIGHT PANEL: CART ====================
    
    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIHelper.BG_PRIMARY);
        
        // Cart table
        JPanel cartPanel = UIHelper.createPanel("Giỏ hàng");
        cartPanel.setLayout(new BorderLayout());
        
        String[] columns = {"Tên SP", "SL", "Đơn giá", "Thành tiền"};
        cartTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        cartTable = new JTable(cartTableModel);
        UIHelper.styleTable(cartTable);
        cartTable.setRowHeight(40);
        
        // Custom header style - màu đen, nền xanh nhạt
        cartTable.getTableHeader().setForeground(Color.BLACK);
        cartTable.getTableHeader().setBackground(new Color(200, 220, 240));
        cartTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JScrollPane scrollPane = new JScrollPane(cartTable);
        scrollPane.setBorder(null);
        cartPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Button panel for cart actions
        JPanel cartButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        cartButtonPanel.setBackground(UIHelper.BG_SECONDARY);
        
        JButton btnRemove = UIHelper.createDangerButton("Xóa");
        btnRemove.setPreferredSize(new Dimension(100, 35));
        btnRemove.addActionListener(e -> removeSelectedFromCart());
        cartButtonPanel.add(btnRemove);
        
        JButton btnClear = UIHelper.createSecondaryButton("Xóa tất cả");
        btnClear.setPreferredSize(new Dimension(120, 35));
        btnClear.addActionListener(e -> {
            if (UIHelper.confirm(this, "Xóa tất cả sản phẩm trong giỏ?")) {
                cartItems.clear();
                updateCartTable();
            }
        });
        cartButtonPanel.add(btnClear);
        
        cartPanel.add(cartButtonPanel, BorderLayout.SOUTH);
        
        panel.add(cartPanel, BorderLayout.CENTER);
        
        // Payment panel
        JPanel paymentPanel = createPaymentPanel();
        panel.add(paymentPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createPaymentPanel() {
        JPanel panel = UIHelper.createPanel("Thanh toán");
        panel.setLayout(new BorderLayout(10, 10));
        
        // Info panel
        JPanel infoPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        infoPanel.setBackground(UIHelper.BG_SECONDARY);
        
        // Total
        JLabel lblTotalLabel = new JLabel("Tổng cộng:");
        lblTotalLabel.setFont(UIHelper.FONT_BOLD);
        infoPanel.add(lblTotalLabel);
        
        lblTotal = new JLabel("0 đ");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTotal.setForeground(UIHelper.SUCCESS_COLOR);
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        infoPanel.add(lblTotal);
        
        // Cash received
        JLabel lblCashLabel = new JLabel("Tiền khách đưa:");
        lblCashLabel.setFont(UIHelper.FONT_BOLD);
        infoPanel.add(lblCashLabel);
        
        txtCashReceived = UIHelper.createTextField();
        txtCashReceived.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtCashReceived.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                calculateChange();
            }
            public void keyPressed(java.awt.event.KeyEvent evt) {
                if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    processPayment();
                }
            }
        });
        infoPanel.add(txtCashReceived);
        
        // Change
        JLabel lblChangeLabel = new JLabel("Tiền thừa:");
        lblChangeLabel.setFont(UIHelper.FONT_BOLD);
        infoPanel.add(lblChangeLabel);
        
        lblChange = new JLabel("0 đ");
        lblChange.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblChange.setForeground(UIHelper.INFO_COLOR);
        lblChange.setHorizontalAlignment(SwingConstants.RIGHT);
        infoPanel.add(lblChange);
        
        panel.add(infoPanel, BorderLayout.CENTER);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonPanel.setBackground(UIHelper.BG_SECONDARY);
        
        btnPayment = UIHelper.createSuccessButton("THANH TOÁN");
        btnPayment.setPreferredSize(new Dimension(0, 50));
        btnPayment.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnPayment.addActionListener(e -> processPayment());
        buttonPanel.add(btnPayment);
        
        btnNewSale = UIHelper.createSecondaryButton("Hóa đơn mới");
        btnNewSale.setPreferredSize(new Dimension(0, 50));
        btnNewSale.addActionListener(e -> newSale());
        buttonPanel.add(btnNewSale);
        
        btnPrint = UIHelper.createPrimaryButton("In hóa đơn");
        btnPrint.setPreferredSize(new Dimension(0, 50));
        btnPrint.setEnabled(false);
        btnPrint.addActionListener(e -> printInvoice());
        buttonPanel.add(btnPrint);
        
        btnExportPDF = UIHelper.createPrimaryButton("Xuất file");
        btnExportPDF.setPreferredSize(new Dimension(0, 50));
        btnExportPDF.setEnabled(false);
        btnExportPDF.addActionListener(e -> exportPDF());
        buttonPanel.add(btnExportPDF);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // ==================== CART OPERATIONS ====================
    
    private void addToCart(Product product) {
        if (product.getQuantity() <= 0) {
            UIHelper.showWarning(this, "Sản phẩm đã hết hàng!");
            return;
        }
        
        String productId = product.getProductId();
        
        if (cartItems.containsKey(productId)) {
            // Increase quantity
            SaleDetail item = cartItems.get(productId);
            int newQuantity = item.getQuantity() + 1;
            
            if (newQuantity > product.getQuantity()) {
                UIHelper.showWarning(this, "Không đủ hàng! Tồn kho: " + product.getQuantity());
                return;
            }
            
            item.setQuantity(newQuantity);
        } else {
            // Add new item
            SaleDetail item = new SaleDetail(
                null,
                productId,
                product.getProductName(),
                1,
                product.getPrice()
            );
            cartItems.put(productId, item);
        }
        
        updateCartTable();
    }
    
    private void removeFromCart(String productId) {
        cartItems.remove(productId);
        updateCartTable();
    }
    
    private void removeSelectedFromCart() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow == -1) {
            UIHelper.showWarning(this, "Vui lòng chọn sản phẩm cần xóa!");
            return;
        }
        
        // Get product ID from selected row
        int index = 0;
        String productIdToRemove = null;
        for (String productId : cartItems.keySet()) {
            if (index == selectedRow) {
                productIdToRemove = productId;
                break;
            }
            index++;
        }
        
        if (productIdToRemove != null) {
            cartItems.remove(productIdToRemove);
            updateCartTable();
        }
    }
    
    private void updateCartTable() {
        cartTableModel.setRowCount(0);
        double total = 0;
        
        for (SaleDetail item : cartItems.values()) {
            Object[] row = {
                item.getProductName(),
                item.getQuantity(),
                currencyFormat.format(item.getUnitPrice()),
                currencyFormat.format(item.getSubtotal())
            };
            cartTableModel.addRow(row);
            total += item.getSubtotal();
        }
        
        lblTotal.setText(currencyFormat.format(total) + " đ");
        calculateChange();
    }
    
    private void calculateChange() {
        try {
            double total = getTotalAmount();
            String cashText = txtCashReceived.getText().trim().replace(",", "");
            if (cashText.isEmpty()) {
                lblChange.setText("0 đ");
                return;
            }
            
            double cashReceived = Double.parseDouble(cashText);
            double change = cashReceived - total;
            
            lblChange.setText(currencyFormat.format(change) + " đ");
            lblChange.setForeground(change < 0 ? UIHelper.DANGER_COLOR : UIHelper.INFO_COLOR);
        } catch (NumberFormatException e) {
            lblChange.setText("0 đ");
        }
    }
    
    private double getTotalAmount() {
        double total = 0;
        for (SaleDetail item : cartItems.values()) {
            total += item.getSubtotal();
        }
        return total;
    }
    
    // ==================== PAYMENT ====================
    
    private void processPayment() {
        if (cartItems.isEmpty()) {
            UIHelper.showWarning(this, "Giỏ hàng trống!");
            return;
        }
        
        double total = getTotalAmount();
        double cashReceived;
        
        try {
            String cashText = txtCashReceived.getText().trim().replace(",", "");
            cashReceived = Double.parseDouble(cashText);
        } catch (NumberFormatException e) {
            UIHelper.showWarning(this, "Vui lòng nhập tiền khách đưa!");
            txtCashReceived.requestFocus();
            return;
        }
        
        if (cashReceived < total) {
            UIHelper.showWarning(this, "Tiền khách đưa không đủ!");
            txtCashReceived.requestFocus();
            return;
        }
        
        // Create sale
        String saleId = saleDAO.generateSaleId();
        Sale sale = new Sale(
            saleId,
            new Timestamp(System.currentTimeMillis()),
            total,
            "Admin",
            "Tiền mặt"
        );
        
        List<SaleDetail> saleDetails = new ArrayList<>(cartItems.values());
        for (SaleDetail item : saleDetails) {
            item.setSaleId(saleId);
        }
        
        // Save to database
        if (saleDAO.createSale(sale, saleDetails)) {
            double change = cashReceived - total;
            
            // Save for printing
            lastSale = sale;
            lastSaleDetails = new ArrayList<>(saleDetails);
            lastCashReceived = cashReceived;
            lastChange = change;
            
            btnPrint.setEnabled(true);
            btnExportPDF.setEnabled(true);
            
            String message = String.format(
                "✓ Thanh toán thành công!\n\n" +
                "Mã hóa đơn: %s\n" +
                "Tổng tiền: %s đ\n" +
                "Tiền khách đưa: %s đ\n" +
                "Tiền thừa: %s đ",
                saleId,
                currencyFormat.format(total),
                currencyFormat.format(cashReceived),
                currencyFormat.format(change)
            );
            
            UIHelper.showSuccess(this, message);
            
            // Ask to print
            if (UIHelper.confirm(this, "Bạn có muốn in hóa đơn?")) {
                printInvoice();
            }
            
            // New sale
            newSale();
        } else {
            UIHelper.showError(this, "Thanh toán thất bại!");
        }
    }
    
    private void newSale() {
        cartItems.clear();
        updateCartTable();
        txtCashReceived.setText("");
        lblChange.setText("0 đ");
        txtSearch.setText("");
        cboCategory.setSelectedIndex(0);
        
        btnPrint.setEnabled(false);
        btnExportPDF.setEnabled(false);
    }
    
    private void printInvoice() {
        if (lastSale == null) {
            UIHelper.showWarning(this, "Không có hóa đơn để in!");
            return;
        }
        
        try {
            InvoicePrinter printer = new InvoicePrinter(lastSale, lastSaleDetails, lastCashReceived, lastChange);
            printer.print();
        } catch (Exception e) {
            UIHelper.showError(this, "Lỗi khi in: " + e.getMessage());
        }
    }
    
    private void exportPDF() {
        if (lastSale == null) {
            UIHelper.showWarning(this, "Không có hóa đơn để xuất!");
            return;
        }
        
        try {
            SimplePDFExporter exporter = new SimplePDFExporter(lastSale, lastSaleDetails, lastCashReceived, lastChange);
            exporter.exportWithDialog(this);
        } catch (Exception e) {
            UIHelper.showError(this, "Lỗi khi xuất file: " + e.getMessage());
        }
    }
}