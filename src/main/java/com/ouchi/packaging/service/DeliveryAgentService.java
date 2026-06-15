package com.ouchi.packaging.service;

import com.ouchi.packaging.dao.DeliveryAgentDao;
import com.ouchi.packaging.model.DeliveryAgent;
import com.ouchi.packaging.util.ValidationUtil;

import java.util.List;
import java.util.Optional;

public class DeliveryAgentService {
    private final DeliveryAgentDao deliveryAgentDao = new DeliveryAgentDao();

    public List<DeliveryAgent> getAgents(String searchTerm) {
        return deliveryAgentDao.findAll(searchTerm);
    }

    public List<DeliveryAgent> getActiveAgents() {
        return deliveryAgentDao.findActiveAgents();
    }

    public Optional<DeliveryAgent> getAgentById(int agentId) {
        return deliveryAgentDao.findById(agentId);
    }

    public int createAgent(DeliveryAgent agent) {
        validateAgent(agent);
        return deliveryAgentDao.insert(agent);
    }

    public void updateAgent(DeliveryAgent agent) {
        if (agent.getAgentId() == null) {
            throw new IllegalArgumentException("Agent ID is required for update.");
        }
        validateAgent(agent);
        deliveryAgentDao.update(agent);
    }

    public void deleteAgent(int agentId) {
        deliveryAgentDao.deactivate(agentId);
    }

    private void validateAgent(DeliveryAgent agent) {
        ValidationUtil.requireNotBlank(agent.getFullName(), "Full name");
        ValidationUtil.validatePhone(agent.getPhone());
        ValidationUtil.validateEmail(agent.getEmail(), false);
        ValidationUtil.requireNotBlank(agent.getVehicleType(), "Vehicle type");
        ValidationUtil.requireNotBlank(agent.getVehicleNumber(), "Vehicle number");
        ValidationUtil.requireNotBlank(agent.getLicenseNumber(), "License number");
    }
}
