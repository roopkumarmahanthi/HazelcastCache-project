package com.example.projectwork.Controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.projectwork.Entites.Employees;
import com.example.projectwork.Enums.HandleException;
import com.example.projectwork.ExceptionHandler.AlreadyExistsException;
import com.example.projectwork.ExceptionHandler.NotFoundException;
import com.example.projectwork.Services.EmployeeService;
import com.example.projectwork.Services.EmployeeServiceProxies;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/* REST Controller for handling all HTTP requests related to Employee operations.
 * @RequestMapping("/Employee") sets the base URL path for all endpoints in this controller.
 * @RestController combines @Controller and @ResponseBody, so all methods return
 * JSON responses directly without needing @ResponseBody on each method.
 * @Validated enables method-level constraint validation (e.g., @Min, @Max on path variables). 
 */
@RequestMapping("/Employee")
@RestController
@Validated
public class EmployeeController {
	
	/* Constructor injection for EmployeeService.
	 * Declared without @Autowired — Spring automatically detects single-constructor
	 */
	private EmployeeService employeeService;
	private EmployeeServiceProxies employeeServiceProxies;
	
	public EmployeeController(EmployeeService employeeService,EmployeeServiceProxies employeeServiceProxies) {
		this.employeeService=employeeService;
		this.employeeServiceProxies=employeeServiceProxies;
	}
	
	/* Handles GET request to fetch all employees from the database
	 * Returns HTTP 200 (OK) with a list of all employees
	 * If no employees found, returns an empty list 
	 */
	@GetMapping("/all")
	public ResponseEntity<Map<String,Object>> allEmployees(){
		List<Employees> findall = employeeService.findall();
		return ResponseEntity.status(HttpStatus.OK)
				.body(Map.of("employees",findall));
	}
	
	/* Handles GET request to fetch a single employee by their ID
	 * Employee ID must be a valid 7-digit number (1000000 - 9999999)
	 * Returns HTTP 302 (FOUND) with the matched employee details
	 * Throws NotFoundException if no employee exists with the given ID
	 * Throws Validation error if ID is not a 7-digit number
	 */
	@GetMapping("/getEmployee/{id}")
	public ResponseEntity<Map<String,Object>> getEmployee(@PathVariable("id") 
	@Min(value = 1_000_000,message = "employeeid must be a 7-digit number")
	@Max(value = 9_999_999,message = "employeeid must be a 7-digit number")
	int id){
		Optional<Employees> employeeById = employeeServiceProxies.getEmployee(id);
		if(employeeById.isEmpty()) {
			throw new NotFoundException(HandleException.NotFoundException.getMessage());
		}
		return ResponseEntity.status(HttpStatus.FOUND)
				.body(Map.of("employee",employeeById.get()));
	}
	
	/* Handles POST request to add a new employee
	 * Validates request body using @Valid before processing
	 * Checks if employee already exists by employeeId or email
	 * Throws AlreadyExistsException if employeeId or email already exists
	 * Returns HTTP 201 (CREATED) with success message on successful addition 
	 */
	@PostMapping("/addEmployee")
	public ResponseEntity<Map<String,Object>> addEmployee( @Valid @RequestBody Employees employees){
		employeeService.save(employees);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(Map.of("message","Employee add succussfully"));
	}
	
	/* Handles PUT request to update an existing employee details
	 * First checks if employee exists by primary key id
	 * Throws NotFoundException if employee not found
	 * Checks if new employeeId or email conflicts with existing records
	 * Throws AlreadyExistsException if employeeId or email already taken
	 * Returns HTTP 201 (CREATED) with success message on successful update 
	 */
	@PutMapping("/updateEmployee")
	public ResponseEntity<Map<String,Object>> updateEmployee(@RequestBody Employees employees){
		Optional<Employees> employeeById = employeeService.getEmployeeById(employees.getId());
		if(employeeById.isEmpty()) {
			throw new NotFoundException(HandleException.NotFoundException.getMessage());
		}
		employeeService.save(employees);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(Map.of("message","Employee details updated succussfully"));
	}
	
	/* Handles DELETE request to remove an employee by their primary key id
	 * Checks if employee exists before deletion
	 * Throws NotFoundException if no employee found with given id
	 * Returns HTTP 200 (OK) with success message on successful deletion
	 */
	@DeleteMapping("/deleteEmployee/{id}")
	public ResponseEntity<Map<String,Object>> deleteEmployee(@PathVariable("id") int id){
		Optional<Employees> employeeById = employeeService.getEmployeeById(id);
		if(employeeById.isEmpty()) {
			throw new NotFoundException(HandleException.NotFoundException.getMessage());
		}
		employeeService.deleteEmployee(id);
		return ResponseEntity.status(HttpStatus.OK)
				.body(Map.of("message","Employee deleted succussfully"));
	}
	
	/* Handles PATCH request to partially update specific fields of an employee
	 * Accepts a map of field names and values to update
	 * Returns HTTP 400 (BAD REQUEST) if request body is empty
	 * Returns HTTP 200 (OK) with success message on successful partial update 
	 */
	@PatchMapping("/partialUpdate/{id}")
	public ResponseEntity<Map<String,Object>> partialUpdate(@RequestBody HashMap<String,Object> data,@PathVariable("id") int id){
		if(data.isEmpty()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("message","please give valid data"));
		}
		employeeService.partialUpdate(data, id);
		return ResponseEntity.status(HttpStatus.OK)
				.body(Map.of("message","partial updated succussfuly"));
	}
	
	/* Handles GET request to fetch an employee by their email address
	 * Validates email format — only gmail.com, gmail.in, yahoo.com, yahoo.in allowed
	 * Throws NotFoundException if no employee found with given email
	 * Returns HTTP 302 (FOUND) with matched employee details 
	 */
	@GetMapping("/getEmployeeByEmail")
	public ResponseEntity<Map<String,Object>> getEmployeeByEmail(@RequestParam 
					@Email( regexp = "^[A-Za-z0-9._+%-]+@(gmail|yahoo)\\.(com|in)$"
        					,message = "Please give valid email. Only gmail.com, gmail.in, yahoo.com, yahoo.in are allowed.")
					@NotBlank(message = "Email cannot be blank")String email){
		Optional<Employees> employeeById = employeeService.getEmployeeByEmail(email);
		if(employeeById.isEmpty()) {
			throw new NotFoundException(HandleException.NotFoundException.getMessage());
		}
		return ResponseEntity.status(HttpStatus.FOUND)
				.body(Map.of("employee",employeeById.get()));
	}
    
}
