package com.example.restservice;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import java.util.Map;

import tools.jackson.databind.ObjectMapper;

@Component
public class EmployeeManager {

    private final Employees employees;

    public EmployeeManager(ObjectMapper objectMapper) {

        try (InputStream inputStream =
                 new ClassPathResource("employees.json").getInputStream()) {

            this.employees = objectMapper.readValue(
                inputStream,
                Employees.class
            );

        } catch (IOException e) {
            throw new IllegalStateException(
                "Could not load employees.json", e
            );
        }
    }

    public Employees getAllEmployees() {
        return employees;
    }

    public Employee getEmployeeById(Integer id) {
        return employees.getEmployeeList()
            .stream()
            .filter(employee -> employee.getId().equals(id))
            .findFirst()
            .orElse(null);
    }

    public Employee addEmployee(Employee employee) {
        Integer nextId = employees.getEmployeeList()
            .stream()
            .mapToInt(Employee::getId)
            .max()
            .orElse(0) + 1;

        employee.setId(nextId);
        employees.addEmployee(employee);

        return employee;
    }
    public Employee updateEmployee(Integer id, Employee updatedEmployee) {

    Employee existingEmployee = getEmployeeById(id);

    if (existingEmployee == null) {
        return null;
    }

    existingEmployee.setFirstName(updatedEmployee.getFirstName());
    existingEmployee.setLastName(updatedEmployee.getLastName());
    existingEmployee.setEmail(updatedEmployee.getEmail());
    existingEmployee.setTitle(updatedEmployee.getTitle());

    return existingEmployee;
}
public Employee patchEmployee(
        Integer id,
        Map<String, String> updates) {

    Employee existingEmployee = getEmployeeById(id);

    if (existingEmployee == null) {
        return null;
    }

    if (updates.containsKey("firstName")) {
        existingEmployee.setFirstName(updates.get("firstName"));
    }

    if (updates.containsKey("lastName")) {
        existingEmployee.setLastName(updates.get("lastName"));
    }

    if (updates.containsKey("email")) {
        existingEmployee.setEmail(updates.get("email"));
    }

    if (updates.containsKey("title")) {
        existingEmployee.setTitle(updates.get("title"));
    }

    return existingEmployee;
}
}