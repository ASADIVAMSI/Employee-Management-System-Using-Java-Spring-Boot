package com.codegnan.app.javawebappemployeemanagement.resource;

import java.net.URI;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.codegnan.app.javawebappemployeemanagement.entity.Employee;
import com.codegnan.app.javawebappemployeemanagement.service.EmployeeService;

import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;


@Component
@Path("/employee")
@Produces(MediaType.APPLICATION_JSON)
public class EmployeeResourceImpl implements EmployeeResource{

	private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

	private final EmployeeService employeeService;

	public EmployeeResourceImpl(EmployeeService employeeService) {
		this.employeeService = employeeService;
	}
	//ENDPOINT
	// POST /employee with application/x-www-form-urlencoded keeps the original sign-up form endpoint.
	@Override
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	public Response signUp(@FormParam("fname") String firstName, @FormParam("lname") String lastName,
			@FormParam("dob") String dateOfBirth, @FormParam("emadd") String emailAddress,
			@FormParam("lpass") String loginPassword) {
		Employee employee = new Employee();
		employee.setFirstName(firstName);
		employee.setLastName(lastName);
		employee.setDateOfBirth(dateOfBirth);
		employee.setEmailAddress(emailAddress);
		employee.setLoginPassword(loginPassword);

		String validationError = validate(employee);
		if (validationError != null) {
			return badRequest(validationError);
		}

		if (!employeeService.signUp(employee)) {
			return Response.serverError().entity("Employee could not be created").build();
		}
		return Response.status(Response.Status.CREATED).entity("Employee created").build();
	}

	//ENDPOINT
	// POST /employee with application/json creates an employee and returns its resource URL.
	@Override
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	public Response createEmployee(Employee employee) {
		String validationError = validate(employee);
		if (validationError != null) {
			return badRequest(validationError);
		}

		employee.setEmployeeId(0);
		Employee createdEmployee = employeeService.createEmployee(employee);
		return Response.created(URI.create("/employee/" + createdEmployee.getEmployeeId()))
				.entity(toPublicEmployee(createdEmployee)).build();
	}

	//ENDPOINT
	// GET /employee returns all employees without exposing stored passwords.
	@Override
	@GET
	public Response getEmployees() {
		List<Employee> employees = employeeService.getEmployeesList().stream()
				.map(EmployeeResourceImpl::toPublicEmployee)
				.collect(Collectors.toList());
		return Response.ok(employees).build();
	}

	//ENDPOINT
	// GET /employee/{employeeId} returns one employee, or 404 when it does not exist.
	@Override
	@GET
	@Path("/{employeeId}")
	public Response getEmployee(@PathParam("employeeId") int employeeId) {
		if (employeeId <= 0) {
			return badRequest("employeeId must be a positive number");
		}

		return employeeService.getEmployeeById(employeeId)
				.map(EmployeeResourceImpl::toPublicEmployee)
				.map(employee -> Response.ok(employee).build())
				.orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
						.entity("Employee not found").build());
	}

	//ENDPOINT
	// PUT /employee/{employeeId} replaces the employee's editable fields.
	@Override
	@PUT
	@Path("/{employeeId}")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response updateEmployee(@PathParam("employeeId") int employeeId, Employee employee) {
		if (employeeId <= 0) {
			return badRequest("employeeId must be a positive number");
		}
		if (employee != null && employee.getEmployeeId() != 0 && employee.getEmployeeId() != employeeId) {
			return badRequest("employeeId in the request body must match the URL");
		}

		String validationError = validate(employee);
		if (validationError != null) {
			return badRequest(validationError);
		}

		return employeeService.updateEmployee(employeeId, employee)
				.map(EmployeeResourceImpl::toPublicEmployee)
				.map(updatedEmployee -> Response.ok(updatedEmployee).build())
				.orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
						.entity("Employee not found").build());
	}

	//ENDPOINT
	// DELETE /employee/{employeeId} removes one employee.
	@Override
	@DELETE
	@Path("/{employeeId}")
	public Response deleteEmployee(@PathParam("employeeId") int employeeId) {
		if (employeeId <= 0) {
			return badRequest("employeeId must be a positive number");
		}
		if (!employeeService.deleteEmployee(employeeId)) {
			return Response.status(Response.Status.NOT_FOUND).entity("Employee not found").build();
		}
		return Response.noContent().build();
	}

	private static String validate(Employee employee) {
		if (employee == null) {
			return "Employee request body is required";
		}
		if (isBlank(employee.getFirstName())) {
			return "firstName is required";
		}
		if (isBlank(employee.getLastName())) {
			return "lastName is required";
		}
		if (isBlank(employee.getDateOfBirth())) {
			return "dateOfBirth is required";
		}
		if (isBlank(employee.getEmailAddress()) || !EMAIL_PATTERN.matcher(employee.getEmailAddress()).matches()) {
			return "A valid emailAddress is required";
		}
		if (isBlank(employee.getLoginPassword())) {
			return "loginPassword is required";
		}
		return null;
	}

	private static boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	private static Response badRequest(String message) {
		return Response.status(Response.Status.BAD_REQUEST).entity(message).build();
	}

	private static Employee toPublicEmployee(Employee employee) {
		Employee publicEmployee = new Employee(employee.getEmployeeId(), employee.getFirstName(),
				employee.getLastName(), employee.getDateOfBirth(), employee.getEmailAddress(), null);
		return publicEmployee;
	}
}
