package com.krishnkant.expensetracker.service;

import java.time.LocalDate;

public interface ReportService {

    byte[] generateExpenseReport(
            Long userId,
            LocalDate start,
            LocalDate end
    );
}