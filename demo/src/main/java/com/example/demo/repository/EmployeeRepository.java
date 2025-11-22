package com.example.demo.repository;

import com.example.demo.model.Employee;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface EmployeeRepository extends ReactiveCrudRepository<Employee, Long> {

    Flux<Employee> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrRoleContainingIgnoreCase(
            String firstName, String lastName, String role);

    Flux<Employee> findByDepartmentIgnoreCase(String department);

}
