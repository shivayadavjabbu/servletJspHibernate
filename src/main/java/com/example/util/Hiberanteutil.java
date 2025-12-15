package com.example.util;

import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

public class Hiberanteutil {
	
	private static StandardServiceRegistry registry; 
	
	private static SessionFactory sessionFactory; 
	
	private static SessionFactory getSessionFactory() {
		
		if(sessionFactory == null) {
			
			try {
				
				//create registry
				registry = new StandardServiceRegistryBuilder().configure("hibernate.cfg.xml").build(); 
				
				//Create metadata Sources 
				MetadataSources sources = new MetadataSources(registry); 
				
				//create Metadata and maps to orm model 
				Metadata metadata = sources.getMetadataBuilder().build(); 
				
				//create Session Factory 
				sessionFactory = metadata.getSessionFactoryBuilder().build(); 
				
			} catch (Exception e) {
				
				e.printStackTrace();
				
				if(registry != null)
					StandardServiceRegistryBuilder.destroy(registry);
			}
				
		}
		
		return sessionFactory; 
	}
	
	public static void shutdown() {
		
        if (registry != null) {
        	
            StandardServiceRegistryBuilder.destroy(registry);
            
        }
    }
	
}
