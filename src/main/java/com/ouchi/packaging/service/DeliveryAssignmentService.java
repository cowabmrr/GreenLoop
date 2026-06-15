package com.ouchi.packaging.service;

import com.ouchi.packaging.dao.DeliveryAssignmentDao;
import com.ouchi.packaging.dao.OrderDao;
import com.ouchi.packaging.exception.AppException;
import com.ouchi.packaging.exception.ValidationException;
import com.ouchi.packaging.model.CustomerOrder;
import com.ouchi.packaging.model.DeliveryAgent;
import com.ouchi.packaging.model.DeliveryAssignment;
import com.ouchi.packaging.util.AppConstants;
import com.ouchi.packaging.util.EmailUtil;

import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DeliveryAssignmentService {
    private static final Logger LOGGER = Logger.getLogger(DeliveryAssignmentService.class.getName());
    private final DeliveryAssignmentDao deliveryAssignmentDao = new DeliveryAssignmentDao();
    private final OrderDao orderDao = new OrderDao();
    private final DeliveryAgentService deliveryAgentService = new DeliveryAgentService();
    private final EmailUtil emailUtil = new EmailUtil();

    public List<DeliveryAssignment> getAssignments(String searchTerm) {
        return deliveryAssignmentDao.findAll(searchTerm);
    }

    public Optional<DeliveryAssignment> getByOrderId(int orderId) {
        return deliveryAssignmentDao.findByOrderId(orderId);
    }

    public void assignDelivery(DeliveryAssignment assignment) {
        validateAssignment(assignment);
        CustomerOrder order = orderDao.findById(assignment.getOrderId())
                .orElseThrow(() -> new ValidationException("Order not found."));
        if ("Cancelled".equalsIgnoreCase(order.getStatus())) {
            throw new ValidationException("Cancelled orders cannot be assigned.");
        }

        DeliveryAgent agent = deliveryAgentService.getAgentById(assignment.getAgentId())
                .orElseThrow(() -> new ValidationException("Delivery agent not found."));
        Optional<DeliveryAssignment> existingAssignment = deliveryAssignmentDao.findByOrderId(assignment.getOrderId());
        Integer previousAgentId = existingAssignment.map(DeliveryAssignment::getAgentId).orElse(null);

        if (existingAssignment.isPresent()) {
            deliveryAssignmentDao.update(assignment);
        } else {
            deliveryAssignmentDao.insert(assignment);
        }

        if (agent.getEmail() != null && !agent.getEmail().isBlank()
                && (existingAssignment.isEmpty() || !agent.getAgentId().equals(previousAgentId))) {
            String subject = "New Delivery Assigned";
            String body = """
                    Hello %s,

                    A delivery has been assigned to you.
                    Order ID: %d
                    Client: %s
                    Scheduled delivery date: %s
                    Status: %s

                    Please review the delivery details in the system.
                    """
                    .formatted(agent.getFullName(), assignment.getOrderId(), order.getClientName(),
                            assignment.getScheduledDeliveryDate(), assignment.getDeliveryStatus());
            try {
                emailUtil.sendEmail(agent.getEmail(), subject, body);
            } catch (AppException ex) {
                LOGGER.log(Level.WARNING, "Delivery assignment was saved, but the agent email could not be sent.", ex);
            }
        }
    }

    public void updateDeliveryStatus(int assignmentId, String status, String remarks) {
        if (!AppConstants.DELIVERY_STATUSES.contains(status)) {
            throw new ValidationException("Invalid delivery status.");
        }
        deliveryAssignmentDao.updateStatus(assignmentId, status, remarks);
    }

    private void validateAssignment(DeliveryAssignment assignment) {
        if (assignment.getOrderId() == null) {
            throw new ValidationException("Order is required.");
        }
        if (assignment.getAgentId() == null) {
            throw new ValidationException("Delivery agent is required.");
        }
        if (assignment.getAssignedDate() == null || assignment.getScheduledDeliveryDate() == null) {
            throw new ValidationException("Assigned and scheduled dates are required.");
        }
        if (!AppConstants.DELIVERY_STATUSES.contains(assignment.getDeliveryStatus())) {
            throw new ValidationException("Invalid delivery status.");
        }
    }
}
