package com.example.accountbook.vo;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DailyStatisticsVO {

    private LocalDate date;
    private BigDecimal incomeTotal;
    private BigDecimal expenseTotal;
    private BigDecimal balance;

    public DailyStatisticsVO() {
    }

    public DailyStatisticsVO(LocalDate date, BigDecimal incomeTotal, BigDecimal expenseTotal, BigDecimal balance) {
        this.date = date;
        this.incomeTotal = incomeTotal;
        this.expenseTotal = expenseTotal;
        this.balance = balance;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public BigDecimal getIncomeTotal() {
        return incomeTotal;
    }

    public void setIncomeTotal(BigDecimal incomeTotal) {
        this.incomeTotal = incomeTotal;
    }

    public BigDecimal getExpenseTotal() {
        return expenseTotal;
    }

    public void setExpenseTotal(BigDecimal expenseTotal) {
        this.expenseTotal = expenseTotal;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
