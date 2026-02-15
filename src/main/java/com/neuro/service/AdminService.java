package com.neuro.service;

import com.neuro.repository.OrderDetailsRepository;
import com.neuro.repository.ProductRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AdminService {

    OrderDetailsRepository orderDetailsRepository;
    ProductRepository productRepository;


    private static final String DAILY_REPORT_TITLE = "BÁO CÁO DOANH THU THEO NGÀY";
    private static final String MONTHLY_REPORT_TITLE = "BÁO CÁO DOANH THU THEO THÁNG";
    private static final String YEARLY_REPORT_TITLE= "BÁO CÁO DOANH THU THEO NĂM";


    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ByteArrayInputStream exportRevenueReportByDay() throws IOException {
        List<Object[]> data = orderDetailsRepository.getRevenueByProductPerDay();
        return generateExcelReport(data, DAILY_REPORT_TITLE, true);
    }


    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ByteArrayInputStream exportRevenueReportByMonth() throws IOException {
        List<Object[]> data = orderDetailsRepository.getRevenueByProductPerMonth();
        return generateExcelReport(data, MONTHLY_REPORT_TITLE, false);
    }


    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ByteArrayInputStream exportRevenueReportByYear() throws IOException {
        List<Object[]> data = orderDetailsRepository.getRevenueByProductPerYear();
        return generateExcelReport(data, YEARLY_REPORT_TITLE, true);
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ByteArrayInputStream exportProductReport() throws IOException {
        List<Object[]> data = productRepository.getProductReport();
        return generateProductExcelReport(data, "BÁO CÁO SẢN PHẨM");
    }
    private ByteArrayInputStream generateProductExcelReport(List<Object[]> data, String title) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Báo Cáo Sản Phẩm");

            // style
            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            int rowIndex = 0;

            // Tiêu đề
            rowIndex = createTitleSection(sheet, title, titleStyle, rowIndex);

            // Header
            String[] headers = {
                    "STT", "Mã SP", "Tên sản phẩm", "Giá", "Số lượng",
                    "Trạng thái", "Slug", "Ngày tạo", "Ngày cập nhật", "Danh mục", "Thương hiệu"
            };
            rowIndex = createHeaderRow(sheet, headers, headerStyle, rowIndex);

            // Data rows
            int serial = 1;
            for (Object[] row : data) {
                Row excelRow = sheet.createRow(rowIndex++);
                excelRow.createCell(0).setCellValue(serial++);
                excelRow.createCell(1).setCellValue((String) row[0]);
                excelRow.createCell(2).setCellValue((String) row[1]);
                excelRow.createCell(3).setCellValue(((Number) row[2]).doubleValue());
                excelRow.createCell(4).setCellValue(((Number) row[3]).intValue());
                excelRow.createCell(5).setCellValue((String) row[4]);
                excelRow.createCell(6).setCellValue((String) row[5]);
                excelRow.createCell(7).setCellValue(row[6] != null ? row[6].toString() : "");
                excelRow.createCell(8).setCellValue(row[7] != null ? row[7].toString() : "");
                excelRow.createCell(9).setCellValue((String) row[8]);
                excelRow.createCell(10).setCellValue((String) row[9]);
            }

            autoSizeColumns(sheet, headers.length);

            workbook.write(outputStream);
            return new ByteArrayInputStream(outputStream.toByteArray());
        }
    }


    private ByteArrayInputStream generateExcelReport(List<Object[]> data, String title, boolean isDaily) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Báo Cáo Doanh Thu");

            // Create all required styles
            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);
            CellStyle numberStyle = createNumberStyle(workbook);
            CellStyle currencyStyle = createCurrencyStyle(workbook);
            CellStyle alternateRowStyle = createAlternateRowStyle(workbook);
            CellStyle totalStyle = createTotalStyle(workbook);
            CellStyle dateStyle = createDateStyle(workbook);

            int rowIndex = 0;

            // Create title section with enhanced formatting
            rowIndex = createTitleSection(sheet, title, titleStyle, rowIndex);

            // Create header row
            String[] headers = isDaily
                    ? new String[]{"STT", "Ngày", "Tên Sản Phẩm", "Số Lượng", "Doanh Thu (VNĐ)"}
                    : new String[]{"STT", "Tháng/Năm", "Tên Sản Phẩm", "Số Lượng", "Doanh Thu (VNĐ)"};

            rowIndex = createTitleSection(sheet, title, titleStyle, rowIndex, headers.length);

            // Process data rows with alternating colors
            ReportTotals totals = processDataRows(sheet, data, isDaily, dataStyle,
                    alternateRowStyle, numberStyle,
                    currencyStyle, dateStyle, rowIndex);

            // Create total row
            createTotalRow(sheet, totals, totalStyle, currencyStyle);

            // Auto-size columns for better appearance
            autoSizeColumns(sheet, headers.length);

            // Set print area and page setup
            setupPrintLayout(sheet, totals.getLastRowIndex());

            workbook.write(outputStream);
            return new ByteArrayInputStream(outputStream.toByteArray());
        }
    }

// ================= SECTION CREATION METHODS =================

    private int createTitleSection(Sheet sheet, String title, CellStyle titleStyle, int rowIndex) {
        // Main title
        Row titleRow = sheet.createRow(rowIndex++);
        titleRow.setHeightInPoints(25);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(title.toUpperCase());
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(rowIndex - 1, rowIndex - 1, 0, 4));

        // Add generation date
        Row dateRow = sheet.createRow(rowIndex++);
        Cell dateCell = dateRow.createCell(0);
        dateCell.setCellValue("Ngày tạo báo cáo: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        dateCell.setCellStyle(createSubtitleStyle(sheet.getWorkbook()));
        sheet.addMergedRegion(new CellRangeAddress(rowIndex - 1, rowIndex - 1, 0, 4));

        // Skip one row for spacing
        rowIndex++;
        return rowIndex;
    }
    private int createTitleSection(Sheet sheet, String title, CellStyle titleStyle, int rowIndex, int columnCount) {
        // Main title
        Row titleRow = sheet.createRow(rowIndex++);
        titleRow.setHeightInPoints(25);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(title.toUpperCase());
        titleCell.setCellStyle(titleStyle);

        // merge đủ số cột
        sheet.addMergedRegion(new CellRangeAddress(rowIndex - 1, rowIndex - 1, 0, columnCount - 1));

        // Add generation date
        Row dateRow = sheet.createRow(rowIndex++);
        Cell dateCell = dateRow.createCell(0);
        dateCell.setCellValue("Ngày tạo báo cáo: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        dateCell.setCellStyle(createSubtitleStyle(sheet.getWorkbook()));
        sheet.addMergedRegion(new CellRangeAddress(rowIndex - 1, rowIndex - 1, 0, columnCount - 1));

        // Skip one row for spacing
        rowIndex++;
        return rowIndex;
    }

    private int createHeaderRow(Sheet sheet, String[] headers, CellStyle headerStyle, int rowIndex) {
        Row headerRow = sheet.createRow(rowIndex++);
        headerRow.setHeightInPoints(20);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        return rowIndex;
    }

    private ReportTotals processDataRows(Sheet sheet, List<Object[]> data, boolean isDaily,
                                         CellStyle dataStyle, CellStyle alternateRowStyle,
                                         CellStyle numberStyle, CellStyle currencyStyle,
                                         CellStyle dateStyle, int startRowIndex) {
        int rowIndex = startRowIndex;
        int serialNumber = 1;
        int totalQuantity = 0;
        double totalRevenue = 0;

        for (int i = 0; i < data.size(); i++) {
            Object[] rowData = data.get(i);
            Row excelRow = sheet.createRow(rowIndex++);
            excelRow.setHeightInPoints(18);

            // Choose style based on row index for alternating colors
            CellStyle currentDataStyle = (i % 2 == 0) ? dataStyle : alternateRowStyle;
            CellStyle currentNumberStyle = (i % 2 == 0) ? numberStyle : createAlternateNumberStyle(sheet.getWorkbook());
            CellStyle currentCurrencyStyle = (i % 2 == 0) ? currencyStyle : createAlternateCurrencyStyle(sheet.getWorkbook());

            // Serial number column
            Cell serialCell = excelRow.createCell(0);
            serialCell.setCellValue(serialNumber++);
            serialCell.setCellStyle(currentNumberStyle);

            // Date/Month column
            Cell dateCell = excelRow.createCell(1);
            if (isDaily) {
                dateCell.setCellValue(rowData[3].toString());
            } else {
                int month = ((Number) rowData[3]).intValue();
                int year = ((Number) rowData[4]).intValue();
                dateCell.setCellValue(String.format("%02d/%d", month, year));
            }
            dateCell.setCellStyle(currentNumberStyle);

            // Product name column
            Cell productCell = excelRow.createCell(2);
            productCell.setCellValue((String) rowData[0]);
            productCell.setCellStyle(currentDataStyle);

            // Quantity column
            Cell quantityCell = excelRow.createCell(3);
            int quantity = ((Number) rowData[2]).intValue();
            quantityCell.setCellValue(quantity);
            quantityCell.setCellStyle(currentNumberStyle);
            totalQuantity += quantity;

            // Revenue column
            Cell revenueCell = excelRow.createCell(4);
            double revenue = ((Number) rowData[1]).doubleValue();
            revenueCell.setCellValue(revenue);
            revenueCell.setCellStyle(currentCurrencyStyle);
            totalRevenue += revenue;
        }

        return new ReportTotals(totalQuantity, totalRevenue, rowIndex);
    }
    private void createTotalRow(Sheet sheet, ReportTotals totals, CellStyle totalStyle, CellStyle totalCurrencyStyle) {
        // Add spacing row
        sheet.createRow(totals.getLastRowIndex());

        Row totalRow = sheet.createRow(totals.getLastRowIndex() + 1);
        totalRow.setHeightInPoints(22);

        // Total label
        Cell totalLabelCell = totalRow.createCell(0);
        totalLabelCell.setCellValue("TỔNG CỘNG");
        totalLabelCell.setCellStyle(totalStyle);
        sheet.addMergedRegion(new CellRangeAddress(totals.getLastRowIndex() + 1, totals.getLastRowIndex() + 1, 0, 2));

        // Total quantity
        Cell totalQuantityCell = totalRow.createCell(3);
        totalQuantityCell.setCellValue(totals.getTotalQuantity());
        totalQuantityCell.setCellStyle(totalStyle);

        // Total revenue
        Cell totalRevenueCell = totalRow.createCell(4);
        totalRevenueCell.setCellValue(totals.getTotalRevenue());
        totalRevenueCell.setCellStyle(createTotalCurrencyStyle(sheet.getWorkbook()));
    }

// ================= ENHANCED STYLE CREATION METHODS =================

    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();

        font.setBold(true);
        font.setFontHeightInPoints((short) 18);
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setFontName("Arial");

        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setWrapText(false);

        setEnhancedBorders(style, BorderStyle.MEDIUM);
        return style;
    }

    private CellStyle createSubtitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();

        font.setFontHeightInPoints((short) 10);
        font.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
        font.setFontName("Arial");
        font.setItalic(true);

        style.setFont(font);
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        return style;
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();

        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setFontName("Arial");

        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setWrapText(true);

        setEnhancedBorders(style, BorderStyle.MEDIUM);
        return style;
    }

    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();

        font.setFontHeightInPoints((short) 11);
        font.setFontName("Arial");

        style.setFont(font);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true);

        setBorders(style);
        return style;
    }

    private CellStyle createNumberStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();

        font.setFontHeightInPoints((short) 11);
        font.setFontName("Arial");

        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        setBorders(style);
        return style;
    }

    private CellStyle createCurrencyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();

        font.setFontHeightInPoints((short) 11);
        font.setFontName("Arial");

        style.setFont(font);
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("#,##0"));

        setBorders(style);
        return style;
    }

    private CellStyle createAlternateRowStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();

        font.setFontHeightInPoints((short) 11);
        font.setFontName("Arial");

        style.setFont(font);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setWrapText(true);

        setBorders(style);
        return style;
    }

    private CellStyle createAlternateNumberStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();

        font.setFontHeightInPoints((short) 11);
        font.setFontName("Arial");

        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        setBorders(style);
        return style;
    }

    private CellStyle createAlternateCurrencyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();

        font.setFontHeightInPoints((short) 11);
        font.setFontName("Arial");

        style.setFont(font);
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("#,##0"));

        setBorders(style);
        return style;
    }

    private CellStyle createDateStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();

        font.setFontHeightInPoints((short) 11);
        font.setFontName("Arial");

        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("dd/mm/yyyy"));

        setBorders(style);
        return style;
    }

    private CellStyle createTotalStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();

        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setFontName("Arial");

        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        setEnhancedBorders(style, BorderStyle.MEDIUM);
        return style;
    }

    private CellStyle createTotalCurrencyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();

        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setFontName("Arial");

        style.setFont(font);
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("#,##0"));

        setEnhancedBorders(style, BorderStyle.MEDIUM);
        return style;
    }

// ================= UTILITY METHODS =================

    private void setBorders(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        style.setTopBorderColor(IndexedColors.GREY_40_PERCENT.getIndex());
        style.setBottomBorderColor(IndexedColors.GREY_40_PERCENT.getIndex());
        style.setLeftBorderColor(IndexedColors.GREY_40_PERCENT.getIndex());
        style.setRightBorderColor(IndexedColors.GREY_40_PERCENT.getIndex());
    }

    private void setEnhancedBorders(CellStyle style, BorderStyle borderStyle) {
        style.setBorderTop(borderStyle);
        style.setBorderBottom(borderStyle);
        style.setBorderLeft(borderStyle);
        style.setBorderRight(borderStyle);

        style.setTopBorderColor(IndexedColors.BLACK.getIndex());
        style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        style.setRightBorderColor(IndexedColors.BLACK.getIndex());
    }

    private void autoSizeColumns(Sheet sheet, int columnCount) {
        for (int i = 0; i < columnCount; i++) {
            sheet.autoSizeColumn(i);
            // Set minimum width for better appearance
            int currentWidth = sheet.getColumnWidth(i);
            int minWidth = 2000; // Minimum width in units of 1/256th of a character width
            if (currentWidth < minWidth) {
                sheet.setColumnWidth(i, minWidth);
            }
            // Set maximum width to prevent overly wide columns
            int maxWidth = 8000;
            if (currentWidth > maxWidth) {
                sheet.setColumnWidth(i, maxWidth);
            }
        }
    }

    private void setupPrintLayout(Sheet sheet, int lastRowIndex) {
        sheet.setFitToPage(true);
        sheet.setHorizontallyCenter(true);
        sheet.setVerticallyCenter(false);

        // Set print area
        sheet.getPrintSetup().setPaperSize(PrintSetup.A4_PAPERSIZE);
        sheet.getPrintSetup().setLandscape(true);
        sheet.getPrintSetup().setFitHeight((short) 0);
        sheet.getPrintSetup().setFitWidth((short) 1);

        // Set repeating rows (header row)
        sheet.setRepeatingRows(CellRangeAddress.valueOf("3:3"));
    }

    private static class ReportTotals {
        private final int totalQuantity;
        private final double totalRevenue;
        private final int lastRowIndex;

        public ReportTotals(int totalQuantity, double totalRevenue, int lastRowIndex) {
            this.totalQuantity = totalQuantity;
            this.totalRevenue = totalRevenue;
            this.lastRowIndex = lastRowIndex;
        }

        public int getTotalQuantity() { return totalQuantity; }
        public double getTotalRevenue() { return totalRevenue; }
        public int getLastRowIndex() { return lastRowIndex; }
    }

}

