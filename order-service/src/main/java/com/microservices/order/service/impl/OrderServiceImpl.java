package com.microservices.order.service.impl;

import com.microservices.order.entity.Order;
import com.microservices.order.proto.*;
import com.microservices.order.repository.OrderRepository;
import com.microservices.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public OrderResponse createOrder(CreateOrderRequest request) {
        try {
            log.info("Creating order for user ID: {}", request.getUserId());
            
            Order order = new Order();
            order.setUserId(request.getUserId());
            order.setProductName(request.getProductName());
            order.setPrice(request.getPrice());
            order.setQuantity(request.getQuantity());
            order.setStatus(Order.OrderStatus.PENDING);

            Order savedOrder = orderRepository.save(order);
            log.info("Order created successfully with ID: {}", savedOrder.getId());

            return OrderResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Order created successfully")
                    .setOrder(mapToProtoOrder(savedOrder))
                    .build();

        } catch (Exception e) {
            log.error("Error creating order: ", e);
            return OrderResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error creating order: " + e.getMessage())
                    .build();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrder(GetOrderRequest request) {
        try {
            log.info("Getting order with ID: {}", request.getId());
            
            return orderRepository.findById(request.getId())
                    .map(order -> OrderResponse.newBuilder()
                            .setSuccess(true)
                            .setMessage("Order found")
                            .setOrder(mapToProtoOrder(order))
                            .build())
                    .orElse(OrderResponse.newBuilder()
                            .setSuccess(false)
                            .setMessage("Order not found with ID: " + request.getId())
                            .build());

        } catch (Exception e) {
            log.error("Error getting order: ", e);
            return OrderResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error getting order: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public OrderResponse updateOrder(UpdateOrderRequest request) {
        try {
            log.info("Updating order with ID: {}", request.getId());
            
            return orderRepository.findById(request.getId())
                    .map(order -> {
                        order.setProductName(request.getProductName());
                        order.setPrice(request.getPrice());
                        order.setQuantity(request.getQuantity());
                        order.setStatus(Order.OrderStatus.valueOf(request.getStatus()));
                        
                        Order updatedOrder = orderRepository.save(order);
                        log.info("Order updated successfully with ID: {}", updatedOrder.getId());
                        
                        return OrderResponse.newBuilder()
                                .setSuccess(true)
                                .setMessage("Order updated successfully")
                                .setOrder(mapToProtoOrder(updatedOrder))
                                .build();
                    })
                    .orElse(OrderResponse.newBuilder()
                            .setSuccess(false)
                            .setMessage("Order not found with ID: " + request.getId())
                            .build());

        } catch (Exception e) {
            log.error("Error updating order: ", e);
            return OrderResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error updating order: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public DeleteOrderResponse deleteOrder(DeleteOrderRequest request) {
        try {
            log.info("Deleting order with ID: {}", request.getId());
            
            if (orderRepository.existsById(request.getId())) {
                orderRepository.deleteById(request.getId());
                log.info("Order deleted successfully with ID: {}", request.getId());
                
                return DeleteOrderResponse.newBuilder()
                        .setSuccess(true)
                        .setMessage("Order deleted successfully")
                        .build();
            } else {
                return DeleteOrderResponse.newBuilder()
                        .setSuccess(false)
                        .setMessage("Order not found with ID: " + request.getId())
                        .build();
            }

        } catch (Exception e) {
            log.error("Error deleting order: ", e);
            return DeleteOrderResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error deleting order: " + e.getMessage())
                    .build();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public GetOrdersByUserResponse getOrdersByUser(GetOrdersByUserRequest request) {
        try {
            log.info("Getting orders for user ID: {} with page: {}, size: {}", 
                    request.getUserId(), request.getPage(), request.getSize());
            
            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
            Page<Order> orderPage = orderRepository.findByUserId(request.getUserId(), pageable);
            
            List<com.microservices.order.proto.Order> protoOrders = orderPage.getContent()
                    .stream()
                    .map(this::mapToProtoOrder)
                    .collect(Collectors.toList());
            
            return GetOrdersByUserResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Orders retrieved successfully")
                    .addAllOrders(protoOrders)
                    .setTotalPages(orderPage.getTotalPages())
                    .setCurrentPage(request.getPage())
                    .build();

        } catch (Exception e) {
            log.error("Error getting orders by user: ", e);
            return GetOrdersByUserResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error getting orders by user: " + e.getMessage())
                    .build();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public GetAllOrdersResponse getAllOrders(GetAllOrdersRequest request) {
        try {
            log.info("Getting all orders with page: {}, size: {}", request.getPage(), request.getSize());
            
            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
            Page<Order> orderPage = orderRepository.findAll(pageable);
            
            List<com.microservices.order.proto.Order> protoOrders = orderPage.getContent()
                    .stream()
                    .map(this::mapToProtoOrder)
                    .collect(Collectors.toList());
            
            return GetAllOrdersResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Orders retrieved successfully")
                    .addAllOrders(protoOrders)
                    .setTotalPages(orderPage.getTotalPages())
                    .setCurrentPage(request.getPage())
                    .build();

        } catch (Exception e) {
            log.error("Error getting all orders: ", e);
            return GetAllOrdersResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Error getting all orders: " + e.getMessage())
                    .build();
        }
    }

    private com.microservices.order.proto.Order mapToProtoOrder(Order order) {
        return com.microservices.order.proto.Order.newBuilder()
                .setId(order.getId())
                .setUserId(order.getUserId())
                .setProductName(order.getProductName())
                .setPrice(order.getPrice())
                .setQuantity(order.getQuantity())
                .setStatus(order.getStatus().name())
                .setCreatedAt(order.getCreatedAt().format(dateTimeFormatter))
                .setUpdatedAt(order.getUpdatedAt().format(dateTimeFormatter))
                .build();
    }
}
