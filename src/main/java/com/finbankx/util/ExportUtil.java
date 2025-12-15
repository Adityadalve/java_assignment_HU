package com.finbankx.util;

import com.finbankx.dto.ReportSummary;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.time.format.DateTimeFormatter;

public class ExportUtil {
    
    public static void exportReportSummaryToCsv(ReportSummary summary, Writer writer) throws IOException {
        CSVFormat format = CSVFormat.DEFAULT.withHeader(
            "Date", "Total Users", "Total Customers", "Total Accounts", "Total Transfers"
        );
        
        try (CSVPrinter printer = new CSVPrinter(writer, format)) {
            printer.printRecord(
                summary.getDate().format(DateTimeFormatter.ISO_DATE),
                summary.getTotalUsers(),
                summary.getTotalCustomers(),
                summary.getTotalAccounts(),
                summary.getTotalTransfers()
            );
        }
    }
    
    public static void exportReportSummaryToXlsx(ReportSummary summary, OutputStream outputStream) throws IOException {
        // Simplified XLSX export - in production, use Apache POI
        // For now, export as CSV format
        StringBuilder sb = new StringBuilder();
        sb.append("Date,Total Users,Total Customers,Total Accounts,Total Transfers\n");
        sb.append(summary.getDate().format(DateTimeFormatter.ISO_DATE))
          .append(",").append(summary.getTotalUsers())
          .append(",").append(summary.getTotalCustomers())
          .append(",").append(summary.getTotalAccounts())
          .append(",").append(summary.getTotalTransfers())
          .append("\n");
        outputStream.write(sb.toString().getBytes());
    }
}

