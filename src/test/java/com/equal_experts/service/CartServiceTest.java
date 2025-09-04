package com.equal_experts.service;

import com.equal_experts.model.Cart;
import com.equal_experts.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CartServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private CartService cartService;

//    private AutoCloseable closeable;

    @BeforeEach
    void setup() {
        cartService.clearCart();
//        closeable = MockitoAnnotations.openMocks(this);
    }

//    @AfterEach
//    void tearDown() throws Exception {
//        closeable.close();
//    }

    @Test
    void testEmptyCartTotals() {
        Cart cart = cartService.getCart();

        assertEquals(0f, cart.getSubTotal(), "Subtotal should be 0 for empty cart");
        assertEquals(0f, cart.getTax(), "Tax should be 0 for empty cart");
        assertEquals(0f, cart.getTotal(), "Total should be 0 for empty cart");
        assertEquals(0, cart.getItemList().size(), "Cart should have no items");
    }

    @Test
    void testCartScenarioWithCornflakesAndWeetabix() {
        Product cornflakes = new Product("cornflakes", 2.52);
        Product weetabix = new Product("weetabix", 9.98);

        // Mock the API responses
        Mockito.when(restTemplate.getForEntity(
                "https://equalexperts.github.io/backend-take-home-test-data/cornflakes.json",
                Product.class)
        ).thenReturn(ResponseEntity.ok(cornflakes));

        Mockito.when(restTemplate.getForEntity(
                "https://equalexperts.github.io/backend-take-home-test-data/weetabix.json",
                Product.class)
        ).thenReturn(ResponseEntity.ok(weetabix));

        // Add products to cart
        cartService.addProductToCart("cornflakes", 1);
        cartService.addProductToCart("weetabix", 1);

        // Assert 2 items in cart
        assertEquals(2, cartService.getCart().getItemList().size());
    }

    @Test
    void testAddMultipleQuantitiesOfSameProduct() {
        mockProductApiCall("cornflakes", 2.52);

        cartService.addProductToCart("cornflakes", 3);

        Cart cart = cartService.getCart();

        assertEquals(1, cart.getItemList().size(), "Should have 1 cart item");
        assertEquals(3, cart.getItemList().getFirst().getQuantity(), "Should have quantity 3");
        assertEquals(6.0, cart.getSubTotal(), "Subtotal should be 6.0");
    }

    @Test
    void testClearCart() {
        mockProductApiCall("cornflakes", 2.52);
        cartService.addProductToCart("cornflakes", 2);

        cartService.clearCart();
        Cart cart = cartService.getCart();

        assertEquals(0, cart.getItemList().size(), "Cart should be empty after clear");
        assertEquals(0f, cart.getSubTotal(), "Subtotal should be 0 after clear");
    }

    private void mockProductApiCall(String productName, double price) {
        Product mockProduct = new Product();
        mockProduct.setTitle(productName);
        mockProduct.setPrice(price);

        when(restTemplate.getForEntity(anyString(), eq(Product.class)))
                .thenReturn(ResponseEntity.ok(mockProduct));
    }
}
