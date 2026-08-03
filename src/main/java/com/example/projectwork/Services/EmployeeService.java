package com.example.projectwork.Services;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

import com.example.projectwork.Entites.Employees;
import com.example.projectwork.Enums.HandleException;
import com.example.projectwork.ExceptionHandler.AlreadyExistsException;
import com.example.projectwork.ExceptionHandler.NotFoundException;
import com.example.projectwork.Repositories.EmployeeRepo;

@Service
public class EmployeeService {
	
    /* Injects the EmployeeRepo dependency automatically by Spring's IoC container. */
	@Autowired
	private EmployeeRepo employeeRepo;
	
	@Autowired
	private EmployeeServiceProxies proxies;

	/* Retrieves all employee records from the database. */
	public List<Employees> findall() {
		return employeeRepo.findAll();
	}
	
	/* Saves a new employee to the database after validating uniqueness.
     * Checks both employeeid and email for duplicates before persisting.
     * Throws AlreadyExistsException if either employeeid or email already exists. 
     */
	public  Employees save(Employees employees) {
		Optional<Employees> employee = proxies.getEmployee(employees.getEmployeeid());
		Optional<Employees> employeeByEmail = getEmployeeByEmail(employees.getEmail());
		if(employee.isPresent() || employeeByEmail.isPresent()) {
			throw new AlreadyExistsException(HandleException.AlreadyExistsException.getMessage());
		}
		return	employeeRepo.save(employees);
	}
	
	/* Deletes an employee record from the database using the primary key (id). */
	public void deleteEmployee(int id) {
		employeeRepo.deleteById(id);
	}
	
	 /* Performs a partial update on an existing employee record using reflection.
     * Accepts a map of field names and their new values, along with the employee's primary key (id).
     * Only the fields present in the map are updated; other fields remain unchanged.
     * Throws NotFoundException if no employee is found with the given id.
     * Throws AlreadyExistsException if updated employeeid or email conflicts with existing records.
     */
	public void partialUpdate(HashMap<String,Object> data,int id){

		Employees byId= employeeRepo.findAll()
											 .stream()
											 .filter(employee -> employee.getId()==id)
											 .findFirst()
											 .orElseThrow(()-> new NotFoundException(HandleException.NotFoundException.getMessage()));
		data.forEach((key, value) ->{
			try {
				if(key.equals("employeeid")){
					Optional<Employees> employeeByEmployeeid = proxies.getEmployee((int)value);
					if(employeeByEmployeeid.isPresent()) {
					throw new AlreadyExistsException(HandleException.AlreadyExistsException.getMessage());
				}
				}
				if(key.equals("email")) {
					Optional<Employees> employeeByEmail = getEmployeeByEmail((String)value);
					if(employeeByEmail.isPresent()) {
					throw new AlreadyExistsException(HandleException.AlreadyExistsException.getMessage());
				}
				}
				Field field= ReflectionUtils.findField(Employees.class,key);
//				Field field = byId.getClass().getDeclaredField(key);
				/* Makes the private field accessible via reflection and sets its new value. */
//				field.setAccessible(true);
//				field.set(byId,value);
				ReflectionUtils.makeAccessible(field);
				ReflectionUtils.setField(field,byId,value);
			}
			catch(Exception e) {
				/*throws NoSuchFieldException
				 * if the key does not match any declared field name in the class. 
				 */
				throw new NotFoundException(HandleException.NotFoundException.getMessage());
			}
		});
		employeeRepo.save(byId);
	}
	
	
	/* Retrieves an employee by their database primary key (id). */
	public  Optional<Employees> getEmployeeById(int id) {
		return employeeRepo.findById(id);
	}
	
	/* Retrieves an employee by their database primary key (id). */
	public  Optional<Employees> getEmployeeByEmail(String email) {
		return employeeRepo.findByEmail(email);
	}
}
