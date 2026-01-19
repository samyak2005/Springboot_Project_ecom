package com.example.ecommerce.service;

import com.example.ecommerce.dto.DashboardStats;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    public DashboardStats getStats() {
        DashboardStats stats = new DashboardStats();

        stats.setTotalProducts(productRepository.count());
        stats.setTotalOrders(orderRepository.count());
        stats.setPendingOrders(orderRepository.countByStatus("CREATED"));
        stats.setCompletedOrders(orderRepository.countByStatus("PAID"));

        List<Order> paidOrders = orderRepository.findByStatus("PAID");
        double revenue = 0;
        for (Order order : paidOrders) {
            revenue += order.getTotalAmount();
        }
        stats.setTotalRevenue(revenue);

        List<Product> lowStock = productRepository.findByStockLessThan(10);
        stats.setLowStockProducts(lowStock);

        return stats;
    }
}
