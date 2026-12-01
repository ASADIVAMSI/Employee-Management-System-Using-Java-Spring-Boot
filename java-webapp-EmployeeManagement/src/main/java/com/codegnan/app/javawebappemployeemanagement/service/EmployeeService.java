package com.codegnan.app.javawebappemployeemanagement.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.codegnan.app.javawebappemployeemanagement.dao.EmployeeDao;
import com.codegnan.app.javawebappemployeemanagement.entity.Employee;

@Component
public class EmployeeService {
	@Autowired
	private EmployeeDao employeeDao;

	@Transactional
	public boolean signUp(Employee employee) {
		Employee newEmployee = employeeDao.save(employee);

		return newEmployee != null;
	}

	@Transactional
	public List<Employee> getEmployeesList() {
		return employeeDao.findAll();
	}

	@Transactional(readOnly = true)
	public Optional<Employee> getEmployeeById(int employeeId) {
		return employeeDao.findById(employeeId);
	}

	@Transactional
	public Employee createEmployee(Employee employee) {
		return employeeDao.save(employee);
	}

	@Transactional
	public Optional<Employee> updateEmployee(int employeeId, Employee employee) {
		return employeeDao.findById(employeeId).map(existingEmployee -> {
			employee.setEmployeeId(employeeId);
			return employeeDao.save(employee);
		});
	}

	@Transactional
	public boolean deleteEmployee(int employeeId) {
		if (!employeeDao.existsById(employeeId)) {
			return false;
		}

		employeeDao.deleteById(employeeId);
		return true;
	}

	@Transactional
	public Employee signIn(String emailAddress, String loginPassword) {
		return employeeDao.findByEmailAddressAndLoginPassword(emailAddress, loginPassword);
	}
}