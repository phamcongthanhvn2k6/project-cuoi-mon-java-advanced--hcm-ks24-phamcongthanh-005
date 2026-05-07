package service.masterdata;

import dao.masterdata.ServiceDAO;
import entity.masterdata.Service;
import java.util.List;

public class ServiceService {
    private final ServiceDAO serviceDAO = new ServiceDAO();

    public List<Service> findAll() {
        return serviceDAO.getAllServices();
    }

    public Service findById(int id) {
        return serviceDAO.getServiceById(id);
    }

    public boolean create(Service s) {
        return serviceDAO.addService(s);
    }

    public boolean update(Service s) {
        return serviceDAO.updateService(s);
    }

    public boolean delete(int id) {
        return serviceDAO.deleteService(id);
    }
}
