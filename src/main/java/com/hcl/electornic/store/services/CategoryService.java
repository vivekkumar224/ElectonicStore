package com.hcl.electornic.store.services;

import java.io.IOException;

import com.hcl.electornic.store.dtos.CategoryDto;
import com.hcl.electornic.store.dtos.PageableResponse;

public interface CategoryService {
	
	
	//create
	
	 CategoryDto createCategory(CategoryDto categoryDto);
	
	//update
	 
	 CategoryDto updateCategory(CategoryDto categoryDto,String categoryId);
	
	//delete
	 
	 void deleteCategory(String categoryId) throws IOException;
	
	//get all category
	 PageableResponse<CategoryDto> getAllCategory(int pageNumber,int pageSize,String sortBy,String sortDir);
	 
	
	//get category by id
	 
	 CategoryDto getCategoryById(String CategoryId);

}
