package com.pawandparcel.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.pawandparcel.cart.Cart;
import com.pawandparcel.cart.CartItem;
import com.pawandparcel.cart.CartItemRepository;
import com.pawandparcel.cart.CartRepository;
import com.pawandparcel.customer.Customer;
import com.pawandparcel.customer.CustomerRepository;
import com.pawandparcel.product.Product;
import com.pawandparcel.product.ProductRepository;
import com.pawandparcel.reward.RewardService;
import com.pawandparcel.security.JwtUtil;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    private CartRepository cartRepository;
    private OrderRepository orderRepository;
    private ProductRepository productRepository;
    private OrderStatusRepository orderStatusRepository;
    private CustomerRepository customerRepository;
    private JwtUtil jwtUtil;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        cartRepository = mock(CartRepository.class);
        orderRepository = mock(OrderRepository.class);
        productRepository = mock(ProductRepository.class);
        orderStatusRepository = mock(OrderStatusRepository.class);
        customerRepository = mock(CustomerRepository.class);
        jwtUtil = mock(JwtUtil.class);

        orderService = new OrderService(
                cartRepository,
                mock(CartItemRepository.class),
                orderRepository,
                mock(OrderItemRepository.class),
                customerRepository,
                productRepository,
                orderStatusRepository,
                mock(RewardService.class),
                jwtUtil
        );
    }

    @Test
    void insufficientStockDoesNotPartiallyProcessCheckout() {
        Customer customer = new Customer();
        customer.setEmail("test@example.com");

        Product availableProduct = new Product();
        availableProduct.setName("Dog Food");
        availableProduct.setStockQuantity(10);

        Product unavailableProduct = new Product();
        unavailableProduct.setName("Cat Toy");
        unavailableProduct.setStockQuantity(1);

        CartItem firstItem = new CartItem();
        firstItem.setProduct(availableProduct);
        firstItem.setQuantity(2);
        firstItem.setPrice(new BigDecimal("20.00"));

        CartItem secondItem = new CartItem();
        secondItem.setProduct(unavailableProduct);
        secondItem.setQuantity(3);
        secondItem.setPrice(new BigDecimal("10.00"));

        Cart cart = new Cart();
        cart.setCustomer(customer);
        cart.setCartItems(List.of(firstItem, secondItem));

        when(jwtUtil.extractEmail("test-token"))
                .thenReturn("test@example.com");
        when(customerRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(customer));
        when(cartRepository.findByCustomer(customer))
                .thenReturn(Optional.of(cart));
        when(orderStatusRepository.findById(1L))
                .thenReturn(Optional.of(new OrderStatus()));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> orderService.finalizeCart("test-token", 0)
        );

        assertEquals(
                "Not enough stock for product: Cat Toy",
                exception.getMessage()
        );

        assertEquals(10, availableProduct.getStockQuantity(),
                "Stock should not change when checkout fails");

        verify(orderRepository, never()).save(any(Order.class));
        verify(productRepository, never()).save(any(Product.class));
    }
}
