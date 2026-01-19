package com.example.ecommerce.service;

import com.example.ecommerce.dto.AddToCartRequest;
import com.example.ecommerce.dto.CartItemResponse;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    public CartItem addToCart(AddToCartRequest request) {
        // check if product exists
        Product product = productRepository.findById(request.getProductId()).orElse(null);

        if (product == null) {
            throw new RuntimeException("Product not found");
        }

        // validate stock
        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Not enough stock available");
        }

        // check if item already in cart
        Optional<CartItem> existingItem = cartRepository.findByUserIdAndProductId(
            request.getUserId(), request.getProductId());

        if (existingItem.isPresent()) {
            // update quantity if already exists
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            return cartRepository.save(item);
        }

        // add new item to cart
        CartItem newItem = new CartItem();
        newItem.setUserId(request.getUserId());
        newItem.setProductId(request.getProductId());
        newItem.setQuantity(request.getQuantity());
        return cartRepository.save(newItem);
    }

    public List<CartItemResponse> getCart(String userId) {
        List<CartItem> items = cartRepository.findByUserId(userId);
        List<CartItemResponse> response = new ArrayList<>();

        for (CartItem item : items) {
            CartItemResponse cartResponse = new CartItemResponse();
            cartResponse.setId(item.getId());
            cartResponse.setProductId(item.getProductId());
            cartResponse.setQuantity(item.getQuantity());

            // fetch product details
            Product product = productRepository.findById(item.getProductId()).orElse(null);
            cartResponse.setProduct(product);

            response.add(cartResponse);
        }

        return response;
    }

    public List<CartItem> getCartItems(String userId) {
        return cartRepository.findByUserId(userId);
    }

    public void clearCart(String userId) {
        cartRepository.deleteByUserId(userId);
    }
}
