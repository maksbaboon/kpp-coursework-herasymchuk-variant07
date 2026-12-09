package com.waste.server.service;

import com.waste.server.dao.RemovalRequestDao;
import com.waste.server.dao.TripDao;
import com.waste.server.dao.VehicleDao;
import com.waste.server.model.Trip;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class TripService {
    private static final Logger LOG = Logger.getLogger(TripService.class.getName());

    private final TripDao tripDao = new TripDao();
    private final RemovalRequestDao requestDao = new RemovalRequestDao();
    private final VehicleDao vehicleDao = new VehicleDao();

    public Trip add(Trip trip) throws SQLException {
        validate(trip);
        requireParentRecordsExist(trip.getRequestId(), trip.getVehicleId());
        Trip created = tripDao.add(trip);
        LOG.info("Створено виїзд id=" + created.getId() + " для заявки id=" + trip.getRequestId());
        return created;
    }

    public List<Trip> getAll() throws SQLException {
        return tripDao.getAll();
    }

    public Trip getById(long id) throws SQLException {
        Trip trip = tripDao.getById(id);
        if (trip == null) {
            throw new IllegalArgumentException("Виїзд з id=" + id + " не знайдено");
        }
        return trip;
    }

    public void update(Trip trip) throws SQLException {
        if (trip == null || trip.getId() == null) {
            throw new IllegalArgumentException("Не вказано id виїзду для оновлення");
        }
        validate(trip);
        requireParentRecordsExist(trip.getRequestId(), trip.getVehicleId());
        if (!tripDao.update(trip)) {
            throw new IllegalArgumentException("Виїзд з id=" + trip.getId() + " не існує");
        }
        LOG.info("Оновлено виїзд id=" + trip.getId());
    }

    public void delete(long id) throws SQLException {
        if (!tripDao.delete(id)) {
            throw new IllegalArgumentException("Виїзд з id=" + id + " не знайдено");
        }
        LOG.info("Видалено виїзд id=" + id);
    }

    private void validate(Trip trip) {
        if (trip == null) {
            throw new IllegalArgumentException("Дані виїзду відсутні");
        }
        if (trip.getScheduledDate() == null || trip.getScheduledDate().isBlank()) {
            throw new IllegalArgumentException("Дата виїзду не може бути порожньою");
        }
        if (trip.getDriverName() == null || trip.getDriverName().isBlank()) {
            throw new IllegalArgumentException("ПІБ водія не може бути порожнім");
        }
    }

    private void requireParentRecordsExist(long requestId, long vehicleId) throws SQLException {
        if (requestDao.getById(requestId) == null) {
            throw new IllegalArgumentException("Заявку з id=" + requestId + " не знайдено");
        }
        if (vehicleDao.getById(vehicleId) == null) {
            throw new IllegalArgumentException("Транспортний засіб з id=" + vehicleId + " не знайдено");
        }
    }
}