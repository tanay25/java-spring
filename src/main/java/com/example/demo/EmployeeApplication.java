package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@SpringBootApplication
@RestController
@RequestMapping("/employees")
public class EmployeeApplication {
    private final List<Map<String, Object>> employees = new CopyOnWriteArrayList<>();

    public EmployeeApplication() {
        employees.add(new LinkedHashMap<>(Map.of("id", 1, "name", "Tanay", "department", "IT")));
        employees.add(new LinkedHashMap<>(Map.of("id", 2, "name", "Rahul", "department", "HR")));
    }

    public static void main(String[] args) {
        SpringApplication.run(EmployeeApplication.class, args);
    }

    @GetMapping
    public List<Map<String, Object>> getEmployees() {
        return employees;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getEmployee(@PathVariable int id) {
        return employees.stream().filter(e -> ((Number)e.get("id")).intValue() == id)
                .findFirst().orElse(Map.of("message", "Employee not found"));
    }

    @PostMapping
    public Map<String, Object> addEmployee(@RequestBody Map<String, Object> employee) {
        employees.add(employee);
        return employee;
    }

    @GetMapping("/health")
    public String health() {
        return "Employee Application is running!";
    }

    @GetMapping("/message")
    public String message() {
        return "Hello from Jenkins CI/CD!";
    }
}
