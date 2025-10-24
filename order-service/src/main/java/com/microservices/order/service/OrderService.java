package com.microservices.order.service;

import com.microservices.order.proto.CreateOrderRequest;
import com.microservices.order.proto.GetOrderRequest;
import com.microservices.order.proto.UpdateOrderRequest;
import com.microservices.order.proto.DeleteOrderRequest;
import com.microservices.order.proto.GetOrdersByUserRequest;
import com.microservices.order.proto.GetAllOrdersRequest;
import com.microservices.order.proto.OrderResponse;
import com.microservices.order.proto.DeleteOrderResponse;
import com.microservices.order.proto.GetOrdersByUserResponse;
import com.microservices.order.proto.GetAllOrdersResponse;

public interface OrderService {
    OrderResponse createOrder(CreateOrderRequest request);
    OrderResponse getOrder(GetOrderRequest request);
    OrderResponse updateOrder(UpdateOrderRequest request);
    DeleteOrderResponse deleteOrder(DeleteOrderRequest request);
    GetOrdersByUserResponse getOrdersByUser(GetOrdersByUserRequest request);
    GetAllOrdersResponse getAllOrders(GetAllOrdersRequest request);
}
