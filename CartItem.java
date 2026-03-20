package com.shop.model;

import java.io.Serializable;

/**
 * CartItem is stored in the HTTP session (not in DB).
 * It tracks a product and its chosen quantity.
 */
public class CartItem implements Serializable {

    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product  = product;
        this.quantity = quantity;
    }

    public Product getProduct()                 { return product; }
    public void setProduct(Product product)     { this.product = product; }

    public int getQuantity()                { return quantity; }
    public void setQuantity(int quantity)   { this.quantity = quantity; }

    public double getSubtotal() {
        return product.getPrice() * quantity;
    }
}
