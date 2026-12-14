package com.ecommerce.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.ecommerce.dto.CategoryResponseDto;
import com.ecommerce.dto.PageResponseDto;
import com.ecommerce.dto.ProductRequestDto;
import com.ecommerce.dto.ProductResponseDto;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;

@Service
public class ProductService {
	
	@Autowired
	private ProductRepository productRepository;
	
	@Autowired
	private CategoryRepository categoryRepository;
	
	public ProductResponseDto mapToResponseDto(Product product) {
		ProductResponseDto dto = new ProductResponseDto();
		dto.setProductId(product.getProductId());
		dto.setName(product.getName());
		dto.setDescription(product.getDescription());
		dto.setPrice(product.getPrice());
		dto.setStockQuantity(product.getStockQuantity());
		dto.setBrand(product.getBrand());
		dto.setSize(product.getSize());
		dto.setColor(product.getColor());
		dto.setImageUrl(product.getImageUrl());
		
		if (product.getCategory() != null) {
			CategoryResponseDto crd = new CategoryResponseDto();
			crd.setCategoryId(product.getCategory().getCategoryId());
			crd.setCategoryName(product.getCategory().getCategoryName());
			crd.setDescription(product.getCategory().getDescription());
			dto.setCategory(crd);
		}
		return dto;
	}
	
	@CacheEvict(value = "products", allEntries = true)
	public ProductResponseDto addProduct(ProductRequestDto dto) {
		Category category = categoryRepository.findById(dto.getCategoryId())
				.orElseThrow(() -> new ResourceNotFoundException("Category not found with ID = " + dto.getCategoryId()));
		Product product = new Product();
		product.setName(dto.getName());
		product.setDescription(dto.getDescription());
		product.setPrice(dto.getPrice());
		product.setStockQuantity(dto.getStockQuantity());
		product.setBrand(dto.getBrand());
		product.setSize(dto.getSize());
		product.setColor(dto.getColor());
		product.setImageUrl(dto.getImageUrl());
		product.setCategory(category);
		
		Product savedProduct = productRepository.save(product);
		return mapToResponseDto(savedProduct);
	}
	
	@Cacheable(value = "products", key = "#productId")
	public ProductResponseDto getProductById(int productId) {
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with ID = " + productId));
		return mapToResponseDto(product);
	}
	
	@Cacheable(value = "products", key = "'all'")
	public List<ProductResponseDto> getAllProducts() {
		List<Product> products = productRepository.findAll();
		List<ProductResponseDto> dtos = new ArrayList<>();
		for (Product product : products) {
			dtos.add(mapToResponseDto(product));
		}
		return dtos;
	}

	public PageResponseDto<ProductResponseDto> getAllProductsPaginated(int pageNo, int pageSize, String sortBy, String sortDir) {
		Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name())
				? Sort.by(sortBy).ascending()
				: Sort.by(sortBy).descending();
		Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
		Page<Product> productPage = productRepository.findAll(pageable);
		
		List<ProductResponseDto> content = productPage.getContent().stream()
				.map(this::mapToResponseDto)
				.collect(Collectors.toList());
				
		return new PageResponseDto<>(
				content,
				productPage.getNumber(),
				productPage.getSize(),
				productPage.getTotalElements(),
				productPage.getTotalPages(),
				productPage.isLast()
		);
	}
	
	@Cacheable(value = "products", key = "'cat_' + #categoryId")
	public List<ProductResponseDto> findProductsByCategory(int categoryId) {
		if (!categoryRepository.existsById(categoryId)) {
			throw new ResourceNotFoundException("Products not found with category ID = " + categoryId);
		}
		
		List<Product> products = productRepository.findByCategoryCategoryId(categoryId);
		List<ProductResponseDto> dtos = new ArrayList<>();
		for (Product product : products) {
			dtos.add(mapToResponseDto(product));
		}
		return dtos;
	}
	
	public List<ProductResponseDto> searchProducts(String keyword) {
		String trimmed = keyword != null ? keyword.trim() : "";
		if (trimmed.isEmpty()) {
			return getAllProducts();
		}

		List<Product> products = productRepository.searchByKeyword(trimmed);

		// Handle plural searches like "T-shirts" or "Shirts" when product names use singular forms
		if (products.isEmpty() && trimmed.toLowerCase().endsWith("s") && trimmed.length() > 3) {
			String singular = trimmed.substring(0, trimmed.length() - 1);
			products = productRepository.searchByKeyword(singular);
		}

		// Handle multi-word queries (e.g. "Zara shirt") by matching all tokens across name/description/category
		if (products.isEmpty() && trimmed.contains(" ")) {
			String[] tokens = trimmed.toLowerCase().split("\\s+");
			List<Product> all = productRepository.findAll();
			products = all.stream().filter(p -> {
				String hay = ((p.getName() != null ? p.getName() : "") + " "
						+ (p.getDescription() != null ? p.getDescription() : "") + " "
						+ (p.getCategory() != null && p.getCategory().getCategoryName() != null ? p.getCategory().getCategoryName() : ""))
						.toLowerCase();
				for (String token : tokens) {
					String t = token.endsWith("s") && token.length() > 3 ? token.substring(0, token.length() - 1) : token;
					if (!hay.contains(token) && !hay.contains(t)) {
						return false;
					}
				}
				return true;
			}).collect(Collectors.toList());
		}

		List<ProductResponseDto> dtos = new ArrayList<>();
		for (Product product : products) {
			dtos.add(mapToResponseDto(product));
		}
		return dtos;
	}
	
	@CacheEvict(value = "products", allEntries = true)
	public ProductResponseDto updateProduct(int productId, ProductRequestDto dto) {
		Product existingProduct = productRepository.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with ID = " + productId));
		Category category = categoryRepository.findById(dto.getCategoryId())
				.orElseThrow(() -> new ResourceNotFoundException("Category not found with ID = " + dto.getCategoryId()));
		
		existingProduct.setName(dto.getName());
		existingProduct.setDescription(dto.getDescription());
		existingProduct.setPrice(dto.getPrice());
		existingProduct.setStockQuantity(dto.getStockQuantity());
		existingProduct.setBrand(dto.getBrand());
		existingProduct.setSize(dto.getSize());
		existingProduct.setColor(dto.getColor());
		existingProduct.setImageUrl(dto.getImageUrl());
		existingProduct.setCategory(category);
		
		Product updatedProduct = productRepository.save(existingProduct);
		return mapToResponseDto(updatedProduct);
	}
	
	@CacheEvict(value = "products", allEntries = true)
	public void deleteProduct(int productId) {
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with ID = " + productId));
		productRepository.delete(product);
	}
}
