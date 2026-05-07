package service.masterdata;

import dao.masterdata.RoomDAO;
import entity.masterdata.Room;
import java.util.List;

public class RoomService {
    private final RoomDAO roomDAO;

    public RoomService() {
        this.roomDAO = new RoomDAO();
    }

    public List<Room> findAll() {
        return roomDAO.getAllRooms();
    }

    public Room findById(int id) {
        return roomDAO.getRoomById(id);
    }

    public List<Room> findByName(String name) {
        return roomDAO.searchByName(name);
    }

    public boolean create(Room room) {
        // Có thể thêm logic kiểm tra trùng tên ở đây
        return roomDAO.addRoom(room);
    }

    public boolean update(Room room) {
        return roomDAO.updateRoom(room);
    }

    public boolean delete(int id) {
        return roomDAO.deleteRoom(id);
    }
}