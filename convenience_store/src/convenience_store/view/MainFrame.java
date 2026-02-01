package convenience_store.view;

import convenience_store.util.UIHelper;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    
    private JTabbedPane tabbedPane;
    private DashboardPanel dashboardPanel;
    private ProductPanel productPanel;
    private SalesPanel salesPanel;
    private ReportPanel reportPanel;
    
    public MainFrame() {
        initComponents();
    }
    
    private void initComponents() {
        // Thiết lập cửa sổ chính
        setTitle("Hệ thống Quản lý Cửa hàng Tiện lợi - v1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 800);
        setLocationRelativeTo(null);
        
        // Đặt icon cho frame (nếu có)
        try {
            // setIconImage(new ImageIcon("path/to/icon.png").getImage());
        } catch (Exception e) {
            // Icon không có thì bỏ qua
        }
        
        // Tạo menu bar
        createMenuBar();
        
        // Tạo tabbed pane với style đẹp
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIHelper.FONT_BOLD);
        tabbedPane.setBackground(UIHelper.BG_SECONDARY);
        
        // Tab Dashboard
        dashboardPanel = new DashboardPanel();
        tabbedPane.addTab("Tổng quan  ", dashboardPanel);
        
        // Tab Quản lý sản phẩm
        productPanel = new ProductPanel();
        tabbedPane.addTab("Quản lý Sản phẩm  ", productPanel);
        
        // Tab Bán hàng
        salesPanel = new SalesPanel();
        tabbedPane.addTab("Bán hàng  ", salesPanel);
        
        // Tab Báo cáo
        reportPanel = new ReportPanel();
        tabbedPane.addTab("Báo cáo  ", reportPanel);
        
        // Listener để refresh dashboard khi chuyển tab
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            if (selectedIndex == 0) { // Dashboard tab
                dashboardPanel.refresh();
            }
        });
        
        // Main content
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(UIHelper.BG_PRIMARY);
        contentPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Tạo status bar
        createStatusBar();
    }
    
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(UIHelper.BG_SECONDARY);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIHelper.BORDER_COLOR));
        
        // Menu Hệ thống
        JMenu systemMenu = new JMenu("Hệ thống");
        systemMenu.setFont(UIHelper.FONT_BOLD);
        
        JMenuItem refreshItem = new JMenuItem("Làm mới");
        refreshItem.setFont(UIHelper.FONT_NORMAL);
        refreshItem.addActionListener(e -> {
            dashboardPanel.refresh();
            UIHelper.showSuccess(this, "Đã làm mới dữ liệu!");
        });
        systemMenu.add(refreshItem);
        
        systemMenu.addSeparator();
        
        JMenuItem exitItem = new JMenuItem("Thoát");
        exitItem.setFont(UIHelper.FONT_NORMAL);
        exitItem.addActionListener(e -> {
            if (UIHelper.confirm(this, "Bạn có chắc muốn thoát?")) {
                System.exit(0);
            }
        });
        systemMenu.add(exitItem);
        
        // Menu Trợ giúp
        JMenu helpMenu = new JMenu("Trợ giúp");
        helpMenu.setFont(UIHelper.FONT_BOLD);
        
        JMenuItem guideItem = new JMenuItem("Hướng dẫn sử dụng");
        guideItem.setFont(UIHelper.FONT_NORMAL);
        guideItem.addActionListener(e -> {
            String guide = "HƯỚNG DẪN SỬ DỤNG\n\n" +
                          "1. Tổng quan: Xem thống kê tổng quan hệ thống\n" +
                          "2. Quản lý Sản phẩm: Thêm, sửa, xóa sản phẩm\n" +
                          "3. Bán hàng: Tạo hóa đơn và thanh toán\n" +
                          "4. Báo cáo: Xem lịch sử và thống kê\n\n" +
                          "Liên hệ hỗ trợ: 0706323325";
            JOptionPane.showMessageDialog(this, guide, "Hướng dẫn", JOptionPane.INFORMATION_MESSAGE);
        });
        helpMenu.add(guideItem);
        
        helpMenu.addSeparator();
        
        JMenuItem aboutItem = new JMenuItem("Về chúng tôi");
        aboutItem.setFont(UIHelper.FONT_NORMAL);
        aboutItem.addActionListener(e -> {
            String about = "HỆ THỐNG QUẢN LÝ CỬA HÀNG TIỆN LỢI\n\n" +
                          "Phiên bản: 1.0\n" +
                          "Ngày phát hành: 2026\n\n" +
                          "Developed by: Minh Trị & Trung Kiên\n" +
                          "Email: tridoan1900@gmail.com";
            JOptionPane.showMessageDialog(this, about, "Thông tin", JOptionPane.INFORMATION_MESSAGE);
        });
        helpMenu.add(aboutItem);
        
        menuBar.add(systemMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(UIHelper.BG_SECONDARY);
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIHelper.BORDER_COLOR));
        statusBar.setPreferredSize(new Dimension(0, 30));
        
        JLabel statusLabel = new JLabel("  ✓ Sẵn sàng");
        statusLabel.setFont(UIHelper.FONT_SMALL);
        statusLabel.setForeground(UIHelper.TEXT_SECONDARY);
        statusBar.add(statusLabel, BorderLayout.WEST);
        
        // Thời gian hiện tại
        JLabel timeLabel = new JLabel(java.time.LocalDateTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) + "  ");
        timeLabel.setFont(UIHelper.FONT_SMALL);
        timeLabel.setForeground(UIHelper.TEXT_SECONDARY);
        statusBar.add(timeLabel, BorderLayout.EAST);
        
        // Update time mỗi giây
        Timer timer = new Timer(1000, e -> {
            timeLabel.setText(java.time.LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) + "  ");
        });
        timer.start();
        
        add(statusBar, BorderLayout.SOUTH);
    }
    
    // Main method
    public static void main(String[] args) {
        // Sử dụng FlatLaf Look and Feel (hoặc system default)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            // Cấu hình thêm
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Chạy trên Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}