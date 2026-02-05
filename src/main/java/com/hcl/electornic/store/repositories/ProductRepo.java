package com.hcl.electornic.store.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.hcl.electornic.store.entities.Category;
import com.hcl.electornic.store.entities.Product;

public interface ProductRepo extends JpaRepository<Product, String> {
	
	List<Product> findByProductTitleContaining(String productTitle);
	
	Page<Product>findByCategory(Category category,Pageable pageable);

}
