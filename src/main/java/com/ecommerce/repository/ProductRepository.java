package com.ecommerce.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.ecommerce.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {
	
	List<Product> findByCategoryCategoryId(int categoryId);
	List<Product> findByNameContainingIgnoreCase(String keyword);

	@Query("SELECT p FROM Product p LEFT JOIN p.category c " +
	       "WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
	       "OR LOWER(COALESCE(p.description, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
	       "OR LOWER(COALESCE(c.categoryName, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))")
	List<Product> searchByKeyword(@Param("keyword") String keyword);
}
