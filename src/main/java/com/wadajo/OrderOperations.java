package com.wadajo;

import com.wadajo.api.OrderRequest;
import com.wadajo.api.OrderResult;
import com.wadajo.api.OrderView;
import com.wadajo.domain.Order;
import com.wadajo.domain.Product;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class OrderOperations {

    private OrderOperations() {
    } // Utility class

    /**
     * Pure business logic - transforms request into result
     */
    public static OrderResult placeOrder(OrderRequest request) {
        Product product = Product.find("name", request.productName()).firstResult();

        if (product == null) {
            return new OrderResult.ProductNotFound(request.productName());
        }

        return switch (compareStock(product.stockQuantity, request.quantity())) {
            case SUFFICIENT -> processOrder(request, product);
            case INSUFFICIENT -> new OrderResult.OutOfStock(
                request.productName(),
                product.stockQuantity,
                request.quantity());
        };
    }

    private static OrderResult processOrder(OrderRequest request, Product product) {
        BigDecimal total = product.price.multiply(BigDecimal.valueOf(request.quantity()));

        product.stockQuantity -= request.quantity();
        product.persist();

        Order order = new Order();
        order.customerEmail = request.customerEmail();
        order.productName = request.productName();
        order.quantity = request.quantity();
        order.totalAmount = total;
        order.status = "CONFIRMED";
        order.createdAt = Instant.now();
        order.persist();

        return new OrderResult.Success(
            order.id,
            order.customerEmail,
            order.productName,
            order.quantity,
            order.totalAmount);
    }

    private enum StockLevel {
        SUFFICIENT, INSUFFICIENT
    }

    private static StockLevel compareStock(int available, int requested) {
        return available >= requested ? StockLevel.SUFFICIENT : StockLevel.INSUFFICIENT;
    }

    public static List<OrderView> getAllOrders() {
        return Order.<Order>listAll()
            .stream()
            .map(OrderOperations::toView)
            .toList();
    }

    public static OrderView toView(Order order) {
        return new OrderView(
            order.id,
            order.customerEmail,
            order.productName,
            order.quantity,
            order.totalAmount,
            order.status,
            order.createdAt.toString());
    }
}