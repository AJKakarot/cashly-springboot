package com.cashly.service;

import com.cashly.entity.Debt;
import com.cashly.entity.Investment;
import com.cashly.entity.Transaction;
import com.cashly.repository.DebtRepository;
import com.cashly.repository.InvestmentRepository;
import com.cashly.repository.TransactionRepository;
import com.cashly.security.SecurityUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ExportService {

    private final TransactionRepository transactionRepository;
    private final DebtRepository debtRepository;
    private final InvestmentRepository investmentRepository;

    public ExportService(TransactionRepository transactionRepository,
                         DebtRepository debtRepository,
                         InvestmentRepository investmentRepository) {
        this.transactionRepository = transactionRepository;
        this.debtRepository = debtRepository;
        this.investmentRepository = investmentRepository;
    }

    public String exportTransactions() {
        UUID userId = SecurityUtils.currentUserId();
        List<Transaction> transactions = transactionRepository.findByUserIdOrderByTransactionDateDesc(userId);
        List<String> lines = new ArrayList<>();
        lines.add("Date,Amount,Currency,Type,Category,Description,Notes,Tags,Receipt URL");
        for (Transaction t : transactions) {
            lines.add(String.join(",",
                    t.getTransactionDate().toString(),
                    t.getAmount().toPlainString(),
                    t.getCurrency(),
                    t.getType().name(),
                    t.getCategory(),
                    csvQuote(t.getDescription()),
                    csvQuote(t.getNotes()),
                    t.getTags(),
                    t.getReceiptUrl()
            ));
        }
        return String.join("\n", lines);
    }

    public String exportDebts() {
        UUID userId = SecurityUtils.currentUserId();
        List<Debt> debts = debtRepository.findByUserIdOrderByCreatedAtDesc(userId);
        List<String> lines = new ArrayList<>();
        lines.add("Person,Amount,Type,Due Date,Status,Notes");
        for (Debt d : debts) {
            lines.add(String.join(",",
                    csvQuote(d.getPerson()),
                    d.getAmount().toPlainString(),
                    d.getType().name(),
                    d.getDueDate() != null ? d.getDueDate().toString() : "",
                    d.getStatus().name(),
                    csvQuote(d.getNotes())
            ));
        }
        return String.join("\n", lines);
    }

    public String exportInvestments() {
        UUID userId = SecurityUtils.currentUserId();
        List<Investment> investments = investmentRepository.findByUserIdOrderByDateAddedDesc(userId);
        List<String> lines = new ArrayList<>();
        lines.add("Name,Type,Invested Amount,Current Value,Returns,Return %,Date Added");
        for (Investment i : investments) {
            BigDecimal returns = i.getCurrentValue().subtract(i.getInvestedAmount());
            String pct = i.getInvestedAmount().compareTo(BigDecimal.ZERO) > 0
                    ? returns.multiply(BigDecimal.valueOf(100)).divide(i.getInvestedAmount(), 1, RoundingMode.HALF_UP).toPlainString()
                    : "0.0";
            lines.add(String.join(",",
                    csvQuote(i.getName()),
                    i.getType(),
                    i.getInvestedAmount().toPlainString(),
                    i.getCurrentValue().toPlainString(),
                    returns.toPlainString(),
                    pct,
                    i.getDateAdded().toString()
            ));
        }
        return String.join("\n", lines);
    }

    public String exportAll() {
        StringBuilder sb = new StringBuilder();
        sb.append("--- TRANSACTIONS ---\n").append(exportTransactions());
        sb.append("\n\n--- DEBTS ---\n").append(exportDebts().substring(exportDebts().indexOf('\n') + 1));
        sb.append("\n\n--- INVESTMENTS ---\n").append(exportInvestments().substring(exportInvestments().indexOf('\n') + 1));
        return sb.toString();
    }

    private String csvQuote(String value) {
        String safe = value != null ? value.replace("\"", "\"\"") : "";
        return "\"" + safe + "\"";
    }
}
