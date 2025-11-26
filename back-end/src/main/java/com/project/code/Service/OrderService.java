package com.project.code.Service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.project.code.Model.Customer;
import com.project.code.Model.Inventory;
import com.project.code.Model.OrderDetails;
import com.project.code.Model.OrderItem;
import com.project.code.Model.PlaceOrderRequestDTO;
import com.project.code.Model.Store;
import com.project.code.Repo.CustomerRepository;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.OrderDetailsRepository;
import com.project.code.Repo.OrderItemRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Repo.*;
import com.project.code.Model.PlaceOrderRequestDTO;

@Service
public class OrderService {
	
	@Autowired
	 private ProductRepository productRepository;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private StoreRepository storeRepository;

	@Autowired
	private InventoryRepository inventoryRepository;

	@Autowired
	private OrderDetailsRepository orderDetailsRepository;

	@Autowired
	private OrderItemRepository orderItemRepository;
	
// 1. **saveOrder Method**:
//    - Processes a customer's order, including saving the order details and associated items.
//    - Parameters: `PlaceOrderRequestDTO placeOrderRequest` (Request data for placing an order)
//    - Return Type: `void` (This method doesn't return anything, it just processes the order)
	
	public void saveOrder(PlaceOrderRequestDTO placeOrderRequest) {
		Customer customer = customerRepository.findByEmail(placeOrderRequest.getCustomerEmail());
		if (customer == null) {
			customer = new Customer();
			customer.setName(placeOrderRequest.getCustomerName());
			customer.setEmail(placeOrderRequest.getCustomerEmail());
			customer = customerRepository.save(customer);
		}else {
			// Use existing customer
			

// 2. **Retrieve or Create the Customer**:
//    - Check if the customer exists by their email using `findByEmail`.
//    - If the customer exists, use the existing customer; otherwise, create and save a new customer using `customerRepository.save()`.

// 3. **Retrieve the Store**:
//    - Fetch the store by ID from `storeRepository`.
//    - If the store doesn't exist, throw an exception. Use `storeRepository.findById()`.

// 4. **Create OrderDetails**:
//    - Create a new `OrderDetails` object and set customer, store, total price, and the current timestamp.
//    - Set the order date using `java.time.LocalDateTime.now()` and save the order with `orderDetailsRepository.save()`.
			Store store = storeRepository.findById(placeOrderRequest.getStoreId())
					.orElseThrow(() -> new RuntimeException("Store not found with ID: " + placeOrderRequest.getStoreId()));
			
			OrderDetails orderDetails = new OrderDetails();
			orderDetails.setCustomer(customer);
			orderDetails.setStore(store);
			orderDetails.setTotalPrice(placeOrderRequest.getTotalPrice());
			orderDetailsRepository.save(orderDetails);

// 5. **Create and Save OrderItems**:
//    - For each product purchased, find the corresponding inventory, update stock levels, and save the changes using `inventoryRepository.save()`.
//    - Create and save `OrderItem` for each product and associate it with the `OrderDetails` using `orderItemRepository.save()`.
			placeOrderRequest.getPurchaseProduct().forEach(purchaseProductDTO -> {
				Inventory inventory = inventoryRepository.findByProductIdandStoreId(purchaseProductDTO.getProductId(), placeOrderRequest.getStoreId());

				
				// Update inventory stock
				int updatedStock = inventory.getStockLevel() - purchaseProductDTO.getQuantity();
				if (updatedStock < 0) {
					throw new RuntimeException("Insufficient stock for Product ID: " + purchaseProductDTO.getProductId());
				}
				inventory.setStockLevel(updatedStock);
				inventoryRepository.save(inventory);
				
				// Create and save OrderItem
				OrderItem orderItem = new com.project.code.Model.OrderItem();
				orderItem.setOrder(orderDetails);
				orderItem.setProduct(productRepository.findById(purchaseProductDTO.getProductId())
						.orElseThrow(() -> new RuntimeException("Product not found with ID: " + purchaseProductDTO.getProductId())));
				orderItem.setQuantity(purchaseProductDTO.getQuantity());
				orderItemRepository.save(orderItem);
			});
			
		}
	}
	
	public Map<String, String> placeOrder(PlaceOrderRequestDTO placeOrderRequestDTO) {
		saveOrder(placeOrderRequestDTO);
		return Map.of("message", "Order placed successfully");
	}
   
}
