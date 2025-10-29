package com.hokte.MiniEcommerceApp.service;

import com.hokte.MiniEcommerceApp.models.Order;
import com.hokte.MiniEcommerceApp.models.OrderItem;
import com.hokte.MiniEcommerceApp.models.Product;
import com.hokte.MiniEcommerceApp.models.dto.OrderItemRequest;
import com.hokte.MiniEcommerceApp.models.dto.OrderItemResponse;
import com.hokte.MiniEcommerceApp.models.dto.OrderRequest;
import com.hokte.MiniEcommerceApp.models.dto.OrderResponse;
import com.hokte.MiniEcommerceApp.repo.OrderRepo;
import com.hokte.MiniEcommerceApp.repo.ProductRepo;
import jakarta.transaction.Transactional;
import org.aspectj.weaver.ast.Or;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private OrderRepo orderRepo;

    @Autowired
    ProductRepo productRepo;

    public OrderResponse placeOrder(OrderRequest orderRequest) {

        // since we are placing the order so first we need to fill the order
        Order order = new Order();
        String orderId = "ORD" + UUID.randomUUID().toString().substring(0,8).toUpperCase();
        order.setOrderId(orderId);
        order.setCustomerName(orderRequest.customerName());
        order.setEmail(orderRequest.email());
        order.setOrderDate(LocalDate.now());
        order.setStatus("PLACED");

        // now filing the list of orderItems
        List<OrderItem> orderItems = new ArrayList<>();
        for(OrderItemRequest item:orderRequest.items()){

            Product product = productRepo.findById(item.productId()).orElseThrow(() -> new RuntimeException("Product not found"));
            product.setStockQuantity(product.getStockQuantity() - item.quantity());
            productRepo.save(product);

            OrderItem orderItem = OrderItem.builder().product(product).quantity(item.quantity()).totalPrice(product.getPrice().multiply(BigDecimal.valueOf(item.quantity()))).order(order).build();
            orderItems.add(orderItem);
        }

        order.setOrderItems(orderItems);
        Order savedOrder = orderRepo.save(order);


        // the below DTO is for the user, since user doesn't need extra information
        // so creating the object which use needs to see only

        List<OrderItemResponse> itemResponses = new ArrayList<>();
        for(OrderItem item: order.getOrderItems()){
            OrderItemResponse orderItemResponse = new OrderItemResponse(item.getProduct().getName(), item.getQuantity(),item.getTotalPrice());
            itemResponses.add(orderItemResponse);
        }

        OrderResponse orderResponse = new OrderResponse(
                savedOrder.getOrderId(),
                savedOrder.getCustomerName(),
                savedOrder.getEmail(),
                savedOrder.getStatus(),
                savedOrder.getOrderDate(),
                itemResponses
        );

        return orderResponse;
    }

    @Transactional
    public List<OrderResponse> getAllOrderResponses() {
        List<Order> orders = orderRepo.findAll();
        List<OrderResponse> orderResponses = new ArrayList<>();

        for (Order order : orders) {

            List<OrderItemResponse> itemResponses = new ArrayList<>();

            for(OrderItem item : order.getOrderItems()) {
                OrderItemResponse orderItemResponse = new OrderItemResponse(
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getTotalPrice()
                );
                itemResponses.add(orderItemResponse);

            }
            OrderResponse orderResponse = new OrderResponse(
                    order.getOrderId(),
                    order.getCustomerName(),
                    order.getEmail(),
                    order.getStatus(),
                    order.getOrderDate(),
                    itemResponses
            );
            orderResponses.add(orderResponse);
        }

        return orderResponses;
    }
}
