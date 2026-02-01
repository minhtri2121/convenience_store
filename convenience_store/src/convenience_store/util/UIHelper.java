package convenience_store.util;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class UIHelper {
    
    // ==================== COLORS ====================
    
    // Primary Colors
    public static final Color PRIMARY_COLOR = new Color(33, 150, 243);      // Blue
    public static final Color PRIMARY_DARK = new Color(25, 118, 210);
    public static final Color PRIMARY_LIGHT = new Color(100, 181, 246);
    
    // Secondary Colors
    public static final Color SECONDARY_COLOR = new Color(255, 152, 0);     // Orange
    public static final Color SECONDARY_DARK = new Color(245, 124, 0);
    
    // Success, Warning, Danger
    public static final Color SUCCESS_COLOR = new Color(76, 175, 80);       // Green
    public static final Color WARNING_COLOR = new Color(255, 193, 7);       // Yellow
    public static final Color DANGER_COLOR = new Color(244, 67, 54);        // Red
    public static final Color INFO_COLOR = new Color(33, 150, 243);         // Blue
    
    // Background Colors
    public static final Color BG_PRIMARY = new Color(250, 250, 250);
    public static final Color BG_SECONDARY = new Color(255, 255, 255);
    public static final Color BG_DARK = new Color(33, 33, 33);
    
    // Text Colors
    public static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    public static final Color TEXT_SECONDARY = new Color(117, 117, 117);
    public static final Color TEXT_WHITE = Color.WHITE;
    
    // Border Colors
    public static final Color BORDER_COLOR = new Color(224, 224, 224);
    
    // ==================== FONTS ====================
    
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBHEADER = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_LARGE = new Font("Segoe UI", Font.BOLD, 20);
    
    // ==================== BUTTONS ====================
    
    // Tạo nút Primary (màu xanh)
    public static JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(FONT_BOLD);
        button.setForeground(TEXT_WHITE);
        button.setBackground(PRIMARY_COLOR);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_DARK);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR);
            }
        });
        
        return button;
    }
    
    // Tạo nút Success (màu xanh lá)
    public static JButton createSuccessButton(String text) {
        JButton button = new JButton(text);
        button.setFont(FONT_BOLD);
        button.setForeground(TEXT_WHITE);
        button.setBackground(SUCCESS_COLOR);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(SUCCESS_COLOR.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(SUCCESS_COLOR);
            }
        });
        
        return button;
    }
    
    // Tạo nút Danger (màu đỏ)
    public static JButton createDangerButton(String text) {
        JButton button = new JButton(text);
        button.setFont(FONT_BOLD);
        button.setForeground(TEXT_WHITE);
        button.setBackground(DANGER_COLOR);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(DANGER_COLOR.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(DANGER_COLOR);
            }
        });
        
        return button;
    }
    
    // Tạo nút Warning (màu vàng)
    public static JButton createWarningButton(String text) {
        JButton button = new JButton(text);
        button.setFont(FONT_BOLD);
        button.setForeground(TEXT_PRIMARY);
        button.setBackground(WARNING_COLOR);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(WARNING_COLOR.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(WARNING_COLOR);
            }
        });
        
        return button;
    }
    
    // Tạo nút Secondary (viền)
    public static JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(FONT_BOLD);
        button.setForeground(PRIMARY_COLOR);
        button.setBackground(Color.WHITE);
        button.setBorder(BorderFactory.createLineBorder(PRIMARY_COLOR, 2));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_LIGHT);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.WHITE);
            }
        });
        
        return button;
    }
    
    // ==================== PANELS ====================
    
    // Tạo panel với border và padding
    public static JPanel createPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(BG_SECONDARY);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                title,
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                FONT_SUBHEADER,
                TEXT_PRIMARY
            ),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        return panel;
    }
    
    // Tạo card (panel bo góc, có shadow)
    public static JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(BG_SECONDARY);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        return card;
    }
    
    // ==================== TEXT FIELDS ====================
    
    // Tạo text field đẹp
    public static JTextField createTextField() {
        JTextField textField = new JTextField();
        textField.setFont(FONT_NORMAL);
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        textField.setPreferredSize(new Dimension(200, 35));
        return textField;
    }
    
    // ==================== TABLES ====================
    
    // Style cho JTable
    public static void styleTable(JTable table) {
        table.setFont(FONT_NORMAL);
        table.setRowHeight(30);
        table.setShowGrid(true);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setBackground(PRIMARY_COLOR);
        table.getTableHeader().setForeground(TEXT_WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.setIntercellSpacing(new Dimension(0, 0));
    }
    
    // ==================== LABELS ====================
    
    // Tạo label tiêu đề
    public static JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_TITLE);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }
    
    // Tạo label header
    public static JLabel createHeaderLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_HEADER);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }
    
    // ==================== DIALOGS ====================
    
    // Hiển thị thông báo thành công
    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Thành công", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    // Hiển thị thông báo lỗi
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Lỗi", 
            JOptionPane.ERROR_MESSAGE);
    }
    
    // Hiển thị thông báo cảnh báo
    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Cảnh báo", 
            JOptionPane.WARNING_MESSAGE);
    }
    
    // Xác nhận hành động
    public static boolean confirm(Component parent, String message) {
        int result = JOptionPane.showConfirmDialog(parent, message, "Xác nhận",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }
}