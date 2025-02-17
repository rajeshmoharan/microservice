package org.rajesh.orderservice.service;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.rajesh.orderservice.clients.InventoryOpenFeignClient;
import org.rajesh.orderservice.dto.OrderRequestDto;
import org.rajesh.orderservice.entity.OrderItem;
import org.rajesh.orderservice.entity.OrderStatus;
import org.rajesh.orderservice.entity.Orders;
import org.rajesh.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrdersService {

    private final OrderRepository orderRepository;
    private final ModelMapper modelMapper;
    private final InventoryOpenFeignClient inventoryClient;

    public List<OrderRequestDto> getAllOrders() {
        log.info("Fetching all orders");
        List<Orders> orders = orderRepository.findAll();
        return orders.stream().map(order -> modelMapper.map(order, OrderRequestDto.class)).toList();
    }

    public OrderRequestDto getOrderById(Long id) {
        log.info("Fetching order with ID: {}", id);
        Orders order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
        return modelMapper.map(order, OrderRequestDto.class);
    }

    @Retry(name = "inventoryRetry",fallbackMethod = "createOrderFallBack")
    @RateLimiter(name = "inventoryRateLimiter",fallbackMethod = "createOrderFallBack")
    public OrderRequestDto createOrder(OrderRequestDto orderRequestDto) {
        log.info("Creating order: {}", orderRequestDto);
        Double totalPrice = inventoryClient.reduceStock(orderRequestDto);
        Orders order = modelMapper.map(orderRequestDto, Orders.class);
        for(OrderItem orderItem: order.getItems()){
            orderItem.setOrder(order);
        }
        order.setTotalPrice(totalPrice);
        order.setOrderStatus(OrderStatus.CONFIRMED);
        Orders savedOrder = orderRepository.save(order);
        return modelMapper.map(savedOrder, OrderRequestDto.class);
    }

    public OrderRequestDto createOrderFallBack(OrderRequestDto orderRequestDto,Throwable exception) {
        log.info("Fallback method: {}", exception.getMessage());
        return new OrderRequestDto();
    }
}
