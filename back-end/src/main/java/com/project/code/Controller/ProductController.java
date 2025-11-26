package com.project.code.Controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Service.ServiceClass;

@RestController
@RequestMapping("/product")
public class ProductController {
// 1. Set Up the Controller Class:
//    - Annotate the class with `@RestController` to designate it as a REST controller for handling HTTP requests.
//    - Map the class to the `/product` URL using `@RequestMapping("/product")`.


// 2. Autowired Dependencies:
//    - Inject the following dependencies via `@Autowired`:
//        - `ProductRepository` for CRUD operations on products.
//        - `ServiceClass` for product validation and business logic.
//        - `InventoryRepository` for managing the inventory linked to products.
	@Autowired
	ProductRepository productRepository;
	@Autowired
	ServiceClass serviceClass;
	@Autowired
	InventoryRepository inventoryRepository;


// 3. Define the `addProduct` Method:
//    - Annotate with `@PostMapping` to handle POST requests for adding a new product.
//    - Accept `Product` object in the request body.
//    - Validate product existence using `validateProduct()` in `ServiceClass`.
//    - Save the valid product using `save()` method of `ProductRepository`.
//    - Catch exceptions (e.g., `DataIntegrityViolationException`) and return appropriate error message.
	@PostMapping("/add")
	public Map<String, String> addProduct(@RequestBody com.project.code.Model.Product product) {
		Map<String, String> response = new HashMap<>();

		// Validate Product
		if (!serviceClass.validateProduct(product)) {
			response.put("message", "Product already exists");
			return response;
		}

		try {
			productRepository.save(product);
			response.put("message", "Product added successfully");
		} catch (Exception e) {
			response.put("message", "Error adding product: " + e.getMessage());
		}

		return response;
	}


// 4. Define the `getProductbyId` Method:
//    - Annotate with `@GetMapping("/product/{id}")` to handle GET requests for retrieving a product by ID.
//    - Accept product ID via `@PathVariable`.
//    - Use `findById(id)` method from `ProductRepository` to fetch the product.
//    - Return the product in a `Map<String, Object>` with key `products`.
	@GetMapping("/product/{id}")
	public Map<String, Object> getProductbyId(@org.springframework.web.bind.annotation.PathVariable Long id) {
		Map<String, Object> response = new HashMap<>();
		java.util.Optional<com.project.code.Model.Product> productOpt = productRepository.findById(id);

		if (productOpt.isPresent()) {
			response.put("products", productOpt.get());
		} else {
			response.put("message", "Product not found");
		}

		return response;
	}


 // 5. Define the `updateProduct` Method:
//    - Annotate with `@PutMapping` to handle PUT requests for updating an existing product.
//    - Accept updated `Product` object in the request body.
//    - Use `save()` method from `ProductRepository` to update the product.
//    - Return a success message with key `message` after updating the product.
	@PutMapping("/update")
	public Map<String, String> updateProduct(@RequestBody Product product) {
		Map<String, String> response = new HashMap<>();

		productRepository.save(product);
		response.put("message", "Product updated successfully");

		return response;
	}


// 6. Define the `filterbyCategoryProduct` Method:
//    - Annotate with `@GetMapping("/category/{name}/{category}")` to handle GET requests for filtering products by `name` and `category`.
//    - Use conditional filtering logic if `name` or `category` is `"null"`.
//    - Fetch products based on category using methods like `findByCategory()` or `findProductBySubNameAndCategory()`.
//    - Return filtered products in a `Map<String, Object>` with key `products`.
	
	@GetMapping("/category/{name}/{category}")
	public Map<String, Object> filterbyCategoryProduct(@PathVariable String name, @PathVariable String category) {
		Map<String, Object> response = new HashMap<>();

		if (name.equals("null")) {
			response.put("products", productRepository.findByCategory(category));
		} else {
			response.put("products", productRepository.findProductBySubNameAndCategory(name, category));
		}

		return response;
	}


 // 7. Define the `listProduct` Method:
//    - Annotate with `@GetMapping` to handle GET requests to fetch all products.
//    - Fetch all products using `findAll()` method from `ProductRepository`.
//    - Return all products in a `Map<String, Object>` with key `products`.
	@GetMapping("/list")
	public Map<String, Object> listProduct() {
		Map<String, Object> response = new HashMap<>();
		response.put("products", productRepository.findAll());
		return response;
	}


// 8. Define the `getProductbyCategoryAndStoreId` Method:
//    - Annotate with `@GetMapping("filter/{category}/{storeid}")` to filter products by `category` and `storeId`.
//    - Use `findProductByCategory()` method from `ProductRepository` to retrieve products.
//    - Return filtered products in a `Map<String, Object>` with key `product`.
	@GetMapping("filter/{category}/{storeid}")
	public Map<String, Object> getProductbyCategoryAndStoreId(@PathVariable String category, @PathVariable Long storeid) {
		Map<String, Object> response = new HashMap<>();
		response.put("product", productRepository.findProductByCategory(storeid, category));
		return response;
	}


// 9. Define the `deleteProduct` Method:
//    - Annotate with `@DeleteMapping("/{id}")` to handle DELETE requests for removing a product by its ID.
//    - Validate product existence using `ValidateProductId()` in `ServiceClass`.
//    - Remove product from `Inventory` first using `deleteByProductId(id)` in `InventoryRepository`.
//    - Remove product from `Product` using `deleteById(id)` in `ProductRepository`.
//    - Return a success message with key `message` indicating product deletion.

	@DeleteMapping("/{id}")
	public Map<String, String> deleteProduct(@PathVariable Long id) {
		Map<String, String> response = new HashMap<>();

		// Validate Product ID
		if (!serviceClass.ValidateProductId(id)) {
			response.put("message", "Product not found");
			return response;
		}

		// Delete Inventory first
		inventoryRepository.deleteByProductId(id);
		// Delete Product
		productRepository.deleteById(id);

		response.put("message", "Product deleted successfully");
		return response;
	}
	
	// 10. Define the `searchProduct` Method:
//    - Annotate with `@GetMapping("/searchProduct/{name}")` to search for products by `name`.
//    - Use `findProductBySubName()` method from `ProductRepository` to search products by name.
//    - Return search results in a `Map<String, Object>` with key `products`.
	
	@GetMapping("/searchProduct/{name}")
	public Map<String, Object> searchProduct(@PathVariable String name) {
		Map<String, Object> response = new HashMap<>();
		response.put("products", productRepository.findProductBySubName(name));
		return response;
	}


  
    
}
