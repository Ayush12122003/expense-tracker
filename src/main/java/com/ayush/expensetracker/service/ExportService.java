package com.ayush.expensetracker.service;

import com.ayush.expensetracker.entity.Expense;
import com.ayush.expensetracker.entity.User;
import com.ayush.expensetracker.repository.ExpenseRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ExportService {

    private final ExpenseRepository repo;

    public ExportService(ExpenseRepository repo) { this.repo = repo; }

    public byte[] toPdf(User user) {
        List<Expense> expenses = repo.findByUserOrderByDateDesc(user);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document();
        PdfWriter.getInstance(doc, out);
        doc.open();

        doc.add(new Paragraph("Expense Report - " + user.getName(),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
        doc.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(new float[]{2, 4, 3, 3});
        table.setWidthPercentage(100);
        Font bold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
        for (String h : new String[]{"Date", "Title", "Category", "Amount"}) {
            PdfPCell c = new PdfPCell(new Phrase(h, bold));
            c.setBackgroundColor(java.awt.Color.LIGHT_GRAY);
            table.addCell(c);
        }
        BigDecimal total = BigDecimal.ZERO;
        for (Expense e : expenses) {
            table.addCell(e.getDate().toString());
            table.addCell(e.getTitle());
            table.addCell(e.getCategory());
            PdfPCell amt = new PdfPCell(new Phrase(e.getAmount().toPlainString()));
            amt.setHorizontalAlignment(Element.ALIGN_RIGHT);
            table.addCell(amt);
            total = total.add(e.getAmount());
        }
        doc.add(table);
        doc.add(new Paragraph(" "));
        doc.add(new Paragraph("Total: " + total.toPlainString(), bold));
        doc.close();
        return out.toByteArray();
    }

    public byte[] toExcel(User user) throws IOException {
        List<Expense> expenses = repo.findByUserOrderByDateDesc(user);
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Expenses");
            CellStyle headerStyle = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font f = wb.createFont();
            f.setBold(true);
            headerStyle.setFont(f);

            Row header = sheet.createRow(0);
            String[] cols = {"Date", "Title", "Category", "Amount", "Notes"};
            for (int i = 0; i < cols.length; i++) {
                Cell c = header.createCell(i);
                c.setCellValue(cols[i]);
                c.setCellStyle(headerStyle);
            }
            int r = 1;
            for (Expense e : expenses) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(e.getDate().toString());
                row.createCell(1).setCellValue(e.getTitle());
                row.createCell(2).setCellValue(e.getCategory());
                row.createCell(3).setCellValue(e.getAmount().doubleValue());
                row.createCell(4).setCellValue(e.getNotes() == null ? "" : e.getNotes());
            }
            Row totalRow = sheet.createRow(r);
            totalRow.createCell(2).setCellValue("Total");
            totalRow.createCell(3).setCellFormula("SUM(D2:D" + r + ")");
            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);

            wb.write(out);
            return out.toByteArray();
        }
    }
}
