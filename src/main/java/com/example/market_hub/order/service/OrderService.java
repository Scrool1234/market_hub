package com.example.market_hub.order.service;

import com.example.market_hub.auth.AuthService;
import com.example.market_hub.cart.entity.Cart;
import com.example.market_hub.cart.entity.CartItem;
import com.example.market_hub.cart.service.CartService;
import com.example.market_hub.core.exception.ResourceNotFoundException;
import com.example.market_hub.inventory.dto.ReleaseInventoryItemRequest;
import com.example.market_hub.inventory.dto.ReserveInventoryItemRequest;
import com.example.market_hub.inventory.service.InventoryService;
import com.example.market_hub.order.dto.CreateOrderResponse;
import com.example.market_hub.order.dto.OrderResponse;
import com.example.market_hub.order.entity.Order;
import com.example.market_hub.order.entity.OrderItem;
import com.example.market_hub.order.entity.OrderStatus;
import com.example.market_hub.order.mapper.OrderMapper;
import com.example.market_hub.order.repository.OrderRepository;
import com.example.market_hub.payment.dto.CreatePaymentResponse;
import com.example.market_hub.payment.service.PaymentService;
import com.example.market_hub.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final AuthService authService;
    private final CartService cartService;
    private final OrderMapper orderMapper;
    private final PaymentService paymentService;
    private final OrderRepository orderRepository;
    private final InventoryService inventoryService;

    @Transactional
    public CreateOrderResponse create() {

        Cart cart = cartService.getCurrentUserCart();

        Order order = Order.builder()
                .status(OrderStatus.PENDING_PAYMENT)
                .totalAmount(calculateTotalAmount(cart))
                .user(cart.getUser())
                .build();

        cart.getCartItems()
                .forEach(x -> {
                    OrderItem orderItem = OrderItem.builder()
                            .order(order)
                            .productVariant(x.getProductVariant())
                            .productName(x.getProductVariant().getProduct().getName())
                            .priceAtPurchase(x.getProductVariant().getProduct().getPrice())
                            .quantity(x.getQuantity())
                            .build();
                    order.getOrderItems().add(orderItem);
                });

        Order savedOrder = orderRepository.save(order);

        inventoryService.reserve(
                new ReserveInventoryItemRequest(savedOrder.getId())
        );

        cartService.clear();

        CreatePaymentResponse response = paymentService.create(
                savedOrder.getTotalAmount(),
                savedOrder.getId()
        );

        return new CreateOrderResponse(
                response.orderId(), response.confirmationUrl()
        );
    }

    public List<OrderResponse> getAll() {
        return orderRepository.findAll().stream()
                .map(orderMapper::toOrderResponse)
                .toList();
    }

    public OrderResponse getById(Long orderId) {
        User user = authService.getCurrentUser();
        return orderRepository.findByIdAndUserId(orderId, user.getId())
                .map(orderMapper::toOrderResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Order with id %d not found", orderId)
                ));
    }

    public List<OrderResponse> getAllByCurrentUser() {
        User user = authService.getCurrentUser();
        return orderRepository.findAllByUserId(user.getId()).stream()
                .map(orderMapper::toOrderResponse)
                .toList();
    }

    @Transactional
    public void cancel(Long orderId) {

        User user = authService.getCurrentUser();
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Order with id %d not found", orderId)
                ));

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("Order cannot be canceled");
        }

        inventoryService.release(
                new ReleaseInventoryItemRequest(orderId)
        );

        order.setStatus(OrderStatus.CANCELED);

    }

    @Transactional
    public void refund(Long orderId) {

        User user = authService.getCurrentUser();
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Order with id %d not found", orderId)
                ));

        if (order.getStatus() != OrderStatus.PAID) {
            throw new IllegalStateException("Order cannot be refunded");
        }

        paymentService.refund(order.getId());

    }

    // вычисление общей стоимости заказа
    private BigDecimal calculateTotalAmount(Cart cart) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        for(CartItem cartItem: cart.getCartItems()) {
            BigDecimal unitPrice = cartItem.getProductVariant().getProduct().getPrice();
            BigDecimal packPrice = unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalAmount = totalAmount.add(packPrice);
        }
        return totalAmount;
    }

}
