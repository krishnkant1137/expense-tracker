package com.krishnkant.expensetracker.service.impl;

import com.krishnkant.expensetracker.entity.Expense;
import com.krishnkant.expensetracker.repository.ExpenseRepository;
import com.krishnkant.expensetracker.service.ReportService;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ExpenseRepository expenseRepository;

    @Override
    public byte[] generateExpenseReport(
            Long userId,
            LocalDate start,
            LocalDate end) {

        List<Expense> expenses =
                expenseRepository.findAllByUserAndDateRange(
                        userId,
                        start,
                        end
                );

        ByteArrayOutputStream out = new ByteArrayOutputStream();// internally create dynamic byte array in the memory


//        Document = Blueprint
//        PdfWriter = Translator
//        out = Memory box
        try {
            Document document = new Document(); //empty PDF document
            PdfWriter.getInstance(document, out); //attach with memory
            document.open();

            document.add(new Paragraph("Expense Report"));
            document.add(new Paragraph("From: " + start + " To: " + end));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(3);
            table.addCell("Date");
            table.addCell("Category");
            table.addCell("Amount");

            BigDecimal total = BigDecimal.ZERO;

            for (Expense e : expenses) {
                table.addCell(e.getExpenseDate().toString());
                table.addCell(e.getCategory().name());
                table.addCell(e.getAmount().toString());
                total = total.add(e.getAmount());
            }

            document.add(table);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Total Amount: " + total));

            document.close();

        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF");
        }

        return out.toByteArray();
    }
}