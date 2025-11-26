package com.project.code.Repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.code.Model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
// 1. Add the repository interface:
//    - Extend JpaRepository<Product, Long> to inherit basic CRUD functionality.
//    - This allows the repository to perform operations like save, delete, update, and find without having to implement these methods manually.
	
// Example: public interface ProductRepository extends JpaRepository<Product, Long> {}

// 2. Add custom query methods:
//    - **findAll**:
//      - This method will retrieve all products.
//      - Return type: List<Product>
	public List<Product> findAll();

// Example: public List<Product> findAll();

//    - **findByCategory**:
//      - This method will retrieve products by their category.
//      - Return type: List<Product>
//      - Parameter: String category
	public List<Product> findByCategory(String category);

// Example: public List<Product> findByCategory(String category);

//    - **findByPriceBetween**:
//      - This method will retrieve products within a price range.
//      - Return type: List<Product>
//      - Parameters: Double minPrice, Double maxPrice
	public List<Product> findByPriceBetween(Double minPrice, Double maxPrice);

// Example: public List<Product> findByPriceBetween(Double minPrice, Double maxPrice);

//    - **findBySku**:
//      - This method will retrieve a product by its SKU.
//      - Return type: Product
//      - Parameter: String sku
	public Product findBySku(String sku);

// Example: public Product findBySku(String sku);

//    - **findByName**:
//      - This method will retrieve a product by its name.
//      - Return type: Product
//      - Parameter: String name
	public Product findByName(String name);
	
// Example: public Product findByName(String name);

//    - **findByNameLike**:
//      - This method will retrieve products by a name pattern for a specific 		store.
//      - Return type: List<Product>
//      - Parameters: Long storeId, String pname
//      - Use @Query annotation to write a custom query.
//	@Query("SELECT p FROM Product p JOIN Inventory i ON p.id = i.product.id WHERE i.store.id = :storeId AND p.name LIKE %:pname%")
	@Query("SELECT i.product FROM Inventory i WHERE i.store.id = :storeId AND i.product.category = :category")
	public List<Product> findByNameLike(@Param("storeId") Long storeId, @Param("pname") String pname);
	
//	findByNameAndCategory
//	@Query("SELECT i.product FROM Inventory i WHERE i.store.id = :storeId AND LOWER(i.product.name) LIKE LOWER(CONCAT('%', :pname, '%')) AND i.product.category = :category")
	@Query("SELECT i.product FROM Inventory i WHERE i.store.id = :storeId AND LOWER(i.product.name) LIKE LOWER(CONCAT('%', :pname, '%')) AND i.product.category = :category")
	public List<Product> findByNameAndCategory(@Param("storeId") Long storeId,@Param("pname") String pname, @Param("category") String category);
	
	
//	method to find products by category for a specific store
	@Query("SELECT i.product FROM Inventory i WHERE i.store.id = :storeId AND i.product.category = :category")
	public List<Product> findByCategoryAndStoreId(@Param("storeId") Long storeId, @Param ("category") String category);

//	findProductBySubName: Find products by a name pattern (ignoring case).
	@Query("SELECT i FROM Product i WHERE LOWER(i.name) LIKE LOWER(CONCAT('%', :pname, '%'))")
	public List<Product> findProductBySubName(@Param("pname") String pname);
	
//	findProductsByStoreId: Find all products for a specific store.
	@Query("SELECT i.product FROM Inventory i WHERE i.store.id = :storeId")
	public List<Product> findProductsByStoreId(@Param("storeId") Long storeId);
	
//	findProductByCategory: Find products by category for a specific store.
	@Query("SELECT i.product FROM Inventory i WHERE i.product.category = :category and i.store.id = :storeId")
	public List<Product> findProductByCategory(@Param("storeId") Long storeId, @Param("category") String category);
	
//	findProductBySubNameAndCategory: Find products by a name pattern and category.
	@Query("SELECT i.product FROM Inventory i WHERE LOWER(i.product.name) LIKE LOWER(CONCAT('%', :pname, '%')) AND i.product.category = :category AND i.store.id = :storeId")
	public List<Product> findProductBySubNameAndCategory(@Param("pname") String pname, @Param("category") String category);

}
