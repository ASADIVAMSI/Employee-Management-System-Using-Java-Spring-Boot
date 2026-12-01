package com.codegnan.app.javawebappemployeemanagement.resource;

import java.util.List;

import jakarta.ws.rs.core.Response;

import com.codegnan.app.javawebappemployeemanagement.entity.Employee;

public interface EmployeeResource {
	Response signUp(String firstName, String lastName, String dateOfBirth, String emailAddress, String loginPassword);

	Response createEmployee(Employee employee);

	Response getEmployees();

	Response getEmployee(int employeeId);

	Response updateEmployee(int employeeId, Employee employee);

	Response deleteEmployee(int employeeId);
}
