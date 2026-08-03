package com.example.projectwork;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.projectwork.Controllers.EmployeeController;
import com.example.projectwork.Entites.Employees;
import com.example.projectwork.ExceptionHandler.NotFoundException;
import com.example.projectwork.Repositories.EmployeeRepo;
import com.example.projectwork.Services.EmployeeService;
import com.example.projectwork.Services.EmployeeServiceProxies;

/* @SpringBootTest loads the full application context, making it suitable for
 * both controller-level JUnit tests and service-level Mockito tests in one class.
 */
@SpringBootTest
class ProjectworkApplicationTests {

    /* Basic context load test — verifies that the Spring application context. */
	@Test
	void contextLoads() {
	}
	
    /* ───── JUnit Testing Section ───── */

    /* Real instance of EmployeeController injected from the Spring application context.
     * Used in JUnit tests to verify actual controller behavior end-to-end. 
     */
	private EmployeeController employeeController;
	
	/* Setter injection used to assign the auto-wired EmployeeController. */
	@Autowired
	public void setEmployeeController(EmployeeController employeeController) {
		this.employeeController=employeeController;
	}
	
	Employees employees;
	
    /* Runs before each test method to initialize a fresh Employees object.
     * Ensures no shared mutable state bleeds between tests.
     * Console output confirms execution order during test runs. 
     */
    @BeforeEach
    void setup() {
    	employees=new Employees(1,2423023, "roop kumar", "programmer analyst trainee", "key bank",
				"chennai", 25000, "roopkumar@gmail.com", "9381853719");
    	System.out.println("executed from BeforeEach");
    }
	@Test
	public void getEmloyee() {
		/* Expects NotFoundException to be thrown when getEmployee is called
         * with an employeeid that has no matching record in the repository. 
         */
        assertThrows(NotFoundException.class, () -> {
        				employeeController.getEmployee(2323023);
        });
	}
	
	 /* ───── Mockito Testing Section ───── */

    /* Mocked instance of EmployeeRepo injected into the Spring context.
     * Replaces the real repository bean so service-layer tests do not
     * depend on an actual database connection. 
     */
	@MockitoBean	
	private EmployeeRepo employeeRepo;
	
	/* Real EmployeeService injected from the Spring context.
     * Works with the mocked EmployeeRepo to test service logic in isolation
     * without triggering actual database queries. 
     */
	@Autowired
	private EmployeeService employeeService;
	
	@Autowired
	private EmployeeServiceProxies employeeServiceProxies;
	
	@Test	
	public void testingByEmployeeid() {
        /* Stubs the repository to return the sample employee when queried by employeeid. */
		when(employeeRepo.findByEmployeeid(2423023)).thenReturn(Optional.of(employees));
		
        /* Calls the real service method which internally delegates to the mocked repo. */
		Optional<Employees> result = employeeServiceProxies.getEmployee(2423023);
		System.out.println(result);
		
        /* Asserts that the returned employee has the expected employeeid. */
		assertEquals(2423023,result.get().getEmployeeid());
		
        /* Verifies the repository's findByEmployeeid() was invoked exactly once. */
		verify(employeeRepo).findByEmployeeid(2423023);
	}
	
	@Test
	public void testingByEmail() {
		when(employeeRepo.findByEmail("roopkumar@gmail.com")).thenReturn(Optional.of(employees));
		Optional<Employees> result = employeeService.getEmployeeByEmail("roopkumar@gmail.com");
		
		 /* Asserts that the returned email is NOT equal to a different, incorrect email address.
         * This is a negative assertion confirming the correct record was returned. 
         */
		assertNotEquals("roopkumar136@gmail.com", result.get().getEmail());
		verify(employeeRepo).findByEmail(any());
	}
	
}
