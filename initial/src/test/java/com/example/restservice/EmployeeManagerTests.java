package com.example.restservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeManagerTests {

    @Mock
    private ObjectMapper objectMapper;

    private EmployeeManager employeeManager;

    @BeforeEach
    void setUp() throws Exception {
        Employees initialEmployees = new Employees();
        initialEmployees.setEmployeeList(new ArrayList<>(List.of(
                new Employee(1, "Ada", "Lovelace", "ada@example.com", "Engineer"),
                new Employee(2, "Grace", "Hopper", "grace@example.com", "Architect")
        )));

        when(objectMapper.readValue(any(InputStream.class), eq(Employees.class)))
                .thenReturn(initialEmployees);

        employeeManager = new EmployeeManager(objectMapper);
    }

    @Test
    void testGetAllEmployees() {
        Employees result = employeeManager.getAllEmployees();

        assertNotNull(result);
        assertEquals(2, result.getEmployeeList().size());
    }

    @Test
    void testGetEmployeeByIdFound() {
        Employee found = employeeManager.getEmployeeById(1);

        assertNotNull(found);
        assertEquals("Ada", found.getFirstName());
    }

    @Test
    void testGetEmployeeByIdNotFound() {
        assertNull(employeeManager.getEmployeeById(99));
    }

    @Test
    void testAddEmployeeAssignsNextIdAndAddsToList() {
        Employee newEmp = new Employee(null, "Alan", "Turing", "alan@example.com", "Researcher");

        Employee saved = employeeManager.addEmployee(newEmp);

        assertEquals(3, saved.getId());
        assertEquals(3, employeeManager.getAllEmployees().getEmployeeList().size());
        assertEquals("Alan", employeeManager.getEmployeeById(3).getFirstName());
    }

    @Test
    void testAddEmployeeWhenListIsEmptyStartsAtId1() throws Exception {
        ObjectMapper emptyMapper = mock(ObjectMapper.class);
        Employees emptyEmployees = new Employees();
        when(emptyMapper.readValue(any(InputStream.class), eq(Employees.class)))
                .thenReturn(emptyEmployees);

        EmployeeManager emptyManager = new EmployeeManager(emptyMapper);
        Employee saved = emptyManager.addEmployee(
                new Employee(null, "Linus", "Torvalds", "linus@example.com", "Creator")
        );

        assertEquals(1, saved.getId());
    }

    @Test
    void testUpdateEmployeeFound() {
        Employee updates = new Employee(null, "Ada", "Byron", "ada.byron@example.com", "Lead Engineer");

        Employee result = employeeManager.updateEmployee(1, updates);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Byron", result.getLastName());
        assertEquals("ada.byron@example.com", result.getEmail());
        assertEquals("Lead Engineer", result.getTitle());
    }

    @Test
    void testUpdateEmployeeNotFound() {
        Employee updates = new Employee(null, "Nobody", "Here", "no@example.com", "None");

        assertNull(employeeManager.updateEmployee(99, updates));
    }

    @Test
    void testPatchEmployeeUpdatesOnlyProvidedFields() {
        Map<String, String> updates = Map.of(
                "title", "Principal Engineer",
                "email", "new.ada@example.com"
        );

        Employee result = employeeManager.patchEmployee(1, updates);

        assertNotNull(result);
        assertEquals("Ada", result.getFirstName());
        assertEquals("Lovelace", result.getLastName());
        assertEquals("new.ada@example.com", result.getEmail());
        assertEquals("Principal Engineer", result.getTitle());
    }

    @Test
    void testPatchEmployeeNotFound() {
        assertNull(employeeManager.patchEmployee(99, Map.of("title", "Manager")));
    }

}
