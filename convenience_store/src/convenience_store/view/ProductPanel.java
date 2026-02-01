package convenience_store.view;

import convenience_store.dao.ProductDAO;
import convenience_store.model.Product;
import convenience_store.util.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductPanel extends JPanel {
    
    // Components
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField txtProductId, txtProductName, txtCategory, txtPrice, txtQuantity, txtSupplier;
    private JTextField txtSearch;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch;
    
    // DAO
    private ProductDAO productDAO;
    
    public ProductPanel() {
        productDAO = new ProductDAO();
        initComponents();
        loadProducts();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(UIHelper.BG_PRIMARY);
        
        // Panel trên cùng - Tìm kiếm
        add(createSearchPanel(), BorderLayout.NORTH);
        
        // Panel giữa - Bảng hiển thị
        add(createTablePanel(), BorderLayout.CENTER);
        
        // Panel dưới - Form nhập liệu
        add(createFormPanel(), BorderLayout.SOUTH);
    }
    
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Tìm kiếm"));
        
        panel.add(new JLabel("Tên sản phẩm:"));
        txtSearch = new JTextField(20);
        panel.add(txtSearch);
        
        btnSearch = new JButton("Tìm kiếm");
        btnSearch.addActionListener(e -> searchProducts());
        panel.add(btnSearch);
        
        JButton btnShowAll = new JButton("Hiển thị tất cả");
        btnShowAll.addActionListener(e -> loadProducts());
        panel.add(btnShowAll);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Danh sách sản phẩm"));
        
        // Tạo bảng
        String[] columnNames = {"Mã SP", "Tên sản phẩm", "Danh mục", "Giá", "Tồn kho", "Nhà cung cấp"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Không cho chỉnh sửa trực tiếp trên bảng
            }
        };
        
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.getTableHeader().setReorderingAllowed(false);
        UIHelper.styleTable(productTable);
        
        // Custom header style - màu đen
        productTable.getTableHeader().setForeground(Color.BLACK);
        productTable.getTableHeader().setBackground(new Color(200, 220, 240));
        productTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Thiết lập độ rộng cột
        productTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // Mã SP
        productTable.getColumnModel().getColumn(1).setPreferredWidth(200); // Tên
        productTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Danh mục
        productTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Giá
        productTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // Tồn kho
        productTable.getColumnModel().getColumn(5).setPreferredWidth(150); // NCC
        
        // Sự kiện khi click vào dòng
        productTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                fillFormFromSelectedRow();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(productTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Thông tin sản phẩm"));
        
        // Form input
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Dòng 1
        formPanel.add(new JLabel("Mã sản phẩm:"));
        txtProductId = new JTextField();
        formPanel.add(txtProductId);
        
        formPanel.add(new JLabel("Tên sản phẩm:"));
        txtProductName = new JTextField();
        formPanel.add(txtProductName);
        
        // Dòng 2
        formPanel.add(new JLabel("Danh mục:"));
        txtCategory = new JTextField();
        formPanel.add(txtCategory);
        
        formPanel.add(new JLabel("Giá bán:"));
        txtPrice = new JTextField();
        formPanel.add(txtPrice);
        
        // Dòng 3
        formPanel.add(new JLabel("Số lượng:"));
        txtQuantity = new JTextField();
        formPanel.add(txtQuantity);
        
        formPanel.add(new JLabel("Nhà cung cấp:"));
        txtSupplier = new JTextField();
        formPanel.add(txtSupplier);
        
        panel.add(formPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(UIHelper.BG_SECONDARY);
        
        btnAdd = UIHelper.createSuccessButton("Thêm");
        btnAdd.addActionListener(e -> addProduct());
        buttonPanel.add(btnAdd);
        
        btnUpdate = UIHelper.createPrimaryButton("Cập nhật");
        btnUpdate.addActionListener(e -> updateProduct());
        buttonPanel.add(btnUpdate);
        
        btnDelete = UIHelper.createDangerButton("Xóa");
        btnDelete.addActionListener(e -> deleteProduct());
        buttonPanel.add(btnDelete);
        
        btnClear = UIHelper.createSecondaryButton("Làm mới");
        btnClear.addActionListener(e -> clearForm());
        buttonPanel.add(btnClear);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // Load tất cả sản phẩm
    private void loadProducts() {
        tableModel.setRowCount(0); // Xóa dữ liệu cũ
        List<Product> products = productDAO.getAllProducts();
        
        for (Product p : products) {
            Object[] row = {
                p.getProductId(),
                p.getProductName(),
                p.getCategory(),
                String.format("%,.0f", p.getPrice()),
                p.getQuantity(),
                p.getSupplier()
            };
            tableModel.addRow(row);
        }
    }
    
    // Tìm kiếm sản phẩm
    private void searchProducts() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập từ khóa tìm kiếm!");
            return;
        }
        
        tableModel.setRowCount(0);
        List<Product> products = productDAO.searchProductsByName(keyword);
        
        if (products.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy sản phẩm nào!");
        } else {
            for (Product p : products) {
                Object[] row = {
                    p.getProductId(),
                    p.getProductName(),
                    p.getCategory(),
                    String.format("%,.0f", p.getPrice()),
                    p.getQuantity(),
                    p.getSupplier()
                };
                tableModel.addRow(row);
            }
        }
    }
    
    // Thêm sản phẩm mới
    private void addProduct() {
        if (!validateInput()) return;
        
        // Kiểm tra mã SP đã tồn tại chưa
        if (productDAO.getProductById(txtProductId.getText().trim()) != null) {
            JOptionPane.showMessageDialog(this, "Mã sản phẩm đã tồn tại!");
            return;
        }
        
        Product product = new Product(
            txtProductId.getText().trim(),
            txtProductName.getText().trim(),
            txtCategory.getText().trim(),
            Double.parseDouble(txtPrice.getText().trim()),
            Integer.parseInt(txtQuantity.getText().trim()),
            txtSupplier.getText().trim()
        );
        
        if (productDAO.addProduct(product)) {
            UIHelper.showSuccess(this, "Thêm sản phẩm thành công!");
            loadProducts();
            clearForm();
        } else {
            UIHelper.showError(this, "Thêm sản phẩm thất bại!");
        }
    }
    
    // Cập nhật sản phẩm
    private void updateProduct() {
        if (productTable.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần cập nhật!");
            return;
        }
        
        if (!validateInput()) return;
        
        Product product = new Product(
            txtProductId.getText().trim(),
            txtProductName.getText().trim(),
            txtCategory.getText().trim(),
            Double.parseDouble(txtPrice.getText().trim()),
            Integer.parseInt(txtQuantity.getText().trim()),
            txtSupplier.getText().trim()
        );
        
        if (productDAO.updateProduct(product)) {
            JOptionPane.showMessageDialog(this, "Cập nhật sản phẩm thành công!");
            loadProducts();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Cập nhật sản phẩm thất bại!");
        }
    }
    
    // Xóa sản phẩm
    private void deleteProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần xóa!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc muốn xóa sản phẩm này?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            String productId = (String) tableModel.getValueAt(selectedRow, 0);
            
            if (productDAO.deleteProduct(productId)) {
                JOptionPane.showMessageDialog(this, "Xóa sản phẩm thành công!");
                loadProducts();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa sản phẩm thất bại!");
            }
        }
    }
    
    // Điền dữ liệu từ dòng được chọn vào form
    private void fillFormFromSelectedRow() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow >= 0) {
            txtProductId.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtProductName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtCategory.setText(tableModel.getValueAt(selectedRow, 2).toString());
            
            // Xử lý giá (loại bỏ dấu phẩy)
            String priceStr = tableModel.getValueAt(selectedRow, 3).toString().replace(",", "");
            txtPrice.setText(priceStr);
            
            txtQuantity.setText(tableModel.getValueAt(selectedRow, 4).toString());
            txtSupplier.setText(tableModel.getValueAt(selectedRow, 5).toString());
            
            txtProductId.setEditable(false); // Không cho sửa mã SP
        }
    }
    
    // Xóa form
    private void clearForm() {
        txtProductId.setText("");
        txtProductName.setText("");
        txtCategory.setText("");
        txtPrice.setText("");
        txtQuantity.setText("");
        txtSupplier.setText("");
        txtProductId.setEditable(true);
        productTable.clearSelection();
    }
    
    // Validate dữ liệu nhập
    private boolean validateInput() {
        if (txtProductId.getText().trim().isEmpty() ||
            txtProductName.getText().trim().isEmpty() ||
            txtPrice.getText().trim().isEmpty() ||
            txtQuantity.getText().trim().isEmpty()) {
            
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin bắt buộc!");
            return false;
        }
        
        try {
            double price = Double.parseDouble(txtPrice.getText().trim());
            if (price <= 0) {
                JOptionPane.showMessageDialog(this, "Giá phải lớn hơn 0!");
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Giá phải là số!");
            return false;
        }
        
        try {
            int quantity = Integer.parseInt(txtQuantity.getText().trim());
            if (quantity < 0) {
                JOptionPane.showMessageDialog(this, "Số lượng phải >= 0!");
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên!");
            return false;
        }
        
        return true;
    }
}