package com.example.restservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmployeesTests {

    private Employees employees;

    @BeforeEach
    void setUp() {
        employees = new Employees();
    }

    @Test
    void testInitialEmployeeListIsEmpty() {
        assertNotNull(employees.getEmployeeList());
        assertTrue(employees.getEmployeeList().isEmpty());
    }

    @Test
    void testAddEmployee() {
        Employee employeeOne = new Employee(1, "Ada", "Lovelace", "ada@example.com", "Engineer");
        Employee employeeTwo = new Employee(2, "Grace", "Hopper", "grace@example.com", "Architect");

        employees.addEmployee(employeeOne);
        employees.addEmployee(employeeTwo);

        List<Employee> result = employees.getEmployeeList();
        assertEquals(2, result.size());
        assertEquals(employeeOne, result.get(0));
        assertEquals(employeeTwo, result.get(1));
    }

    @Test
    void testSetEmployeeList() {
        Employee employeeOne = new Employee(10, "Alan", "Turing", "alan@example.com", "Researcher");
        Employee employeeTwo = new Employee(20, "Linus", "Torvalds", "linus@example.com", "Creator");
        List<Employee> newList = Arrays.asList(employeeOne, employeeTwo);

        employees.setEmployeeList(newList);

        assertEquals(2, employees.getEmployeeList().size());
        assertEquals(newList, employees.getEmployeeList());
    }
}
