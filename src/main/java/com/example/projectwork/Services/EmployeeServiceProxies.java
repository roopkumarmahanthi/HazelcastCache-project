package com.example.projectwork.Services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.example.projectwork.Entites.Employees;
import com.example.projectwork.Repositories.EmployeeRepo;

@Service
public class EmployeeServiceProxies {

    /* Injects the EmployeeRepo dependency automatically by Spring's IoC container. */
	@Autowired
	private EmployeeRepo employeeRepo;
	
	/* Retrieves an employee by their custom business identifier (employeeid). */
	@Cacheable(value = "employees",key = "#employeeid")
	public  Optional<Employees> getEmployee(int employeeid) {
		System.out.println("calling from db");
		return employeeRepo.findByEmployeeid(employeeid);
	}
}
