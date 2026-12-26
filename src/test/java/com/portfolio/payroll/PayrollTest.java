package com.portfolio.payroll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PayrollTest {
    @Test void calculatesGrossAndNetInMinorUnits(){
        var p=Payroll.calculate(300000,50000,20000);
        assertEquals(350000,p.gross());assertEquals(330000,p.net());
    }
    @Test void rejectsDeductionAboveGross(){assertThrows(IllegalArgumentException.class,()->Payroll.calculate(100,0,101));}
    @Test void rejectsNegativeAmount(){assertThrows(IllegalArgumentException.class,()->Payroll.calculate(-1,100,0));}
    @Test void rejectsOverflow(){assertThrows(ArithmeticException.class,()->Payroll.calculate(Long.MAX_VALUE,1,0));}
}
