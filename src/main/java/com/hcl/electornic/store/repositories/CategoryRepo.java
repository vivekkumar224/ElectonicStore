package com.hcl.electornic.store.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcl.electornic.store.entities.Category;

public interface CategoryRepo extends JpaRepository<Category, String> {

}
