package com.example.ecommerce.dto;

import com.example.ecommerce.model.Product;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    private long totalProducts;
    private long totalOrders;
    private long pendingOrders;
    private long completedOrders;
    private Double totalRevenue;
    private List<Product> lowStockProducts;
}
