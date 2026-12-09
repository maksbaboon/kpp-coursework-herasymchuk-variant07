package com.waste.server.service;

import com.waste.server.dao.ContainerSiteDao;
import com.waste.server.dao.RemovalRequestDao;
import com.waste.server.model.RemovalRequest;
import com.waste.server.model.RequestState;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Logger;

public class RemovalRequestService {
    private static final Logger LOG = Logger.getLogger(RemovalRequestService.class.getName());
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final RemovalRequestDao requestDao = new RemovalRequestDao();
    private final ContainerSiteDao siteDao = new ContainerSiteDao();

    public static boolean isAllowedTransition(RequestState from, RequestState to) {
        if (from == null || to == null) {
            return false;
        }
        return (from == RequestState.CREATED && to == RequestState.PLANNED)
            || (from == RequestState.PLANNED && to == RequestState.IN_PROGRESS)
            || (from == RequestState.IN_PROGRESS && to == RequestState.COMPLETED);
    }

    public RemovalRequest add(RemovalRequest req) throws SQLException {
        if (req == null) {
            throw new IllegalArgumentException("Дані заявки відсутні");
        }
        requireSiteExists(req.getSiteId());

        double index = PriorityCalculator.calculate(
            req.getFillLevel(), req.getSanitaryRisk(), req.getOverdueScore()
        );
        req.setIntegralIndex(index);
        req.setState(RequestState.CREATED);

        if (req.getCreatedAt() == null || req.getCreatedAt().isBlank()) {
            req.setCreatedAt(LocalDateTime.now().format(FORMATTER));
        }

        RemovalRequest created = requestDao.add(req);
        LOG.info("Створено заявку id=" + created.getId() + ", state=CREATED, I=" + index);
        return created;
    }

    public List<RemovalRequest> getAll() throws SQLException {
        return requestDao.getAll();
    }

    public RemovalRequest getById(long id) throws SQLException {
        RemovalRequest req = requestDao.getById(id);
        if (req == null) {
            throw new IllegalArgumentException("Заявку з id=" + id + " не знайдено");
        }
        return req;
    }

    public void update(RemovalRequest req) throws SQLException {
        if (req == null || req.getId() == null) {
            throw new IllegalArgumentException("Не вказано id заявки для оновлення");
        }
        requireSiteExists(req.getSiteId());

        double index = PriorityCalculator.calculate(
            req.getFillLevel(), req.getSanitaryRisk(), req.getOverdueScore()
        );
        req.setIntegralIndex(index);

        if (req.getCreatedAt() == null || req.getCreatedAt().isBlank()) {
            req.setCreatedAt(LocalDateTime.now().format(FORMATTER));
        }
        if (!requestDao.update(req)) {
            throw new IllegalArgumentException("Заявку з id=" + req.getId() + " не існує");
        }
        LOG.info("Оновлено параметри заявки id=" + req.getId() + ", новий I=" + index);
    }

    public void transitionState(long id, RequestState targetState) throws SQLException {
        RemovalRequest current = getById(id);
        if (!isAllowedTransition(current.getState(), targetState)) {
            LOG.warning("Заборонений перехід стану заявки id=" + id + ": " + current.getState() + " -> " + targetState);
            throw new IllegalArgumentException(
                "Недопустимий перехід стану: " + current.getState().getDisplayName()
                + " -> " + targetState.getDisplayName()
            );
        }
        requestDao.updateState(id, targetState);
        LOG.info("Змінено стан заявки id=" + id + ": " + current.getState() + " -> " + targetState);
    }

    public void delete(long id) throws SQLException {
        if (!requestDao.delete(id)) {
            throw new IllegalArgumentException("Заявку з id=" + id + " не знайдено");
        }
        LOG.info("Видалено заявку id=" + id);
    }

    private void requireSiteExists(long siteId) throws SQLException {
        if (siteDao.getById(siteId) == null) {
            throw new IllegalArgumentException("Контейнерний майданчик з id=" + siteId + " не існує");
        }
    }
}