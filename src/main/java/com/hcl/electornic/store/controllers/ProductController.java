package com.hcl.electornic.store.controllers;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import com.hcl.electornic.store.services.FileService;
import com.hcl.electornic.store.services.ProductService;
import com.hcl.electornic.store.services.impl.FileServiceImpl;

@RestController
@RequestMapping("/products")
public class ProductController {
	@Autowired
	private ProductService productService;
	@Autowired
	private FileService fileService;
	@Value("${product.profile.image.path}")
	private String path;
	private Logger logger = LoggerFactory.getLogger(ProductController.class);

	// create
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping
	public ResponseEntity<ProductDto> createProduct(@RequestBody ProductDto productDto) {
		ProductDto productDto2 = productService.createProduct(productDto);

		return new ResponseEntity<ProductDto>(productDto2, HttpStatus.CREATED);
	}

	// update
	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping("/{productId}")
	public ResponseEntity<ProductDto> updateProduct(@PathVariable String productId,
			@RequestBody ProductDto productDto) {
		ProductDto updateProductDto = productService.updateProduct(productDto, productId);

		return new ResponseEntity<ProductDto>(updateProductDto, HttpStatus.OK);
	}
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/{productId}")
	public ResponseEntity<ApiResponseMessage> deleteProduct(@PathVariable String productId) throws IOException {
		productService.DeleteProduct(productId);
		ApiResponseMessage responseMessage = ApiResponseMessage.builder().message("product deleted succesfully")
				.success(true).status(HttpStatus.OK).build();

		return new ResponseEntity<ApiResponseMessage>(responseMessage, HttpStatus.OK);
	}

	@GetMapping("/{productId}")
	public ResponseEntity<ProductDto> getSingleUser(@PathVariable String productId) {
		ProductDto productDto = productService.getProdcutById(productId);

		return new ResponseEntity<ProductDto>(productDto, HttpStatus.OK);
	}

	@GetMapping
	public ResponseEntity<PageableResponse<ProductDto>> getAllProducts(
			@RequestParam(value = "pageNumber", defaultValue = "0", required = false) int pageNumber,
			@RequestParam(value = "pageSize", defaultValue = "10", required = false) int pageSize,
			@RequestParam(value = "sortBy", defaultValue = "productTitle", required = false) String sortBy,
			@RequestParam(value = "sortDir", defaultValue = "ASC", required = false) String sortDir

	) {
		PageableResponse<ProductDto> products = productService.getAllProducts(pageNumber, pageSize, sortBy, sortDir);

		return new ResponseEntity<PageableResponse<ProductDto>>(products, HttpStatus.OK);
	}

	@GetMapping("/search/{keywords}")
	public ResponseEntity<List<ProductDto>> searchByName(@PathVariable String keywords) {
		List<ProductDto> products = productService.searchProductByTitle(keywords);
		return new ResponseEntity<List<ProductDto>>(products, HttpStatus.OK);

	}

	// upload image
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("image/{productId}")
	public ResponseEntity<ImageResponse> uploadImage(@PathVariable String productId,
			@RequestParam("productImage") MultipartFile productImage) throws IOException {
		String uploadImage = fileService.uploadImage(productImage, path);
		logger.info(uploadImage);
		ProductDto productDto = productService.getProdcutById(productId);
		
		productDto.setProductImage(uploadImage);
		logger.info(productDto.getProductTitle());
		logger.info(productDto.getProductImage());

		productService.updateProduct(productDto, productId);
		ImageResponse imageResponse = ImageResponse.builder().imageName(uploadImage)
				.message("image uploaded succesfully").success(true).status(HttpStatus.CREATED).build();

		return new ResponseEntity<ImageResponse>(imageResponse, HttpStatus.CREATED);

	}

	// server image
	@GetMapping("/image/{productId}")
	public void serveUserImage(@PathVariable String productId, HttpServletResponse response) throws IOException {
		ProductDto productDto = productService.getProdcutById(productId);
		InputStream resource = fileService.getResource(path, productDto.getProductImage());
		response.setContentType(MediaType.IMAGE_JPEG_VALUE);
		StreamUtils.copy(resource, response.getOutputStream());
	}

}
