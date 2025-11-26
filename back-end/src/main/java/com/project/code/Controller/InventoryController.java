package com.project.code.Controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.code.Model.CombinedRequest;
import com.project.code.Model.Inventory;
import com.project.code.Model.Store;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Service.ServiceClass;

@RestController
@RequestMapping("/inventory")
public class InventoryController {
// 1. Set Up the Controller Class:
//    - Annotate the class with `@RestController` to indicate that this is a REST controller, which handles HTTP requests and responses.
//    - Use `@RequestMapping("/inventory")` to set the base URL path for all methods in this controller. All endpoints related to inventory will be prefixed with `/inventory`.
	


// 2. Autowired Dependencies:
//    - Autowire necessary repositories and services:
//      - `ProductRepository` will be used to interact with product data (i.e., finding, updating products).
//      - `InventoryRepository` will handle CRUD operations related to the inventory.
//      - `ServiceClass` will help with the validation logic (e.g., validating product IDs and inventory data).
	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private InventoryRepository inventoryRepository;

	@Autowired
	private ServiceClass serviceClass;


// 3. Define the `updateInventory` Method:
//    - This method handles HTTP PUT requests to update inventory for a product.
//    - It takes a `CombinedRequest` (containing `Product` and `Inventory`) in the request body.
//    - The product ID is validated, and if valid, the inventory is updated in the database.
//    - If the inventory exists, update it and return a success message. If not, return a message indicating no data available.
	
	@PutMapping("/update")
	public Map<String, String> updateInventory(@RequestBody CombinedRequest combinedRequest) {
		Map<String, String> response = new HashMap<>();
		Long productId = combinedRequest.getProduct().getId();

		// Validate Product ID
		if (!serviceClass.ValidateProductId(productId)) {
			response.put("message", "No data available");
			return response;
		}

		// Update Inventory
		Inventory inventory = combinedRequest.getInventory();
		Optional<Inventory> existingInventoryOpt = inventoryRepository.findById(productId);

		if (existingInventoryOpt.isPresent()) {
			Inventory existingInventory = existingInventoryOpt.get();
			existingInventory.setStockLevel(existingInventory.getStockLevel() + inventory.getStockLevel());
			inventoryRepository.save(existingInventory);
			response.put("message", "Inventory updated successfully");
		} else {
			response.put("message", "No inventory data available for the given product");
		}

		return response;
	}


// 4. Define the `saveInventory` Method:
//    - This method handles HTTP POST requests to save a new inventory entry.
//    - It accepts an `Inventory` object in the request body.
//    - It first validates whether the inventory already exists. If it exists, it returns a message stating so. If it doesn’t exist, it saves the inventory and returns a success message.
	@PostMapping("/save")
	public Map<String, String> saveInventory(@RequestBody Inventory inventory) {
		Map<String, String> response = new HashMap<>();

		// Validate Inventory
		if (!serviceClass.validateInventory(inventory)) {
			response.put("message", "Inventory already exists");
			return response;
		}

		// Save Inventory
		inventoryRepository.save(inventory);
		response.put("message", "data saved successfully");
		return response;
	}


// 5. Define the `getAllProducts` Method:
//    - This method handles HTTP GET requests to retrieve products for a specific store.
//    - It uses the `storeId` as a path variable and fetches the list of products from the database for the given store.
//    - The products are returned in a `Map` with the key `"products"`.
	 @GetMapping("/{storeid}")
	public Map<String, Object> getAllProducts(Long storeId) {
		Map<String, Object> response = new HashMap<>();
		response.put("products", productRepository.findProductsByStoreId(storeId));
		return response;
	}
	
	


// 6. Define the `getProductName` Method:
//    - This method handles HTTP GET requests to filter products by category and name.
//    - If either the category or name is `"null"`, adjust the filtering logic accordingly.
//    - Return the filtered products in the response with the key `"product"`.
	@GetMapping("filter/{category}/{name}/{storeid}")
	public Map<String, Object> getProductName(@PathVariable String category, @PathVariable String name, @PathVariable Long storeId) {
		Map<String, Object> response = new HashMap<>();
		
		if (category.equals("null")) {
			response.put("product", productRepository.findByNameLike(storeId, name));
		} else if (name.equals("null")) {
			response.put("product", productRepository.findByCategory(category));
		} else {
			response.put("product", productRepository.findByCategoryAndStoreId(storeId, category));
		}
		return response;
	}


// 7. Define the `searchProduct` Method:
//    - This method handles HTTP GET requests to search for products by name within a specific store.
//    - It uses `name` and `storeId` as parameters and searches for products that match the `name` in the specified store.
//    - The search results are returned in the response with the key `"product"`.
	@GetMapping("/search/{name}/{storeid}")
	public Map<String, Object> searchProduct(@PathVariable String name, @PathVariable Long storeId) {
		Map<String, Object> response = new HashMap<>();
		response.put("product", productRepository.findByNameLike(storeId, name));
		return response;
	}


// 8. Define the `removeProduct` Method:
//    - This method handles HTTP DELETE requests to delete a product by its ID.
//    - It first validates if the product exists. If it does, it deletes the product from the `ProductRepository` and also removes the related inventory entry from the `InventoryRepository`.
//    - Returns a success message with the key `"message"` indicating successful deletion.
	@DeleteMapping("/{id}")
	public Map<String, String> removeProduct(@PathVariable Long id) {
		Map<String, String> response = new HashMap<>();

		// Validate Product ID
		if (!serviceClass.ValidateProductId(id)) {
			response.put("message", "Product not found");
			return response;
		}

		// Delete Product and Inventory
		productRepository.deleteById(id);
		inventoryRepository.deleteById(id);
		response.put("message", "Product and related inventory deleted successfully");
		return response;
	}



// 9. Define the `validateQuantity` Method:
//    - This method handles HTTP GET requests to validate if a specified quantity of a product is available in stock for a given store.
//    - It checks the inventory for the product in the specified store and compares it to the requested quantity.
//    - If sufficient stock is available, return `true`; otherwise, return `false`.
	@GetMapping("validate/{quantity}/{storeId}/{productId}")
	public boolean validateQuantity(@PathVariable int quantity, @PathVariable Long storeId, @PathVariable Long productId) {
		Inventory inventory = inventoryRepository.findByProductIdandStoreId(productId, storeId);
		if (inventory != null && inventory.getStockLevel() >= quantity) {
			return true;
		}
		return false;
	}
	
	

}
