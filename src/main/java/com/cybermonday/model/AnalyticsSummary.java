package com.cybermonday.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregated metrics for the Admin Analytics Dashboard.
 */
public class AnalyticsSummary {

    private BigDecimal totalRevenue = BigDecimal.ZERO;
    private int totalOrders;
    private int totalProducts;
    private int totalCustomers;
    private int totalUnitsSold;
    private BigDecimal averageOrderValue = BigDecimal.ZERO;
    private BigDecimal averageDiscountPercent = BigDecimal.ZERO;
    private List<Product> lowStockProducts = new ArrayList<>();
    private List<ProductSalesMetric> topSellingProducts = new ArrayList<>();
    private List<CategoryMetric> categoryMetrics = new ArrayList<>();
    private List<Order> recentOrders = new ArrayList<>();

    public static class ProductSalesMetric {
        private int productId;
        private String productName;
        private String categoryName;
        private int unitsSold;
        private BigDecimal revenue = BigDecimal.ZERO;
        private int remainingStock;

        public int getProductId() { return productId; }
        public void setProductId(int productId) { this.productId = productId; }
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public int getUnitsSold() { return unitsSold; }
        public void setUnitsSold(int unitsSold) { this.unitsSold = unitsSold; }
        public BigDecimal getRevenue() { return revenue; }
        public void setRevenue(BigDecimal revenue) { this.revenue = revenue != null ? revenue : BigDecimal.ZERO; }
        public int getRemainingStock() { return remainingStock; }
        public void setRemainingStock(int remainingStock) { this.remainingStock = remainingStock; }
    }

    public static class CategoryMetric {
        private String categoryName;
        private int productCount;
        private int unitsSold;
        private BigDecimal revenue = BigDecimal.ZERO;

        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public int getProductCount() { return productCount; }
        public void setProductCount(int productCount) { this.productCount = productCount; }
        public int getUnitsSold() { return unitsSold; }
        public void setUnitsSold(int unitsSold) { this.unitsSold = unitsSold; }
        public BigDecimal getRevenue() { return revenue; }
        public void setRevenue(BigDecimal revenue) { this.revenue = revenue != null ? revenue : BigDecimal.ZERO; }
    }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue != null ? totalRevenue : BigDecimal.ZERO; }
    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }
    public int getTotalProducts() { return totalProducts; }
    public void setTotalProducts(int totalProducts) { this.totalProducts = totalProducts; }
    public int getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(int totalCustomers) { this.totalCustomers = totalCustomers; }
    public int getTotalUnitsSold() { return totalUnitsSold; }
    public void setTotalUnitsSold(int totalUnitsSold) { this.totalUnitsSold = totalUnitsSold; }
    public BigDecimal getAverageOrderValue() { return averageOrderValue; }
    public void setAverageOrderValue(BigDecimal averageOrderValue) { this.averageOrderValue = averageOrderValue != null ? averageOrderValue : BigDecimal.ZERO; }
    public BigDecimal getAverageDiscountPercent() { return averageDiscountPercent; }
    public void setAverageDiscountPercent(BigDecimal averageDiscountPercent) { this.averageDiscountPercent = averageDiscountPercent != null ? averageDiscountPercent : BigDecimal.ZERO; }
    public List<Product> getLowStockProducts() { return lowStockProducts; }
    public void setLowStockProducts(List<Product> lowStockProducts) { this.lowStockProducts = lowStockProducts != null ? lowStockProducts : new ArrayList<>(); }
    public List<ProductSalesMetric> getTopSellingProducts() { return topSellingProducts; }
    public void setTopSellingProducts(List<ProductSalesMetric> topSellingProducts) { this.topSellingProducts = topSellingProducts != null ? topSellingProducts : new ArrayList<>(); }
    public List<CategoryMetric> getCategoryMetrics() { return categoryMetrics; }
    public void setCategoryMetrics(List<CategoryMetric> categoryMetrics) { this.categoryMetrics = categoryMetrics != null ? categoryMetrics : new ArrayList<>(); }
    public List<Order> getRecentOrders() { return recentOrders; }
    public void setRecentOrders(List<Order> recentOrders) { this.recentOrders = recentOrders != null ? recentOrders : new ArrayList<>(); }
}
