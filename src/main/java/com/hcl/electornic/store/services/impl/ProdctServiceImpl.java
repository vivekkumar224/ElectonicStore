package com.hcl.electornic.store.services.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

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
import com.hcl.electornic.store.dtos.ProductDto;
import com.hcl.electornic.store.entities.Category;
import com.hcl.electornic.store.entities.Product;
import com.hcl.electornic.store.exceptions.ResourceNotFoundException;
import com.hcl.electornic.store.helpers.Helper;
import com.hcl.electornic.store.repositories.CategoryRepo;
import com.hcl.electornic.store.repositories.ProductRepo;
import com.hcl.electornic.store.services.ProductService;

@Service
public class ProdctServiceImpl implements ProductService {
	@Autowired
	private ProductRepo productRepo;
	@Autowired
    private CategoryRepo categoryRepo;
	@Autowired
	private ModelMapper mapper;
	@Value("${product.profile.image.path}")
	private String path;

	@Override
	public ProductDto createProduct(ProductDto productDto) {
		// TODO Auto-generated method stub
		String productId = UUID.randomUUID().toString();
		productDto.setProductId(productId);
		productDto.setAddedDat(new Date());
		Product product = mapper.map(productDto, Product.class);
		Product savedProduct = productRepo.save(product);
		return mapper.map(savedProduct, ProductDto.class);
	}

	@Override
	public ProductDto updateProduct(ProductDto productDto, String productId) {
		// TODO Auto-generated method stub
		Product product = productRepo.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("product not found with given id"));
		product.setPrice(productDto.getPrice());
		product.setDiscountedPrice(productDto.getDiscountedPrice());
		product.setQuantity(productDto.getQuantity());
		product.setDescription(productDto.getDescription());
		product.setStock(productDto.isStock());
		product.setLive(productDto.isLive());
		product.setProductImage(productDto.getProductImage());
		Product updatedProduct = productRepo.save(product);
		return mapper.map(updatedProduct, ProductDto.class);
	}

	@Override
	public void DeleteProduct(String productId) throws IOException {
		// TODO Auto-generated method stub
		Product product = productRepo.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("product not found with given id"));
		String fullpath = path + product.getProductImage();
		Path path = Paths.get(fullpath);
		Files.delete(path);

		productRepo.delete(product);

	}

	@Override
	public ProductDto getProdcutById(String productId) {
		// TODO Auto-generated method stub
		Product product = productRepo.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("product not found with given id"));

		return mapper.map(product, ProductDto.class);
	}

	@Override
	public PageableResponse<ProductDto> getAllProducts(int pageNumber, int pageSize, String sortBy, String sortDir) {
		// TODO Auto-generated method stub
		Sort sort = (sortDir.equalsIgnoreCase("desc")) ? (Sort.by(sortBy).descending()) : (Sort.by(sortBy).ascending());
		Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
		Page<Product> page = productRepo.findAll(pageable);
		PageableResponse<ProductDto> response = Helper.getPageableResponse(page, ProductDto.class);
		return response;

	}

	@Override
	public List<ProductDto> searchProductByTitle(String keyword) {
		// TODO Auto-generated method stub
		List<Product> products = productRepo.findByProductTitleContaining(keyword);

		List<ProductDto> productDtos = products.stream().map(product -> mapper.map(product, ProductDto.class))
				.collect(Collectors.toList());
		return productDtos;
	}

	@Override
	public ProductDto createProductWithCategory(ProductDto productDto, String categoryId) {
		// TODO Auto-generated method stub
		Category category = categoryRepo.findById(categoryId).orElseThrow(()-> new ResourceNotFoundException("category not found with given categoryId"));
		String productId = UUID.randomUUID().toString();
		productDto.setProductId(productId);
		productDto.setAddedDat(new Date());
		Product product = mapper.map(productDto, Product.class);
		product.setCategory(category);
		Product savedProduct = productRepo.save(product);
		return mapper.map(savedProduct, ProductDto.class);
		
	
	}

	@Override
	public ProductDto updateCategory(String productId, String categoryId) {
		// TODO Auto-generated method stub
		Product product = productRepo.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("product not found with given id"));
		Category category = categoryRepo.findById(categoryId).orElseThrow(()-> new ResourceNotFoundException("category not found with given categoryId"));
        product.setCategory(category);
        Product saveProduct = productRepo.save(product);
        
		return mapper.map(saveProduct, ProductDto.class);
	}

	@Override
	public PageableResponse<ProductDto> getAllProductByCategory(String categoryId,int pageNumber, int pageSize, String sortBy, String sortDir) {
		// TODO Auto-generated method stub
		Category category = categoryRepo.findById(categoryId).orElseThrow(()-> new ResourceNotFoundException("category not found with given categoryId"));
		Sort sort = (sortDir.equalsIgnoreCase("desc")) ? (Sort.by(sortBy).descending()) : (Sort.by(sortBy).ascending());
		Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
		Page<Product> page = productRepo.findByCategory(category,pageable);
        PageableResponse<ProductDto> response = Helper.getPageableResponse(page, ProductDto.class);
		
		return response;
	}

}
