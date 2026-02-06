/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + * While every precaution has been taken in the preparation of this resource,  assumes no
 * + responsibility for errors or omissions, or for damages resulting from the use of the information
 * + contained herein
 * + No part of this resource may be reproduced, stored in a retrieval system, or transmitted, in any
 * + form or by any means, electronic, mechanical, photocopying, recording, or otherwise, without the
 * + prior written permission.
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy.thread.scc;

import com.nhnacademy.customer.cart.Cart;
import com.nhnacademy.customer.cart.CartItem;
import com.nhnacademy.customer.domain.Customer;
import com.nhnacademy.customer.exception.InsufficientFundsException;
import com.nhnacademy.nhnmart.product.domain.Product;
import com.nhnacademy.nhnmart.product.service.ProductService;
import com.nhnacademy.thread.util.Executable;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

@Slf4j
public class SelfCheckoutRequest implements Executable {

    private final Customer customer;
    private final Cart cart;
    private final ProductService productService;

    public SelfCheckoutRequest(Customer customer, Cart cart, ProductService productService) {
        // TODO#9-2-1 customer, cart, productService가 null이면 IllegalArgumentException 발생
        if (customer == null || cart == null || productService == null) {
            throw new IllegalArgumentException();
        }

        // TODO#9-2-2 customer, cart, productService 초기화
        this.customer = customer;
        this.cart = cart;
        this.productService = productService;
    }

    @Override
    public void execute() {

        /* TODO#9-2-3 execute 메서드를 구현합니다.
           - getTotalAmountFromCart() - 결제 금액을 계산하는 메서드
           - customer.pay() 메서드를 이용해서 결제를 진행합니다.
           - 결제할 총 금액이 < customer.money 이면 모든 제품을 반납합니다. productService.returnProduct()를 이용해서 구현합니다.
        */

        try {
            int amount = getTotalAmountFromCart();
            customer.pay(amount);
        } catch (InsufficientFundsException e) {
            for (CartItem cartItem : cart.getCartItems()) { //gpt
                productService.returnProduct(cartItem.getProductId(), cartItem.getQuantity());
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
        }

        try {
            // 1초 단위로 결제를 진행합니다.
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            // TODO#9-2-3 InterruptedException 발생 시 RuntimeException을 던집니다.
            throw new RuntimeException(e);

        }
    }

    public int getTotalAmountFromCart() {
        // TODO#9-2-4 결제 금액을 계산 후 반환합니다.
        int totalPrice = 0;
        for(CartItem cartItem : cart.getCartItems()){ // 오른쪽카트아이템하나씩꺼내서 왼쪽 카트아이템변수로 사용
            long productID = cartItem.getProductId(); // 상품 ID
            int quantity = cartItem.getQuantity(); // 상품 수량
            Product product = productService.getProduct(productID); // 상품 ID를 이용해서 삼품정보 조회
            int price = product.getPrice(); // 상품 가격
            totalPrice += quantity * price; // 삼품 수 * 가격 = 총가격 누적
        }
        return totalPrice;
    }
}
