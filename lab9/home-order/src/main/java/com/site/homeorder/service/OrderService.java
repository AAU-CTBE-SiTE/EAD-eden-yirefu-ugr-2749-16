package com.site.homeorder.service;

import com.site.homeorder.dto.CustomerResponse;
import com.site.homeorder.dto.OrderResponse;
import com.site.homeorder.model.Order;
import com.site.homeorder.repository.OrderRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestClient restClient;

    public OrderService(
            OrderRepository orderRepository,
            RestClient restClient) {

        this.orderRepository = orderRepository;
        this.restClient = restClient;
    }


    private CustomerResponse getCustomer(String customerId) {

        try {
            CustomerResponse customer = restClient.get()
                    .uri("/api/customers/{id}", customerId)
                    .retrieve()
                    .body(CustomerResponse.class);

            if (customer == null) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                );
            }

            return customer;

        } catch (RestClientException exception) {

            exception.printStackTrace();

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer Service error: " + exception.getMessage()
            );
        }
    }


    public OrderResponse createOrder(Order order) {

        getCustomer(order.getCustomerId());

        if (orderRepository.existsByCustomerId(order.getCustomerId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This customer already has an order"
            );
        }

        try {
            Order savedOrder = orderRepository.save(order);
            return convertToResponse(savedOrder);

        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A customer can only have one order"
            );
        }
    }


    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }


    public OrderResponse getOrderById(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        return convertToResponse(order);
    }


    public OrderResponse updateOrder(Long id, Order updatedOrder) {

        Order existingOrder = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        getCustomer(updatedOrder.getCustomerId());

        if (!existingOrder.getCustomerId().equals(updatedOrder.getCustomerId())
                && orderRepository.existsByCustomerId(updatedOrder.getCustomerId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This customer already has an order"
            );
        }

        existingOrder.setProductName(updatedOrder.getProductName());
        existingOrder.setQuantity(updatedOrder.getQuantity());
        existingOrder.setCustomerId(updatedOrder.getCustomerId());

        try {
            Order savedOrder = orderRepository.save(existingOrder);
            return convertToResponse(savedOrder);

        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A customer can only have one order"
            );
        }
    }


    public void deleteOrder(Long id) {

        if (!orderRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found"
            );
        }

        orderRepository.deleteById(id);
    }


    private OrderResponse convertToResponse(Order order) {

        CustomerResponse customer = getCustomer(order.getCustomerId());

        return new OrderResponse(
                order.getId(),
                order.getProductName(),
                order.getQuantity(),
                customer
        );
    }
}