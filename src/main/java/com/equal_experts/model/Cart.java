package com.equal_experts.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
public class Cart {
    private List<CartItem> itemList = new ArrayList<>();
    private float subTotal;
    private float tax;
    private float total;

    public void calculateTotals() {
        subTotal = 0;
        for (CartItem item : itemList) {
            subTotal += item.getLineTotal();
        }

        // round off to 2 decimal places
        subTotal = round(subTotal);
        tax = round(subTotal * 0.125f);
        total = round(subTotal + tax);
    }

    private float round(float value) {
        return new BigDecimal(value)
                .setScale(2, RoundingMode.HALF_UP)
                .floatValue();
    }

    public void recalculateTotals() {
        subTotal = (float) itemList.stream()
                .mapToDouble(i -> i.getPrice().intValue() * i.getQuantity())
                .sum();

        tax = (float) (Math.round(subTotal * 0.125 * 100) / 100.0);
        total = (float) (Math.round((subTotal + tax) * 100.0) / 100.0);
    }
}
