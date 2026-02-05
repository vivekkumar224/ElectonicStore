package com.hcl.electornic.store.services.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.hcl.electornic.store.dtos.CategoryDto;
import com.hcl.electornic.store.dtos.PageableResponse;
import com.hcl.electornic.store.entities.Category;
import com.hcl.electornic.store.exceptions.ResourceNotFoundException;
import com.hcl.electornic.store.helpers.Helper;
import com.hcl.electornic.store.repositories.CategoryRepo;
import com.hcl.electornic.store.services.CategoryService;
@Service
public class CategoryServiceImpl implements CategoryService {
	
	@Autowired
	private CategoryRepo categoryRepo;
	@Autowired
	private ModelMapper mapper;
	@Value("${category.profile.image.path}")
	private String path;
	

	@Override
	public CategoryDto createCategory(CategoryDto categoryDto) {
		// TODO Auto-generated method stub
		String CategoryId=UUID.randomUUID().toString();
		categoryDto.setCategoryId(CategoryId);
		Category category=dtoToEntity(categoryDto);
		Category savedCategory = categoryRepo.save(category);
		CategoryDto SavedCategoryDto=entityToDto(savedCategory);
		
		return SavedCategoryDto;
	}

	@Override
	public CategoryDto updateCategory(CategoryDto categoryDto, String categoryId) {
		// TODO Auto-generated method stub
		Category category = categoryRepo.findById(categoryId).orElseThrow(()-> new ResourceNotFoundException("category not found with given categoryId"));
		category.setCategoryTitle(categoryDto.getCategoryTitle());
		category.setDescription(categoryDto.getDescription());
		category.setCoverImage(categoryDto.getCoverImage());
		categoryRepo.save(category);
		CategoryDto updatedCategoryDto = entityToDto(category);
		return updatedCategoryDto;
	}

	@Override
	public void deleteCategory(String categoryId) throws IOException {
		// TODO Auto-generated method stub
		Category category = categoryRepo.findById(categoryId).orElseThrow(()-> new ResourceNotFoundException("category not found with given categoryId"));
		String fullpath=path+category.getCoverImage();
		Path path=Paths.get(fullpath);
		Files.delete(path);
		
		categoryRepo.delete(category);


	}

	@Override
	public PageableResponse<CategoryDto> getAllCategory(int pageNumber,int pageSize,String sortBy,String sortDir) {
		// TODO Auto-generated method stub
		Sort sort = (sortDir.equalsIgnoreCase("desc"))?(Sort.by(sortBy).descending()):(Sort.by(sortBy).ascending());
		Pageable pageable=PageRequest.of(pageNumber, pageSize,sort);
		Page<Category> page = categoryRepo.findAll(pageable);
		PageableResponse<CategoryDto> response = Helper.getPageableResponse(page, CategoryDto.class);
		return response;
	}

	@Override
	public CategoryDto getCategoryById(String categoryId) {
		// TODO Auto-generated method stub
		Category category = categoryRepo.findById(categoryId).orElseThrow(()-> new ResourceNotFoundException("category not found with given categoryId"));
        CategoryDto categoryDto = entityToDto(category);
		return categoryDto;
	}
	
	private Category dtoToEntity(CategoryDto categoryDto) {
		// TODO Auto-generated method stub
		
		return mapper.map(categoryDto, Category.class);
	}
	private CategoryDto entityToDto(Category savedCategory) {
		// TODO Auto-generated method stub
		return mapper.map(savedCategory, CategoryDto.class);
	}


}
