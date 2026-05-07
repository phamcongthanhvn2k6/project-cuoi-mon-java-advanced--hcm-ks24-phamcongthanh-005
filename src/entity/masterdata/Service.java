package entity.masterdata;

import java.math.BigDecimal;

public class Service {
    private int serviceId;
    private String name;
    private String description;
    private BigDecimal unitPrice; // Dùng BigDecimal để đảm bảo chính xác tuyệt đối cho tiền tệ

    public Service() {
    }

    public Service(int serviceId, String name, String description, BigDecimal unitPrice) {
        this.serviceId = serviceId;
        this.name = name;
        this.description = description;
        this.unitPrice = unitPrice;
    }

    public int getServiceId() { return serviceId; }
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    @Override
    public String toString() {
        return String.format("Service [ID: %d | Name: %s | Price: %,.0f VND]",
                serviceId, name, unitPrice);
    }
}