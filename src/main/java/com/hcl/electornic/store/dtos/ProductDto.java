package com.hcl.electornic.store.dtos;

import java.util.Date;

import javax.validation.constraints.NotBlank;

import com.hcl.electornic.store.entities.Category;

import lombok.Data;
@Data
public class ProductDto {
	
	private String productId;
	@NotBlank
	private String productTitle;
	@NotBlank
	private String description;
	private Integer price;
	private Integer discountedPrice;
	private Integer quantity;
	private Date addedDat;
	private boolean live;
	private boolean stock;
	private String productImage;
	private CategoryDto category;

}
