package com.equal_experts.service;

import com.equal_experts.model.Cart;
import com.equal_experts.model.CartItem;
import com.equal_experts.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class CartService {

    private final RestTemplate restTemplate;
    private final Cart cart = new Cart();

    public void addProductToCart(String productName, int quantity) {
        Product product = fetchProductPrice(productName);

        // Add to cart
        CartItem item = new CartItem();
        item.setTitle(product.getTitle());
        item.setQuantity(quantity);
        item.setPrice(product.getPrice());

        cart.getItemList().add(item);
        cart.calculateTotals();

    }

    public Cart getCart() {
        cart.calculateTotals();
        return cart;
    }

    public void clearCart() {
        cart.getItemList().clear();
        cart.recalculateTotals();
    }

    private Product fetchProductPrice(String productName) {
        try {
            String fullUrl = "https://equalexperts.github.io/backend-take-home-test-data/"
                    + productName.toLowerCase() + ".json";

            ResponseEntity<Product> response = restTemplate.getForEntity(fullUrl, Product.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            } else {
                throw new RuntimeException("Failed to fetch product: " + productName +
                        ", Status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("Error fetching product: " + productName, e);
        }
    }
}
