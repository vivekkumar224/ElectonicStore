package com.hcl.electornic.store.services;

import java.io.IOException;
import java.util.List;

import com.hcl.electornic.store.dtos.PageableResponse;
import com.hcl.electornic.store.dtos.ProductDto;

public interface ProductService {
	
	//create
	ProductDto createProduct(ProductDto productDto);
	
	//update 
	ProductDto updateProduct(ProductDto productDto , String productId);
	
	// delete
	
	void DeleteProduct(String productId) throws IOException;
	
	// get product by id
	
	ProductDto getProdcutById(String productId);
	
	//getAll Prodcuct
	
	PageableResponse<ProductDto> getAllProducts(int pageNumber,int pageSize,String sortBy,String sortDir);
	
	List<ProductDto> searchProductByTitle(String keyword);
	
	//create product with category
	ProductDto createProductWithCategory(ProductDto productDto,String categoryId);
	
	
	//update category of product
	ProductDto updateCategory(String productId,String categoryId);
	PageableResponse<ProductDto> getAllProductByCategory(String categoryId, int pageNumber, int pageSize, String sortBy, String sortDir);

}
