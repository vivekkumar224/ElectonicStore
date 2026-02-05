package com.hcl.electornic.store.dtos;


import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import lombok.Data;

@Data
public class CategoryDto {
	
	private String categoryId;
	@NotBlank
	
	@Size(min = 4,max=20,message = "title must be of  minimum 4 characters!")
	private String categoryTitle;
	@NotBlank
	private String description;
	@NotBlank
	private String coverImage;

}
