package com.example.restservice;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;




class EmployeeTests {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test 
    void testParameterizedConstructorAndGetters() {
        Employee employee = new Employee(1, "Dante", "Alighieri", "dante@example.com", "Poet");

        assertEquals(1, employee.getId());
        assertEquals("Dante", employee.getFirstName());
        assertEquals("Alighieri", employee.getLastName());
        assertEquals("dante@example.com", employee.getEmail());
        assertEquals("Poet", employee.getTitle());
    }
    @Test 
    void testNoArgsConstructorAndSetters() {
        Employee employee = new Employee();
        employee.setId(2);
        employee.setFirstName("Anabel");
        employee.setLastName("Smith");
        employee.setEmail("anabel@example.com");
        employee.setTitle("Writer");

        assertEquals(2, employee.getId());
        assertEquals("Anabel", employee.getFirstName());
        assertEquals("Smith", employee.getLastName());
        assertEquals("anabel@example.com", employee.getEmail());
        assertEquals("Writer", employee.getTitle());
    }

    @Test 
    void testToString() {
        Employee employee = new Employee(1, "Dante", "Alighieri", "dante@example.com", "Poet");
        String expectedString = "Employee [id=1, firstName=Dante, lastName=Alighieri, email=dante@example.com, title=Poet]";
        assertEquals(expectedString, employee.toString());
    }

    @Test
    void testSerializationAndDeserialization() throws Exception {
        Employee originalEmployee = new Employee(1, "Dante", "Alighieri", "dante@example.com", "Poet");

        String employeeJson = objectMapper.writeValueAsString(originalEmployee);

         assertTrue(employeeJson.contains("\"employee_id\":1"));
        assertTrue(employeeJson.contains("\"first_name\":\"Dante\""));
        assertTrue(employeeJson.contains("\"last_name\":\"Alighieri\""));
        assertTrue(employeeJson.contains("\"email\":\"dante@example.com\""));
        assertTrue(employeeJson.contains("\"title\":\"Poet\""));
    }
    @Test
    void testDeserializationWithPrimaryJsonProperties() throws Exception {
        String json = """
                {
                  "employee_id": 20,
                  "first_name": "Linus",
                  "last_name": "Torvalds",
                  "email": "linus@example.com",
                  "title": "Creator"
                }
                """;

        Employee employee = objectMapper.readValue(json, Employee.class);

        assertEquals(20, employee.getId());
        assertEquals("Linus", employee.getFirstName());
        assertEquals("Torvalds", employee.getLastName());
        assertEquals("linus@example.com", employee.getEmail());
        assertEquals("Creator", employee.getTitle());
    }

    @Test
    void testDeserializationWithJsonAliases() throws Exception {
        String json = """
                {
                  "id": 30,
                  "firstName": "Margaret",
                  "lastName": "Hamilton",
                  "email": "margaret@example.com",
                  "title": "Director"
                }
                """;

        Employee employee = objectMapper.readValue(json, Employee.class);

        assertEquals(30, employee.getId());
        assertEquals("Margaret", employee.getFirstName());
        assertEquals("Hamilton", employee.getLastName());
        assertEquals("margaret@example.com", employee.getEmail());
        assertEquals("Director", employee.getTitle());
    }
    }