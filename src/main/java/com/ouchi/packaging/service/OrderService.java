package com.ouchi.packaging.service;

import com.ouchi.packaging.dao.OrderDao;
import com.ouchi.packaging.dao.ProductDao;
import com.ouchi.packaging.exception.AppException;
import com.ouchi.packaging.exception.ValidationException;
import com.ouchi.packaging.model.CustomerOrder;
import com.ouchi.packaging.model.OrderItem;
import com.ouchi.packaging.model.Product;
import com.ouchi.packaging.util.AppConstants;
import com.ouchi.packaging.util.EmailUtil;
import com.ouchi.packaging.util.ValidationUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OrderService {
    private static final Logger LOGGER = Logger.getLogger(OrderService.class.getName());
    private final OrderDao orderDao = new OrderDao();
    private final ProductDao productDao = new ProductDao();
    private final EmailUtil emailUtil = new EmailUtil();

    public List<CustomerOrder> getOrders(String searchTerm) {
        return orderDao.findAll(searchTerm);
    }

    public List<CustomerOrder> getOrdersForDelivery() {
        return orderDao.findOrdersForDelivery();
    }

    public Optional<CustomerOrder> getOrderById(int orderId) {
        return orderDao.findById(orderId);
    }

    public List<OrderItem> getOrderItems(int orderId) {
        return orderDao.findItemsByOrderId(orderId);
    }

    public int createOrder(CustomerOrder order, BigDecimal taxRatePercentage) {
        validateOrder(order);
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItem item : order.getItems()) {
            ValidationUtil.requirePositive(item.getQuantity(), "Item quantity");
            Product product = productDao.findById(item.getProductId())
                    .orElseThrow(() -> new ValidationException("Selected product not found."));
            item.setProductName(product.getProductName());
            item.setUnitPrice(product.getUnitPrice());
            item.setLineTotal(product.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())).setScale(2, RoundingMode.HALF_UP));
            subtotal = subtotal.add(item.getLineTotal());
        }

        BigDecimal sanitizedTaxRate = taxRatePercentage == null ? BigDecimal.ZERO : taxRatePercentage;
        if (sanitizedTaxRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Tax rate cannot be negative.");
        }

        BigDecimal taxAmount = subtotal.multiply(sanitizedTaxRate)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        order.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        order.setTax(taxAmount);
        order.setTotalAmount(order.getSubtotal().add(taxAmount).setScale(2, RoundingMode.HALF_UP));

        return orderDao.createOrder(order);
    }

    public void updateOrderStatus(int orderId, String status) {
        if (!AppConstants.ORDER_STATUSES.contains(status)) {
            throw new ValidationException("Invalid order status.");
        }

        CustomerOrder order = orderDao.findById(orderId)
                .orElseThrow(() -> new ValidationException("Order not found."));
        orderDao.updateStatus(orderId, status);

        if ("Dispatched".equalsIgnoreCase(status) && order.getClientEmail() != null && !order.getClientEmail().isBlank()) {
            String subject = "Your Order Has Been Dispatched";
            String body = """
                    Dear %s,

                    Your order #%d has been dispatched.
                    Order date: %s
                    Current status: %s
                    Total amount: %s

                    Thank you for your business.
                    """
                    .formatted(order.getClientName(), orderId, order.getOrderDate(), status, order.getTotalAmount());
            try {
                emailUtil.sendEmail(order.getClientEmail(), subject, body);
            } catch (AppException ex) {
                LOGGER.log(Level.WARNING, "Order status was updated, but the client dispatch email could not be sent.", ex);
            }
        }
    }

    private void validateOrder(CustomerOrder order) {
        if (order.getClientId() == null) {
            throw new ValidationException("Client is required.");
        }
        if (order.getOrderDate() == null) {
            throw new ValidationException("Order date is required.");
        }
        if (!AppConstants.ORDER_STATUSES.contains(order.getStatus())) {
            throw new ValidationException("Invalid order status.");
        }
        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new ValidationException("At least one order item is required.");
        }
    }
}
