package com.example.controller;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.text.ParseException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


import com.example.dao.EmployeeDAO;
import com.example.model.Employee;

@WebServlet(name = "EmployeeServlet", urlPatterns= {"/employees"})
public class EmployeeServlet extends HttpServlet {

	private EmployeeDAO employeeDAO; 
	
	private SimpleDateFormat dateFormatter;
	
	 @Override
    public void init() throws ServletException {
        employeeDAO = EmployeeDAO.getInstance();
        
        dateFormatter = new SimpleDateFormat("yyyy-MM-dd");
    }
	
	@Override 
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
		
		String action = request.getParameter("action"); 
		
		if(action == null)
			action = "list"; 
		
		switch (action) {
	        case "new":
	            showNewForm(request, response);
	            break;
	        case "insert":
	            insertEmployee(request, response);
	            break;
	        case "delete":
	            deleteEmployee(request, response);
	            break;
	        case "edit":
	            showEditForm(request, response);
	            break;
	        case "update":
	            updateEmployee(request, response);
	            break;
	        case "search":
	            searchEmployees(request, response);
	            break;
	        default:
	            listEmployees(request, response);
	            break;
		}
	}
		
	
	private void listEmployees(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Add visit count cookie
        Cookie[] cookies = request.getCookies();
        int visitCount = 0;
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("visitCount")) {
                    visitCount = Integer.parseInt(cookie.getValue());
                    break;
                }
            }
        }
        visitCount++;
        Cookie visitCookie = new Cookie("visitCount", String.valueOf(visitCount));
        visitCookie.setMaxAge(24 * 60 * 60); // 24 hours
        response.addCookie(visitCookie);
        request.setAttribute("visitCount", visitCount);
        
        List<Employee> employees = employeeDAO.getAllEmployees();
        request.setAttribute("employees", employees);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/employees.jsp");
        dispatcher.forward(request, response);
    }
    
    private void showNewForm(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/employee-form.jsp");
        dispatcher.forward(request, response);
    }
    
    private void showEditForm(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        Employee employee = employeeDAO.getEmployeeById(id);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/employee-form.jsp");
        request.setAttribute("employee", employee);
        dispatcher.forward(request, response);
    }
    
    private void insertEmployee(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        Employee employee = new Employee();
        populateEmployeeFromRequest(employee, request);
        employeeDAO.saveEmployee(employee);
        response.sendRedirect("employees");
    }
    
    private void updateEmployee(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        Employee employee = employeeDAO.getEmployeeById(id);
        populateEmployeeFromRequest(employee, request);
        employeeDAO.updateEmployee(employee);
        response.sendRedirect("employees");
    }
    
    private void deleteEmployee(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        employeeDAO.deleteEmployee(id);
        response.sendRedirect("employees");
    }
    
    private void searchEmployees(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String keyword = request.getParameter("keyword");
        List<Employee> employees = employeeDAO.searchEmployees(keyword);
        request.setAttribute("employees", employees);
        request.setAttribute("searchKeyword", keyword);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/employees.jsp");
        dispatcher.forward(request, response);
    }
    
    private void populateEmployeeFromRequest(Employee employee, HttpServletRequest request) {
        employee.setFirstName(request.getParameter("firstName"));
        employee.setLastName(request.getParameter("lastName"));
        employee.setEmail(request.getParameter("email"));
        employee.setDepartment(request.getParameter("department"));
        employee.setSalary(Double.parseDouble(request.getParameter("salary")));
        
        try {
            String hireDateStr = request.getParameter("hireDate");
            if (hireDateStr != null && !hireDateStr.isEmpty()) {
                Date hireDate = dateFormatter.parse(hireDateStr);
                employee.setHireDate(hireDate);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
	
	
}
