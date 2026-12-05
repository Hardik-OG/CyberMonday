package com.cybermonday.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Cart {

    private int id;
    private int userId;
    private Timestamp createdAt;
    private List<CartItem> items = new ArrayList<>();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    public int getTotalItemCount() {
        int count = 0;
        for (CartItem item : items) {
            count += Math.max(0, item.getQuantity());
        }
        return count;
    }

    public BigDecimal getOriginalSubtotal() {
        BigDecimal total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (CartItem item : items) {
            total = total.add(item.getOriginalLineTotal());
        }
        return total;
    }

    public BigDecimal getTotalSavings() {
        BigDecimal savings = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (CartItem item : items) {
            savings = savings.add(item.getLineSavings());
        }
        return savings;
    }

    public BigDecimal getTotalAmount() {
        BigDecimal total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (CartItem item : items) {
            total = total.add(item.getLineTotal());
        }
        return total;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
