package com.example.projectwork;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.projectwork.Entites.Employees;
import com.example.projectwork.Repositories.EmployeeRepo;
import com.example.projectwork.Services.EmployeeService;
import com.example.projectwork.Services.EmployeeServiceProxies;

/* Test: getEmployeeByEmail() in the service layer.
 * Stubs findByEmail() to return a pre-built employee for "roopkumar@gmail.com".
 * Verifies that:
 * - The returned employee's name exactly equals "roop kumar" (positive assertion).
 * - The repository's findByEmail() was invoked exactly once with the correct email.
 * Uses assertEquals and assertNotEquals to confirm the correct employee record was retrieved. 
 */
@ExtendWith(MockitoExtension.class)
public class ServiceTests {

    /* Mocked instance of EmployeeRepo created by Mockito.
     * No real database interaction occurs — all repository calls are stubbed
     * using when().thenReturn() to control test behavior. 
     */
	@Mock
	private EmployeeRepo employeeRepo;
	
	/* Real instance of EmployeeService with the mocked EmployeeRepo injected into it.
     * @InjectMocks instructs Mockito to inject all @Mock fields into this instance,
     * allowing service logic to be tested against controlled repository responses. 
     */
	@InjectMocks
	private EmployeeService employeeService;
	
	@InjectMocks
	private EmployeeServiceProxies employeeServiceProxies;
	
	@Test
	public void getEmployeeByEmail() {
		Employees employees=new Employees(1,2423023, "roop kumar", "programmer analyst trainee", "key bank",
				"chennai", 25000, "roopkumar@gmail.com", "9381853719");
		when(employeeRepo.findByEmail("roopkumar@gmail.com")).thenReturn(Optional.of(employees));
		Optional<Employees> result= employeeService.getEmployeeByEmail("roopkumar@gmail.com");
		assertEquals("roop kumar", result.get().getEmployeename());
		verify(employeeRepo).findByEmail("roopkumar@gmail.com");
	}
	
	@Test
	public void getEmployee() {
		Employees employees=new Employees(1,2423023, "roop kumar", "programmer analyst trainee", "key bank",
				"chennai", 25000, "roopkumar@gmail.com", "9381853719");
		when(employeeRepo.findByEmployeeid(2423023)).thenReturn(Optional.of(employees));
		Optional<Employees> result= employeeServiceProxies.getEmployee(2423023);
		assertNotEquals("roop", result.get().getEmployeename());
		verify(employeeRepo).findByEmployeeid(2423023);
	}
	
	
	
}
