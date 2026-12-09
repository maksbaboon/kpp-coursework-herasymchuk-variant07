package com.waste.server.service;

import com.waste.server.dao.VehicleDao;
import com.waste.server.model.Vehicle;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class VehicleService {
    private static final Logger LOG = Logger.getLogger(VehicleService.class.getName());
    private final VehicleDao dao = new VehicleDao();

    public Vehicle add(Vehicle vehicle) throws SQLException {
        validate(vehicle);
        Vehicle created = dao.add(vehicle);
        LOG.info("Додано транспортний засіб id=" + created.getId() + ", plate=" + created.getPlateNumber());
        return created;
    }

    public List<Vehicle> getAll() throws SQLException {
        return dao.getAll();
    }

    public Vehicle getById(long id) throws SQLException {
        Vehicle vehicle = dao.getById(id);
        if (vehicle == null) {
            throw new IllegalArgumentException("Транспортний засіб з id=" + id + " не знайдено");
        }
        return vehicle;
    }

    public void update(Vehicle vehicle) throws SQLException {
        if (vehicle.getId() == null) {
            throw new IllegalArgumentException("Не вказано id транспорту для оновлення");
        }
        validate(vehicle);
        if (!dao.update(vehicle)) {
            throw new IllegalArgumentException("Транспортний засіб з id=" + vehicle.getId() + " не існує");
        }
        LOG.info("Оновлено транспортний засіб id=" + vehicle.getId());
    }

    public void delete(long id) throws SQLException {
        if (!dao.delete(id)) {
            throw new IllegalArgumentException("Транспортний засіб з id=" + id + " не знайдено");
        }
        LOG.info("Видалено транспортний засіб id=" + id);
    }

    private void validate(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Дані транспортного засобу відсутні");
        }
        if (vehicle.getPlateNumber() == null || vehicle.getPlateNumber().isBlank()) {
            throw new IllegalArgumentException("Державний номер не може бути порожнім");
        }
        if (vehicle.getModel() == null || vehicle.getModel().isBlank()) {
            throw new IllegalArgumentException("Модель транспорту не може бути порожньою");
        }
        if (vehicle.getCapacityM3() <= 0) {
            throw new IllegalArgumentException("Об'єм кузова має бути більшим за 0");
        }
    }
}