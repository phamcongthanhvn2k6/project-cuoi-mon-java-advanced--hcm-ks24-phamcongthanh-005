package service.masterdata;

import dao.masterdata.EquipmentDAO;
import entity.masterdata.Equipment;
import java.util.List;

public class EquipmentService {
    private final EquipmentDAO equipmentDAO;

    public EquipmentService() {
        this.equipmentDAO = new EquipmentDAO();
    }

    public List<Equipment> findAll() {
        return equipmentDAO.getAllEquipments();
    }

    public Equipment findById(int id) {
        return equipmentDAO.getEquipmentById(id);
    }

    public boolean create(Equipment eq) {
        return equipmentDAO.addEquipment(eq);
    }

    public boolean update(Equipment eq) {
        return equipmentDAO.updateEquipment(eq);
    }

    public boolean delete(int id) {
        return equipmentDAO.deleteEquipment(id);
    }
}
