package com.equal_experts.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartItem {
    private String title;
    private int quantity;
    private Double price;

    public float getLineTotal() {
        return price.intValue() * quantity;
    }
}
