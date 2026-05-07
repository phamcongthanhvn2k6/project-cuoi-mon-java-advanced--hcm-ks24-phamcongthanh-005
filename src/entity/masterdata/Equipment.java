package entity.masterdata;

import entity.enums.EquipmentStatus;

public class Equipment {
    private int equipmentId;
    private String name;
    private int totalQuantity;
    private int availableQuantity;
    private EquipmentStatus status;

    public Equipment() {
    }

    public Equipment(int equipmentId, String name, int totalQuantity, int availableQuantity, EquipmentStatus status) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
        this.status = status;
    }

    // Getters
    public int getEquipmentId() { return equipmentId; }
    public String getName() { return name; }
    public int getTotalQuantity() { return totalQuantity; }
    public int getAvailableQuantity() { return availableQuantity; }
    public EquipmentStatus getStatus() { return status; }

    // Setters
    public void setEquipmentId(int equipmentId) { this.equipmentId = equipmentId; }
    public void setName(String name) { this.name = name; }
    public void setTotalQuantity(int totalQuantity) { this.totalQuantity = totalQuantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }
    public void setStatus(EquipmentStatus status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("Equipment [ID: %d | Name: %s | Available: %d/%d]",
                equipmentId, name, availableQuantity, totalQuantity);
    }
}