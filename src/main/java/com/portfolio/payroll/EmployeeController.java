package com.portfolio.payroll;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.sql.Statement;
@RestController
@RequestMapping("/api")
public class EmployeeController {
    private final JdbcTemplate db;
    public EmployeeController(JdbcTemplate db){this.db=db;}
    public record Employee(long id,String name,String department,long basePay){}
    public record EmployeeInput(@NotBlank @Size(max=100) String name,@NotBlank @Size(max=80) String department,@Min(0) @Max(1000000000) long basePay){}
    public record PayInput(@NotNull @Pattern(regexp="\\d{4}-(0[1-9]|1[0-2])") String month,@Min(0) @Max(1000000000) long allowance,@Min(0) @Max(1000000000) long deduction){}
    private Employee employee(long id){
        try{return db.queryForObject("SELECT * FROM employees WHERE id=?",(rs,n)->new Employee(rs.getLong("id"),rs.getString("name"),rs.getString("department"),rs.getLong("base_pay")),id);}
        catch(EmptyResultDataAccessException ex){throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Employee not found");}
    }
    @GetMapping("/employees")
    List<Employee> list(){return db.query("SELECT * FROM employees ORDER BY name",(rs,n)->new Employee(rs.getLong("id"),rs.getString("name"),rs.getString("department"),rs.getLong("base_pay")));}
    @PostMapping("/employees")
    @ResponseStatus(HttpStatus.CREATED)
    Employee create(@Valid @RequestBody EmployeeInput input){
        var key=new GeneratedKeyHolder();
        db.update(con->{var ps=con.prepareStatement("INSERT INTO employees(name,department,base_pay) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS);ps.setString(1,input.name().trim());ps.setString(2,input.department().trim());ps.setLong(3,input.basePay());return ps;},key);
        return employee(key.getKey().longValue());
    }
    @PostMapping("/employees/{id}/statements/preview")
    Map<String,Object> preview(@PathVariable long id,@Valid @RequestBody PayInput input){
        var employee=employee(id);
        try {
            var month=YearMonth.parse(input.month());
            var statement=Payroll.calculate(employee.basePay(),input.allowance(),input.deduction());
            return Map.of("employee",employee,"month",month.toString(),"statement",statement);
        }catch(IllegalArgumentException|ArithmeticException ex){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,ex.getMessage());}
    }
    @PostMapping("/employees/{id}/statements")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    Map<String,Object> save(@PathVariable long id,@Valid @RequestBody PayInput input){
        var employee=employee(id);
        var data=preview(id,input);
        var s=(Payroll.Statement)data.get("statement");
        try{db.update("INSERT INTO statements(employee_id,pay_month,base,allowance,deduction,gross,net) VALUES(?,?,?,?,?,?,?)",id,input.month(),employee.basePay(),s.allowance(),s.deduction(),s.gross(),s.net());}
        catch(org.springframework.dao.DuplicateKeyException ex){throw new ResponseStatusException(HttpStatus.CONFLICT,"Statement already exists for this employee and month");}
        return data;
    }
    @GetMapping("/statements")
    List<Map<String,Object>> statements(){return db.queryForList("SELECT e.name,s.pay_month,s.gross,s.deduction,s.net FROM statements s JOIN employees e ON s.employee_id=e.id ORDER BY s.pay_month DESC,e.name");}
}
