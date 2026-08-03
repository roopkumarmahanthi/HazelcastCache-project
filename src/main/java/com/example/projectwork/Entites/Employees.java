package com.example.projectwork.Entites;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/* JPA entity class mapped to the employees table in the database.
 * @Data (Lombok) auto-generates getters, setters, equals, hashCode, and toString.
 * @NoArgsConstructor and @AllArgsConstructor (Lombok) generate both constructors.
 * Bean validation annotations enforce data integrity at the API input level. 
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employees {
	/* Primary key for the employees table.
     * Auto-incremented by the database using IDENTITY generation strategy.
     */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	
	@Min(value = 1_000_000,message = "employeeid must be a 7-digit number")
	@Max(value = 9_999_999,message = "employeeid must be a 7-digit number")
	private int employeeid;
	
	@NotBlank(message = "please give valid employeename")
	private String employeename;
	
	@NotBlank(message = "please give valid role")
	private String role;
	
	@NotBlank(message = "Account details is required")
	private String account;
	
	@NotBlank(message = "Location is required")
	private String location;
	
	@Positive(message = "Salary must be positive")
	private int salary;
	
	@Column(unique = true)
	@NotBlank(message = "Please give valid email. Only gmail.com, gmail.in, yahoo.com, yahoo.in are allowed.")
	@Email( regexp = "^[A-Za-z0-9._+%-]+@(gmail|yahoo)\\.(com|in)$"
			,message = "Please give valid email. Only gmail.com, gmail.in, yahoo.com, yahoo.in are allowed.")
	private String email;
	
	@NotBlank(message = "please give valid phonenumber that starts with 6-9 and must contain exactly 10 digits")
	@Pattern(regexp = "^[6-9]\\d{9}",message = "please give valid phonenumber that starts with 6-9 "
			+ "and must contain exactly 10 digits")
	private String phonenumber;
	
//	public String getEmail() {
//		return email;
//	}
//	public void setEmail(String email) {
//		this.email = email;
//	}
//	
//	public String getPhonenumber() {
//		return phonenumber;
//	}
//	public void setPhonenumber(String phonenumber) {
//		this.phonenumber = phonenumber;
//	}
//	
//	public int getId() {
//		return id;
//	}
//	public void setId(int id) {
//		this.id = id;
//	}
//	
//	public int getEmployeeid() {
//		return employeeid;
//	}
//	public void setEmployeeid(int employeeid) {
//		this.employeeid = employeeid;
//	}
//	
//	public String getEmployeename() {
//		return employeename;
//	}
//	public void setEmployeename(String employeename) {
//		this.employeename = employeename;
//	}
//	
//	public String getRole() {
//		return role;
//	}
//	public void setRole(String role) {
//		this.role = role;
//	}
//	
//	public String getAccount() {
//		return account;
//	}
//	public void setAccount(String account) {
//		this.account = account;
//	}
//	
//	public String getLocation() {
//		return location;
//	}
//	public void setLocation(String location) {
//		this.location = location;
//	}
//	
//	public int getSalary() {
//		return salary;
//	}
//	public void setSalary(int salary) {
//		this.salary = salary;
//	}
	
//	public Employees() {
//		
//	}
//	
//	public Employees(
//			int id,
//			@Min(value = 1000000, message = "employeeid must be a 7-digit number") @Max(value = 9999999, message = "employeeid must be a 7-digit number") int employeeid,
//			@NotBlank(message = "please give valid employeename") String employeename,
//			@NotBlank(message = "please give valid role") String role,
//			@NotBlank(message = "please give valid account details") String account,
//			@NotBlank(message = "please give valid location") String location,
//			@Positive(message = "please give valid amount") int salary,
//			@NotBlank(message = "please give valid email") @Email(regexp = "^[A-Za-z0-9._+%-]+@(gmail|yahoo)\\.(com|in)$", message = "please give valid email") String email,
//			@NotBlank(message = "please give valid phonenumber") @Pattern(regexp = "^[6-9]\\d{9}", message = "enter valid phone number") String phonenumber) {
//
//		this.id=id;
//		this.employeeid = employeeid;
//		this.employeename = employeename;
//		this.role = role;
//		this.account = account;
//		this.location = location;
//		this.salary = salary;
//		this.email = email;
//		this.phonenumber = phonenumber;
//	}
}
