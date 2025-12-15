package com.example.dao;

import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

import org.hibernate.Session;

import com.example.model.Employee;
import com.example.util.Hiberanteutil;
import com.org.FirstHibernate.HibernateUtil;

public class EmployeeDAO {
	
	private static EmployeeDAO instance; 
	
	private EmployeeDAO() {}
	
	public static synchronized EmployeeDAO getInstance() {
		
		if(instance == null) {
			instance = new EmployeeDAO();
		}
		
		return instance; 
	}

	public void saveEmployee(Employee employee) {
		
		Transaction transaction = null; 
		
		try(Session session = Hiberanteutil.getSessionFactory().openSession()){
			
			transaction = session.beginTransaction(); 
			
			session.save(employee); 
			
			transaction.commit(); 
			
		} catch (Exception e) {
			
			if (transaction != null) {
				
				transaction.rollback();
				
			}
			
			e.printStackTrace();
		}
	}
	
	 // Update employee
    public void updateEmployee(Employee employee) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(employee);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
	
	public void deleteEmployee(int id) {
		
		Transaction transaction = null; 
		
		try(Session session = HibernateUtil.getSessionFactory().openSession()){
			
			transaction = session.beginTransaction(); 
			
			Employee employee = session.get(Employee.class, id); 
			
			if(employee != null)
				session.delete(employee);
			
			transaction.commit();
		
		} catch (Exception e) {
			
			if(transaction != null) {
				
				transaction.rollback();
			}
			
			e.printStackTrace();
		}
	}
	
	public Employee getEmployeeById(int id) {
		
		try(Session session = HibernateUtil.getSessionFactory().openSession()){
			
			return session.get(Employee.class, id); 
		} catch (Exception e ) {
			
			e.printStackTrace();
			
			return null; 
		}
	}
	
	
    public List<Employee> getAllEmployees() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Employee> query = session.createQuery("from Employee", Employee.class);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // Search employees by name
    public List<Employee> searchEmployees(String keyword) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Employee> query = session.createQuery(
                "from Employee e where e.firstName like :keyword or e.lastName like :keyword", 
                Employee.class);
            query.setParameter("keyword", "%" + keyword + "%");
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
	
	
}
