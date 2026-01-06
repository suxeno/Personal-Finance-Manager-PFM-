package com.pfm.util;

import com.pfm.model.Transaction;
import java.util.List;

public interface ReportGenerator {
    void generate(List<Transaction> transactions, String outputPath);
}
