package com.portfolio.payroll;
public final class Payroll {
    private Payroll(){}
    public record Statement(long base,long allowance,long deduction,long gross,long net){}
    public static Statement calculate(long base,long allowance,long deduction){
        if(base<0||allowance<0||deduction<0) throw new IllegalArgumentException("Amounts must be nonnegative");
        long gross=Math.addExact(base,allowance);
        if(deduction>gross) throw new IllegalArgumentException("Deduction exceeds gross");
        return new Statement(base,allowance,deduction,gross,gross-deduction);
    }
}
