package com.example.restservice;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)

class EmployeeControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EmployeeManager employeeManager;

    @Test
    void testGetAllEmployees() throws Exception {
        Employees employees = new Employees();
        employees.setEmployeeList(List.of(
            new Employee(1, "Ada", "Lovelace", "ada.lovelace@example.com", "Engineer")
        ));
        when(employeeManager.getAllEmployees()).thenReturn(employees);

        mockMvc.perform(get("/employees"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.employeeList[0].employee_id").value(1))
            .andExpect(jsonPath("$.employeeList[0].first_name").value("Ada"));
            
    }

    @Test
    void testGetEmployeeByIdFound() throws Exception {
        Employee employee = new Employee(1, "Ada", "Lovelace", "ada.lovelace@example.com", "Engineer");
        when(employeeManager.getEmployeeById(1)).thenReturn(employee);

        mockMvc.perform(get("/employees/1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.employee_id").value(1))
            .andExpect(jsonPath("$.email").value("ada.lovelace@example.com"));
    }
    @Test
    void testGetEmployeeByIdNotFound() throws Exception {
        when(employeeManager.getEmployeeById(99)).thenReturn(null);

        mockMvc.perform(get("/employees/99"))
            .andExpect(status().isNotFound());
    }

    @Test
     void testAddEmployeeReturnsCreatedWithLocationHeader() throws Exception {
        Employee newEmployee = new Employee(null, "Grace", "Hopper", "grace.hopper@example.com", "Solutions Architect");
       Employee savedEmployee = new Employee(2, "Grace", "Hopper", "grace@example.com", "Architect");
        when(employeeManager.addEmployee(any(Employee.class))).thenReturn(savedEmployee);

         mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newEmployee)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/employees/2"));
     }

     @Test
    void testUpdateEmployeeFound() throws Exception {
        Employee newEmployee = new Employee(1, "Ada", "Byron", "ada@example.com", "Lead");
        when(employeeManager.updateEmployee(eq(1), any(Employee.class))).thenReturn(newEmployee);

        mockMvc.perform(put("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newEmployee)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.last_name").value("Byron"))
                .andExpect(jsonPath("$.title").value("Lead"));
    }

    @Test
    void testUpdateEmployeeNotFound() throws Exception {
        Employee newEmployee = new Employee(99, "Ada", "Byron", "ada@example.com", "Lead");
        when(employeeManager.updateEmployee(eq(99), any(Employee.class))).thenReturn(null);

        mockMvc.perform(put("/employees/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newEmployee)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testPatchEmployeeSuccess() throws Exception {
        Employee updatedEmployee = new Employee(1, "Ada", "Lovelace", "ada@example.com", "Principal Engineer");
        when(employeeManager.patchEmployee(eq(1), any())).thenReturn(updatedEmployee);

        mockMvc.perform(patch("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("title", "Principal Engineer"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Principal Engineer"));
    }

    @Test
    void testPatchEmployeeDisallowedFieldReturnsBadRequest() throws Exception {
        mockMvc.perform(patch("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("id", "999"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testPatchEmployeeEmptyBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(patch("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testPatchEmployeeNotFound() throws Exception {
        when(employeeManager.patchEmployee(eq(99), any())).thenReturn(null);

        mockMvc.perform(patch("/employees/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("title", "Manager"))))
                .andExpect(status().isNotFound());
    }
}

