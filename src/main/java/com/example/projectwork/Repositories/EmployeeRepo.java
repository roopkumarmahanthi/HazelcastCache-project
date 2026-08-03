package com.example.projectwork.Repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.projectwork.Entites.Employees;

/* Repository interface for performing CRUD and custom query operations on the Employees entity.
 * @Repository marks this as a Spring Data repository bean, enabling exception translation
 * from JPA-specific exceptions to Spring's DataAccessException hierarchy.
 * Extends JpaRepository<Employees, Integer> which provides built-in methods such as:
 * save(), findById(), findAll(), deleteById(), and more — with Integer as the primary key type. 
 */
@Repository
public interface EmployeeRepo extends JpaRepository<Employees, Integer> {
		Optional<Employees> findByEmployeeid(int employeeid);
		
		@Query(value = "select e from Employees e where e.email = :email")
		Optional<Employees> findByEmail(@Param("email") String email);
}
