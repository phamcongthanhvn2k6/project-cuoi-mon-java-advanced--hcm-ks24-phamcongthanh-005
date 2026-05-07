package entity.masterdata;

import entity.enums.RoomStatus;

public class Room {
    private int roomId;
    private String name;
    private int capacity;
    private String location;
    private String fixedEquipment;
    private RoomStatus status;

    public Room() {
    }

    public Room(int roomId, String name, int capacity, String location, String fixedEquipment, RoomStatus status) {
        this.roomId = roomId;
        this.name = name;
        this.capacity = capacity;
        this.location = location;
        this.fixedEquipment = fixedEquipment;
        this.status = status;
    }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getFixedEquipment() { return fixedEquipment; }
    public void setFixedEquipment(String fixedEquipment) { this.fixedEquipment = fixedEquipment; }

    public RoomStatus getStatus() { return status; }
    public void setStatus(RoomStatus status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("Room [ID: %d | Name: %s | Capacity: %d | Status: %s]",
                roomId, name, capacity, status);
    }
}