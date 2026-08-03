package com.example.projectwork;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.anyString;

import com.example.projectwork.Entites.Employees;
import com.example.projectwork.Services.EmployeeService;
import com.example.projectwork.Services.EmployeeServiceProxies;
import com.fasterxml.jackson.databind.ObjectMapper;

/* Unit test class for the Employee Controller layer.
 * @WebMvcTest loads only the web layer (Controller + MockMvc) without starting a full server.
 * EmployeeService is mocked using @MockitoBean to isolate controller logic from business logic.
 * Each test simulates an HTTP request and verifies the response status and body. 
 */
@WebMvcTest
public class ControllerTests {

    /* MockMvc is used to simulate HTTP requests to the controller
     * without starting an actual servlet container. Auto-injected by @WebMvcTest.
     */
	@Autowired
	private MockMvc mockMvc;
	
	/* Mocked instance of EmployeeService injected into the Spring context.
     * Replaces the real service bean so controller tests remain isolated
     * from database or business logic dependencies. 
     */
	@MockitoBean
	private EmployeeService employeeService;
	
	@MockitoBean
	private EmployeeServiceProxies employeeServiceProxies;
	
    /* ObjectMapper is used to serialize Java objects into JSON strings
     * for use as request bodies in POST/PUT/PATCH test requests. 
     */
	@Autowired
	private ObjectMapper mapper;
	
	@Test
	public void getEmployeeById() throws Exception{
	    /* Creates a sample Employees object to simulate a found record in the service layer. */
		Employees employees=new Employees(1,2423023, "roop kumar", "programmer analyst trainee", "key bank",
				"chennai", 25000, "roopkumar@gmail.com", "9381853719");
		/* Stubs getEmployee(2423023) to return the sample employee wrapped in Optional. */
		when(employeeServiceProxies.getEmployee(2423023)).thenReturn(Optional.of(employees));
		
		/* Performs a GET request and asserts HTTP 302 FOUND status
         * and that the response JSON contains the expected employeename. 
         */
		mockMvc.perform(get("/Employee/getEmployee/{id}",2423023))
		.andExpect(status().isFound())
		.andExpect(jsonPath("$.employee.employeename").value("roop kumar"));
		
		/* Verifies that the service method was invoked exactly once with the correct argument. */
	    verify(employeeServiceProxies).getEmployee(2423023);
	}
	
	@Test
	public void addEmployee() throws Exception{
		Employees employees=new Employees(2,2423023, "roop kumar", "programmer analyst trainee", "key bank",
				"chennai", 25000, "roopkumar@gmail.com", "9381853719");
		when(employeeServiceProxies.getEmployee(2423023)).thenReturn(Optional.empty());
		
		/* Stubs getEmployeeByEmail() to return empty for any email string,
         * simulating no duplicate email exists. 
         */
		when(employeeService.getEmployeeByEmail(anyString())).thenReturn(Optional.empty());
		
		/* Stubs save() to return the same employee object, simulating a successful save. */
		when(employeeService.save(employees)).thenReturn(employees);
		
        /* Performs a POST request with the employee JSON body
         * and asserts that the response status is HTTP 201 CREATED. 
         */
		mockMvc.perform(post("/Employee/addEmployee")
				.contentType(MediaType.APPLICATION_JSON)
				.content(mapper.writeValueAsString(employees)))
		.andExpect(status().isCreated());
	}
	
	@Test
	public void deleteEmployee() throws Exception{
		Employees employees=new Employees(1,2423023, "roop kumar", "programmer analyst trainee", "key bank",
				"chennai", 25000, "roopkumar@gmail.com", "9381853719");
		
        /* Stubs getEmployeeById(2) to return empty, simulating that no employee
         * with primary key id=2 exists in the database. 
         */
		when(employeeService.getEmployeeById(2)).thenReturn(Optional.empty());
		
		/* Performs a DELETE request for id=2 and asserts
         * that the response status is HTTP 404 NOT FOUND. 
         */
		mockMvc.perform(delete("/Employee/deleteEmployee/{id}",2))
		.andExpect(status().isNotFound());
		
        /* Verifies that getEmployeeById() was invoked exactly once with id=2,
         * confirming the controller correctly delegates the lookup before deletion. 
         */
	    verify(employeeService).getEmployeeById(2);
	}
	
}
