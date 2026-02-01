package convenience_store.util;

import convenience_store.model.Sale;
import convenience_store.model.SaleDetail;

import java.awt.*;
import java.awt.print.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class InvoicePrinter implements Printable {

    private final Sale sale;
    private final List<SaleDetail> saleDetails;
    private final double cashReceived;
    private final double change;

    private final NumberFormat currencyFormat;
    private final SimpleDateFormat dateFormat;

    public InvoicePrinter(Sale sale, List<SaleDetail> saleDetails, double cashReceived, double change) {
        this.sale = sale;
        this.saleDetails = saleDetails;
        this.cashReceived = cashReceived;
        this.change = change;

        this.currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    }

    public void print() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);

        // Giấy in nhiệt 80mm (~72-76mm vùng in thực tế)
        Paper paper = new Paper();
        double width = 226.77;   // 80mm → points
        double height = 700.0;   // đủ dài, tự động cắt
        paper.setSize(width, height);
        paper.setImageableArea(12, 10, width - 24, height - 20); // lề trái/phải ~4mm mỗi bên

        PageFormat pf = job.defaultPage();
        pf.setPaper(paper);
        pf.setOrientation(PageFormat.PORTRAIT);

        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
        if (pageIndex > 0) return NO_SUCH_PAGE;

        Graphics2D g2d = (Graphics2D) graphics;
        g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

        // Font nhất quán
        Font titleFont    = new Font("Arial", Font.BOLD, 14);
        Font headerFont   = new Font("Arial", Font.BOLD, 11);
        Font normalFont   = new Font("Arial", Font.PLAIN, 10);
        Font boldFont     = new Font("Arial", Font.BOLD, 10);

        int y = 10;
        int lineHeight = 14;
        double pageWidth = pageFormat.getImageableWidth();

        // Header
        g2d.setFont(titleFont);
        drawCenteredString(g2d, "CỬA HÀNG TIỆN LỢI", (int)pageWidth, y);
        y += lineHeight + 4;

        g2d.setFont(normalFont);
        drawCenteredString(g2d, "Nguyễn Văn Cừ, Ninh Kiều, Cần Thơ", (int)pageWidth, y);
        y += lineHeight;
        drawCenteredString(g2d, "ĐT: 0706 323 325", (int)pageWidth, y);
        y += lineHeight + 8;

        g2d.drawLine(0, y, (int)pageWidth, y);
        y += 12;

        // Tiêu đề hóa đơn
        g2d.setFont(headerFont);
        drawCenteredString(g2d, "HÓA ĐƠN BÁN HÀNG", (int)pageWidth, y);
        y += lineHeight + 8;

        // Thông tin
        g2d.setFont(normalFont);
        g2d.drawString("Mã HD: " + sale.getSaleId(), 10, y); y += lineHeight;
        g2d.drawString("Ngày:  " + dateFormat.format(sale.getSaleDate()), 10, y); y += lineHeight;
        g2d.drawString("NV:    " + sale.getEmployeeName(), 10, y); y += lineHeight + 6;

        g2d.drawLine(0, y, (int)pageWidth, y);
        y += 10;

        // Bảng header
        g2d.setFont(boldFont);
        g2d.drawString("Tên hàng", 10, y);
        g2d.drawString("SL",   110, y);
        g2d.drawString("Đơn giá", 140, y);
        g2d.drawString("Thành tiền", 185, y);
        y += lineHeight;

        g2d.drawLine(0, y, (int)pageWidth, y);
        y += 6;

        // Chi tiết
        g2d.setFont(normalFont);
        for (SaleDetail d : saleDetails) {
            String name = d.getProductName();
            if (name.length() > 18) name = name.substring(0, 15) + "...";

            g2d.drawString(name, 10, y);
            g2d.drawString(String.valueOf(d.getQuantity()), 110, y);
            g2d.drawString(currencyFormat.format(d.getUnitPrice()), 140, y);
            g2d.drawString(currencyFormat.format(d.getSubtotal()), 185, y);
            y += lineHeight;
        }

        y += 4;
        g2d.drawLine(0, y, (int)pageWidth, y);
        y += 12;

        // Tổng kết
        g2d.setFont(boldFont);
        g2d.drawString("TỔNG CỘNG:", 10, y);
        g2d.drawString(currencyFormat.format(sale.getTotalAmount()) + " đ", 185, y);
        y += lineHeight;

        g2d.setFont(normalFont);
        g2d.drawString("Tiền khách đưa:", 10, y);
        g2d.drawString(currencyFormat.format(cashReceived) + " đ", 185, y);
        y += lineHeight;

        g2d.drawString("Tiền thừa:", 10, y);
        g2d.drawString(currencyFormat.format(change) + " đ", 185, y);
        y += lineHeight + 12;

        g2d.drawLine(0, y, (int)pageWidth, y);
        y += 18;

        // Footer
        g2d.setFont(normalFont);
        drawCenteredString(g2d, "CẢM ƠN QUÝ KHÁCH!", (int)pageWidth, y);
        y += lineHeight;
        drawCenteredString(g2d, "HẸN GẶP LẠI!", (int)pageWidth, y);

        return PAGE_EXISTS;
    }

    private void drawCenteredString(Graphics2D g2d, String text, int width, int y) {
        FontMetrics fm = g2d.getFontMetrics();
        int x = (width - fm.stringWidth(text)) / 2;
        g2d.drawString(text, x, y);
    }
}