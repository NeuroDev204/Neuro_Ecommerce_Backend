package com.neuro.service;

import com.neuro.dto.request.order.OrderDetailsRequest;
import com.neuro.dto.request.order.OrderItemRequest;
import com.neuro.dto.request.order.OrderSummaryRequest;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PdfReportService {
    public byte[] exportOrderSummaryReport(List<OrderSummaryRequest> data, String title) throws Exception {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter.getInstance(document, out);
        document.open();

        // Tiêu đề
        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Paragraph para = new Paragraph(title, font);
        para.setAlignment(Element.ALIGN_CENTER);
        document.add(para);
        document.add(new Paragraph(" ")); // dòng trống

        // Bảng
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);
        table.addCell("Thời gian");
        table.addCell("Số đơn hàng");
        table.addCell("Doanh thu");

        for (OrderSummaryRequest row : data) {
            table.addCell(row.getPeriod());
            table.addCell(row.getTotalOrders().toString());
            table.addCell(row.getTotalRevenue().toString());
        }
        document.add(table);
        document.close();

        return out.toByteArray();
    }


    public byte[] exportOrderDetailReport(List<OrderDetailsRequest> data, String title) throws Exception {
        Document document = new Document(PageSize.A4.rotate()); // ngang để chứa nhiều cột
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter.getInstance(document, out);
        document.open();

        // Tiêu đề
        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Paragraph para = new Paragraph(title, font);
        para.setAlignment(Element.ALIGN_CENTER);
        document.add(para);
        document.add(new Paragraph(" "));

        // Bảng chi tiết
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3, 1, 2, 2, 3});

        table.addCell("Tên sản phẩm");
        table.addCell("Số lượng");
        table.addCell("Đơn giá");
        table.addCell("Thành tiền");
        table.addCell("Ngày tạo đơn");

        double grandTotal = 0;

        for (OrderDetailsRequest order : data) {
            for (OrderItemRequest item : order.getItems()) {
                table.addCell(item.getProductName());
                table.addCell(String.valueOf(item.getQuantity()));
                table.addCell(String.format("%.2f", item.getPrice()));
                table.addCell(String.format("%.2f", item.getTotal()));
                table.addCell(order.getCreatedAt());

                grandTotal += item.getTotal();
            }
        }

        document.add(table);

        // Tổng cộng cuối
        Paragraph totalPara = new Paragraph("Tổng doanh thu: " + String.format("%.2f", grandTotal),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
        totalPara.setAlignment(Element.ALIGN_RIGHT);
        document.add(totalPara);

        document.close();
        return out.toByteArray();
    }
}
