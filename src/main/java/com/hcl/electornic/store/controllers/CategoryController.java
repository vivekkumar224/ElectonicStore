package com.hcl.electornic.store.controllers;

import java.io.IOException;
import java.io.InputStream;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.hcl.electornic.store.dtos.ApiResponseMessage;
import com.hcl.electornic.store.dtos.CategoryDto;
import com.hcl.electornic.store.dtos.ImageResponse;
import com.hcl.electornic.store.dtos.PageableResponse;
import com.hcl.electornic.store.dtos.ProductDto;
import com.hcl.electornic.store.dtos.UserDto;
import com.hcl.electornic.store.services.CategoryService;
import com.hcl.electornic.store.services.FileService;
import com.hcl.electornic.store.services.ProductService;

@RestController
@RequestMapping("/categories")
public class CategoryController {
	
	@Autowired
	private CategoryService categoryService;
	@Autowired
	private ProductService productService;
	@Autowired
	private FileService fileService;
	@Value("${category.profile.image.path}")
	private String path;
	
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping
	public ResponseEntity<CategoryDto> createCatgory(@Valid @RequestBody CategoryDto categoryDto)
	{
		CategoryDto savedCategoryDto = categoryService.createCategory(categoryDto);
		
		return new ResponseEntity<CategoryDto>(savedCategoryDto, HttpStatus.CREATED);
	}
	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping("/{categoryId}")
	public ResponseEntity<CategoryDto> updateCategory(@Valid@PathVariable String categoryId,@RequestBody CategoryDto categoryDto)
	{
		CategoryDto updatedCategoryDto = categoryService.updateCategory(categoryDto, categoryId);
		
		return new ResponseEntity<CategoryDto>(updatedCategoryDto,HttpStatus.OK);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/{categoryId}")
	public ResponseEntity<ApiResponseMessage> deleteCategory(@PathVariable String categoryId) throws IOException
	{
		categoryService.deleteCategory(categoryId);
		ApiResponseMessage responseMessage = ApiResponseMessage.builder().message("catgeory delete successfully").status(HttpStatus.OK).success(true).build();
		return new ResponseEntity<ApiResponseMessage>(responseMessage,HttpStatus.OK);
	}
	@GetMapping
	public ResponseEntity<PageableResponse<CategoryDto>> getAllCategory(
			  @RequestParam(value="pageNumber",defaultValue = "0" ,required = false) int pageNumber,
	          @RequestParam(value="pageSize", defaultValue = "10",required = false)int pageSize,
	          @RequestParam(value="sortBy",defaultValue = "categoryTitle" ,required = false) String sortBy,
	          @RequestParam(value="sortDir", defaultValue = "ASC",required = false)String sortDir
			)
	{
		PageableResponse<CategoryDto> categories = categoryService.getAllCategory(pageNumber, pageSize, sortBy, sortDir);
		
		return new ResponseEntity<PageableResponse<CategoryDto>>(categories,HttpStatus.OK);
		
	}
	@GetMapping("/{categoryId}")
	public ResponseEntity<CategoryDto> getCategory(@PathVariable String categoryId)
	{
		CategoryDto categoryDto = categoryService.getCategoryById(categoryId);
		
		return new ResponseEntity<CategoryDto>(categoryDto,HttpStatus.OK);
	}
	//upload image
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("image/{categoryId}")
	public ResponseEntity<ImageResponse> uploadImage(@PathVariable String categoryId,@RequestParam("categoryImage")MultipartFile categoryImage) throws IOException
	{
		String uploadImage = fileService.uploadImage(categoryImage, path);
		 CategoryDto categoryDto = categoryService.getCategoryById(categoryId);
		 categoryDto.setCoverImage(uploadImage);
		categoryService.updateCategory(categoryDto, categoryId);
		ImageResponse imageResponse=ImageResponse.builder().
				imageName(uploadImage).
				message("image uploaded succesfully").
				success(true).status(HttpStatus.CREATED).build();
		
		return new ResponseEntity<ImageResponse>(imageResponse,HttpStatus.CREATED);
		
	}
	
	//server image
	@GetMapping("/image/{categoryId}")
	public void serveUserImage(@PathVariable String categoryId,HttpServletResponse response) throws IOException
	{
		CategoryDto categoryDto = categoryService.getCategoryById(categoryId);
		InputStream resource = fileService.getResource(path,categoryDto.getCoverImage());
		response.setContentType(MediaType.IMAGE_JPEG_VALUE);
		StreamUtils.copy(resource, response.getOutputStream());
	}
	
	//create product with category
	@PostMapping("/{categoryId}/products")
	public ResponseEntity<ProductDto> createProductwithCategory(@PathVariable String categoryId,@RequestBody ProductDto productDto)
	{
		ProductDto productWithCategory = productService.createProductWithCategory(productDto, categoryId);
		
		return new ResponseEntity<ProductDto>(productWithCategory,HttpStatus.CREATED);
	}
	
	//update Category of product
	@PutMapping("{categoryId}/products/{productId}")
	public ResponseEntity<ProductDto> updatePCategoryOfProduct(@PathVariable String categoryId,@PathVariable String productId)
	{
		ProductDto updateCategory = productService.updateCategory(productId, categoryId);
		return new ResponseEntity<ProductDto>(updateCategory,HttpStatus.OK);
	}
	
	//get product by catgory
	@GetMapping("/{categoryId}/products")
	public ResponseEntity<PageableResponse<ProductDto>> getProductByCategory (@PathVariable String categoryId,
			@RequestParam(value="pageNumber",defaultValue = "0" ,required = false) int pageNumber,
	          @RequestParam(value="pageSize", defaultValue = "10",required = false)int pageSize,
	          @RequestParam(value="sortBy",defaultValue = "productTitle" ,required = false) String sortBy,
	          @RequestParam(value="sortDir", defaultValue = "ASC",required = false)String sortDir
			
			)
	{
		PageableResponse<ProductDto> products = productService.getAllProductByCategory(categoryId,pageNumber,pageSize,sortBy,sortDir);
		return new ResponseEntity<PageableResponse<ProductDto>>(products,HttpStatus.OK);
	}

}
