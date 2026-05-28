package com.example.accountbook.vo;

import java.math.BigDecimal;

public class MonthlyStatisticsVO {

    private BigDecimal incomeTotal;
    private BigDecimal expenseTotal;
    private BigDecimal balance;

    public MonthlyStatisticsVO() {
    }

    public MonthlyStatisticsVO(BigDecimal incomeTotal, BigDecimal expenseTotal, BigDecimal balance) {
        this.incomeTotal = incomeTotal;
        this.expenseTotal = expenseTotal;
        this.balance = balance;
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
