package com.example.restservice;
import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.util.Map;
import java.util.Set;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;


@RestController

@RequestMapping("/employees")
public class EmployeeController {
    private final EmployeeManager employeeManager;

    public EmployeeController(EmployeeManager employeeManager) {
        this.employeeManager = employeeManager;
    }

    @GetMapping
    public Employees getAllEmployees(){
        return employeeManager.getAllEmployees();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable Integer id) {
        Employee employee = employeeManager.getEmployeeById(id);

        if (employee == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(employee);
    }
   @PostMapping
    public ResponseEntity<Void> addEmployee(
    @RequestBody Employee employee
  ) {
    Employee savedEmployee = employeeManager.addEmployee(employee);

    URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(savedEmployee.getId())
        .toUri();

    return ResponseEntity.created(location).build();
}
@PutMapping("/{id}")
public ResponseEntity<Employee> updateEmployee(
        @PathVariable Integer id,
        @RequestBody Employee employee) {

    Employee updatedEmployee =
        employeeManager.updateEmployee(id, employee);

    if (updatedEmployee == null) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok(updatedEmployee);
}

@PatchMapping("/{id}")
public ResponseEntity<Employee> patchEmployee(
        @PathVariable Integer id,
        @RequestBody Map<String, String> updates) {

    Set<String> allowedFields = Set.of(
        "firstName", "lastName", "email", "title"
    );

    if (updates == null || updates.isEmpty()
            || !allowedFields.containsAll(updates.keySet())) {
        return ResponseEntity.badRequest().build();
    }

    Employee updatedEmployee =
        employeeManager.patchEmployee(id, updates);

    if (updatedEmployee == null) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok(updatedEmployee);
}

}