package com.ouchi.packaging.service;

import com.ouchi.packaging.dao.ReportDao;
import com.ouchi.packaging.model.CustomerOrder;
import com.ouchi.packaging.model.DeliveryAssignment;
import com.ouchi.packaging.model.InventoryRecord;
import com.ouchi.packaging.model.InventorySummary;
import com.ouchi.packaging.model.MonthlySalesSummary;
import com.ouchi.packaging.model.TopSellingProduct;

import java.util.List;

public class ReportService {
    private final ReportDao reportDao = new ReportDao();

    public MonthlySalesSummary getMonthlySalesSummary(int month, int year) {
        return reportDao.getMonthlySalesSummary(month, year);
    }

    public List<TopSellingProduct> getTopSellingProducts(int month, int year) {
        return reportDao.getTopSellingProducts(month, year);
    }

    public List<InventorySummary> getInventorySummary() {
        return reportDao.getInventorySummary();
    }

    public List<InventoryRecord> getLowStockReport() {
        return reportDao.getLowStockReport();
    }

    public List<CustomerOrder> getMonthlySalesOrders(int month, int year) {
        return reportDao.getMonthlySalesOrders(month, year);
    }

    public List<DeliveryAssignment> getDeliveryAssignmentReport(int month, int year) {
        return reportDao.getDeliveryAssignmentReport(month, year);
    }
}
