package com.microservices.order.grpc;

import com.microservices.order.proto.*;
import com.microservices.order.service.OrderService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.stereotype.Component;

@GrpcService
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderGrpcService extends OrderServiceGrpc.OrderServiceImplBase {

    private final OrderService orderService;

    @Override
    public void createOrder(CreateOrderRequest request, StreamObserver<OrderResponse> responseObserver) {
        log.info("gRPC createOrder called for user ID: {}", request.getUserId());
        OrderResponse response = orderService.createOrder(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getOrder(GetOrderRequest request, StreamObserver<OrderResponse> responseObserver) {
        log.info("gRPC getOrder called with ID: {}", request.getId());
        OrderResponse response = orderService.getOrder(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void updateOrder(UpdateOrderRequest request, StreamObserver<OrderResponse> responseObserver) {
        log.info("gRPC updateOrder called with ID: {}", request.getId());
        OrderResponse response = orderService.updateOrder(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void deleteOrder(DeleteOrderRequest request, StreamObserver<DeleteOrderResponse> responseObserver) {
        log.info("gRPC deleteOrder called with ID: {}", request.getId());
        DeleteOrderResponse response = orderService.deleteOrder(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getOrdersByUser(GetOrdersByUserRequest request, StreamObserver<GetOrdersByUserResponse> responseObserver) {
        log.info("gRPC getOrdersByUser called for user ID: {}", request.getUserId());
        GetOrdersByUserResponse response = orderService.getOrdersByUser(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getAllOrders(GetAllOrdersRequest request, StreamObserver<GetAllOrdersResponse> responseObserver) {
        log.info("gRPC getAllOrders called with page: {}, size: {}", request.getPage(), request.getSize());
        GetAllOrdersResponse response = orderService.getAllOrders(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}