package com.cybermonday.model;

import com.cybermonday.util.PriceUtil;

import java.math.BigDecimal;

public class CartItem {

    private int id;
    private int cartId;
    private int productId;
    private int quantity;
    private Product product;

    public CartItem() {
    }

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.productId = product != null ? product.getId() : 0;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCartId() {
        return cartId;
    }

    public void setCartId(int cartId) {
        this.cartId = cartId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
        if (product != null) {
            this.productId = product.getId();
        }
    }

    public BigDecimal getUnitPrice() {
        if (product == null) {
            return BigDecimal.ZERO;
        }
        return product.getDiscountedPriceDecimal();
    }

    public BigDecimal getOriginalLineTotal() {
        if (product == null) {
            return BigDecimal.ZERO;
        }
        return PriceUtil.calculateLineTotal(product.getPriceDecimal(), quantity);
    }

    public BigDecimal getLineTotal() {
        return PriceUtil.calculateLineTotal(getUnitPrice(), quantity);
    }

    public BigDecimal getLineSavings() {
        return getOriginalLineTotal().subtract(getLineTotal()).max(BigDecimal.ZERO);
    }
}
