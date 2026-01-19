package com.example.ecommerce.service;

import com.example.ecommerce.dto.CreateOrderRequest;
import com.example.ecommerce.dto.OrderResponse;
import com.example.ecommerce.model.*;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import com.example.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    // creates order from user's cart
    public Order createOrder(CreateOrderRequest request) {
        List<CartItem> cartItems = cartService.getCartItems(request.getUserId());

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        double total = 0;
        List<OrderItem> orderItems = new ArrayList<>();

        // loop through cart and create order items
        for (CartItem cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId()).orElse(null);

            if (product == null) {
                throw new RuntimeException("Product not found: " + cartItem.getProductId());
            }

            // check if we have enough stock
            if (product.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("Not enough stock for: " + product.getName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setId(UUID.randomUUID().toString());
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice());

            orderItems.add(orderItem);
            total = total + (product.getPrice() * cartItem.getQuantity());

            // reduce stock
            productService.updateStock(product.getId(), cartItem.getQuantity());
        }

        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setTotalAmount(total);
        order.setStatus("CREATED");
        order.setCreatedAt(Instant.now());
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        System.out.println("Order created: " + savedOrder.getId());

        // clear the cart after order is placed
        cartService.clearCart(request.getUserId());

        return savedOrder;
    }

    public OrderResponse getOrder(String orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);

        if (order == null) {
            return null;
        }

        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setUserId(order.getUserId());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());
        response.setItems(order.getItems());

        // get payment details if exists
        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        response.setPayment(payment);

        return response;
    }

    public List<Order> getOrdersByUser(String userId) {
        return orderRepository.findByUserId(userId);
    }

    public void updateOrderStatus(String orderId, String status) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            order.setStatus(status);
            orderRepository.save(order);
            System.out.println("Order " + orderId + " status updated to: " + status);
        }
    }

    // cancel order and restore stock
    public Order cancelOrder(String orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);

        if (order == null) {
            throw new RuntimeException("Order not found");
        }

        if (!order.getStatus().equals("CREATED")) {
            throw new RuntimeException("Cannot cancel this order");
        }

        // restore the stock for each item
        for (OrderItem item : order.getItems()) {
            productService.restoreStock(item.getProductId(), item.getQuantity());
        }

        order.setStatus("CANCELLED");
        return orderRepository.save(order);
    }

    public long countOrdersByStatus(String status) {
        return orderRepository.countByStatus(status);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}
