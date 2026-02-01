package convenience_store.util;

import convenience_store.model.Sale;
import convenience_store.model.SaleDetail;

import javax.swing.*;
import java.awt.*;
import java.awt.print.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class SimplePDFExporter {

    private Sale sale;
    private List<SaleDetail> saleDetails;
    private double cashReceived;
    private double change;

    private NumberFormat currencyFormat;
    private SimpleDateFormat dateFormat;

    public SimplePDFExporter(Sale sale, List<SaleDetail> saleDetails, double cashReceived, double change) {
        this.sale = sale;
        this.saleDetails = saleDetails;
        this.cashReceived = cashReceived;
        this.change = change;

        this.currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    }

    public boolean exportToText(String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("               CỬA HÀNG TIỆN LỢI\n");
            writer.write("     Nguyễn Văn Cừ, Ninh Kiều, Cần Thơ\n");
            writer.write("           ĐT: 0706 323 325\n");
            writer.write("=======================================\n\n");

            writer.write("          HÓA ĐƠN BÁN HÀNG\n\n");

            writer.write("Mã HD: " + sale.getSaleId() + "\n");
            writer.write("Ngày:  " + dateFormat.format(sale.getSaleDate()) + "\n");
            writer.write("NV:    " + sale.getEmployeeName() + "\n");
            writer.write("---------------------------------------\n");

            writer.write(String.format("%-20s %6s %11s %11s\n", 
                "Tên hàng", "SL", "Đơn giá", "Thành tiền"));
            writer.write("---------------------------------------\n");

            for (SaleDetail d : saleDetails) {
                String name = d.getProductName();
                if (name.length() > 20) name = name.substring(0, 17) + "...";

                writer.write(String.format("%-20s %6d %11s %11s\n",
                    name, d.getQuantity(),
                    currencyFormat.format(d.getUnitPrice()),
                    currencyFormat.format(d.getSubtotal())));
            }

            writer.write("---------------------------------------\n");

            writer.write(String.format("%-27s %11s\n", "Tổng cộng:", 
                currencyFormat.format(sale.getTotalAmount()) + " đ"));
            writer.write(String.format("%-27s %11s\n", "Tiền khách đưa:", 
                currencyFormat.format(cashReceived) + " đ"));
            writer.write(String.format("%-27s %11s\n", "Tiền thừa:", 
                currencyFormat.format(change) + " đ"));

            writer.write("\n=======================================\n");
            writer.write("          CẢM ƠN QUÝ KHÁCH!\n");
            writer.write("           Hẹn gặp lại!\n");
            writer.write("=======================================\n");

            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean exportToHTML(String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("<!DOCTYPE html>\n<html>\n<head>\n<meta charset='UTF-8'>\n");
            writer.write("<title>Hóa đơn " + sale.getSaleId() + "</title>\n");
            writer.write("<style>\n");
            writer.write("body{font-family:'DejaVu Sans',Arial,sans-serif;width:72mm;margin:8mm;font-size:13px;line-height:1.3}");
            writer.write("h1{font-size:18px;margin:0;text-align:center}");
            writer.write("h2{font-size:15px;margin:8px 0;text-align:center}");
            writer.write(".header{text-align:center;font-size:12px;margin:4px 0}");
            writer.write("table{width:100%;border-collapse:collapse;font-size:13px}");
            writer.write("th,td{padding:3px 2px;text-align:left}");
            writer.write("th{border-bottom:1px dashed #000}");
            writer.write("tr.total td{font-weight:bold;font-size:14px}");
            writer.write(".right{text-align:right}.center{text-align:center}");
            writer.write("hr.dashed{border:0;border-top:1px dashed #000;margin:8px 0}");
            writer.write("</style>\n</head>\n<body>\n");

            writer.write("<h1>CỬA HÀNG TIỆN LỢI</h1>\n");
            writer.write("<div class='header'>Nguyễn Văn Cừ, Ninh Kiều, Cần Thơ<br>Điện thoại: 0706 323 325</div>\n");
            writer.write("<hr class='dashed'>\n");

            writer.write("<h2>HÓA ĐƠN BÁN HÀNG</h2>\n");

            writer.write("<div>Mã HĐ: <strong>" + sale.getSaleId() + "</strong></div>\n");
            writer.write("<div>Ngày: " + dateFormat.format(sale.getSaleDate()) + "</div>\n");
            writer.write("<div>Nhân viên: " + sale.getEmployeeName() + "</div>\n");
            writer.write("<hr class='dashed'>\n");

            writer.write("<table>\n<tr><th>Tên sản phẩm</th><th class='right'>SL</th><th class='right'>Đơn giá</th><th class='right'>TT</th></tr>\n");

            for (SaleDetail d : saleDetails) {
                writer.write("<tr><td>" + d.getProductName().replace("&", "&amp;") + "</td>");
                writer.write("<td class='right'>" + d.getQuantity() + "</td>");
                writer.write("<td class='right'>" + currencyFormat.format(d.getUnitPrice()) + "</td>");
                writer.write("<td class='right'>" + currencyFormat.format(d.getSubtotal()) + "</td></tr>\n");
            }

            writer.write("</table>\n<hr class='dashed'>\n");

            writer.write("<table style='margin-top:4px'>\n");
            writer.write("<tr class='total'><td>TỔNG CỘNG</td><td class='right'>" + currencyFormat.format(sale.getTotalAmount()) + " đ</td></tr>\n");
            writer.write("<tr><td>Tiền khách đưa</td><td class='right'>" + currencyFormat.format(cashReceived) + " đ</td></tr>\n");
            writer.write("<tr><td>Tiền thừa</td><td class='right'>" + currencyFormat.format(change) + " đ</td></tr>\n");
            writer.write("</table>\n");

            writer.write("<hr class='dashed'>\n");
            writer.write("<div class='center'><strong>CẢM ƠN QUÝ KHÁCH!<br>HẸN GẶP LẠI!</strong></div>\n");

            writer.write("</body>\n</html>");
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void exportWithDialog(Component parent) {
        String[] options = {"HTML (in từ trình duyệt)", "TEXT (file văn bản)"};
        int choice = JOptionPane.showOptionDialog(parent,
            "Chọn định dạng xuất hóa đơn:", "Xuất hóa đơn",
            JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, options, options[0]);

        if (choice == -1) return;

        boolean isHTML = (choice == 0);
        String extension = isHTML ? ".html" : ".txt";

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Lưu hóa đơn");
        fc.setSelectedFile(new File("HoaDon_" + sale.getSaleId() + extension));

        fc.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(extension);
            }
            public String getDescription() {
                return isHTML ? "HTML Files (*.html)" : "Text Files (*.txt)";
            }
        });

        if (fc.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            String path = file.getAbsolutePath();
            if (!path.toLowerCase().endsWith(extension)) path += extension;

            boolean success = isHTML ? exportToHTML(path) : exportToText(path);

            if (success) {
                JOptionPane.showMessageDialog(parent, "Xuất thành công!\n" + path, "Thành công", JOptionPane.INFORMATION_MESSAGE);

                if (JOptionPane.showConfirmDialog(parent, "Mở file ngay?", "Mở file", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    try {
                        Desktop.getDesktop().open(new File(path));
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            } else {
                JOptionPane.showMessageDialog(parent, "Xuất thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}