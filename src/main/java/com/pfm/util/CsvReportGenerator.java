package com.pfm.util;

import com.pfm.model.Transaction;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class CsvReportGenerator implements ReportGenerator {
    @Override
    public void generate(List<Transaction> transactions, String outputPath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputPath))) {
            writer.println("ID,Date,Description,Category,Type,Amount");
            for (Transaction t : transactions) {
                writer.printf("%s,%s,%s,%s,%s,%.2f%n",
                        t.getId(),
                        t.getDate(),
                        escapeCsv(t.getDescription()),
                        t.getCategory().getName(),
                        t.getType(),
                        t.getAmount());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String escapeCsv(String data) {
        if (data == null)
            return "";
        if (data.contains(",") || data.contains("\"") || data.contains("\n")) {
            data = data.replace("\"", "\"\"");
            return "\"" + data + "\"";
        }
        return data;
    }
}
