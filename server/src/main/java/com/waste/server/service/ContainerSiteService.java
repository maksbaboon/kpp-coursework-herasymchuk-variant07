package com.waste.server.service;

import com.waste.server.dao.ContainerSiteDao;
import com.waste.server.model.ContainerSite;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class ContainerSiteService {
    private static final Logger LOG = Logger.getLogger(ContainerSiteService.class.getName());
    private final ContainerSiteDao dao = new ContainerSiteDao();

    public ContainerSite add(ContainerSite site) throws SQLException {
        validate(site);
        ContainerSite created = dao.add(site);
        LOG.info("Додано контейнерний майданчик id=" + created.getId() + ", code=" + created.getCode());
        return created;
    }

    public List<ContainerSite> getAll() throws SQLException {
        return dao.getAll();
    }

    public ContainerSite getById(long id) throws SQLException {
        ContainerSite site = dao.getById(id);
        if (site == null) {
            throw new IllegalArgumentException("Контейнерний майданчик з id=" + id + " не знайдено");
        }
        return site;
    }

    public void update(ContainerSite site) throws SQLException {
        if (site.getId() == null) {
            throw new IllegalArgumentException("Не вказано id майданчика для оновлення");
        }
        validate(site);
        if (!dao.update(site)) {
            throw new IllegalArgumentException("Контейнерний майданчик з id=" + site.getId() + " не існує");
        }
        LOG.info("Оновлено контейнерний майданчик id=" + site.getId());
    }

    public void delete(long id) throws SQLException {
        if (!dao.delete(id)) {
            throw new IllegalArgumentException("Контейнерний майданчик з id=" + id + " не знайдено");
        }
        LOG.info("Видалено контейнерний майданчик id=" + id);
    }

    private void validate(ContainerSite site) {
        if (site == null) {
            throw new IllegalArgumentException("Дані майданчика відсутні");
        }
        if (site.getCode() == null || site.getCode().isBlank()) {
            throw new IllegalArgumentException("Код майданчика не може бути порожнім");
        }
        if (site.getAddress() == null || site.getAddress().isBlank()) {
            throw new IllegalArgumentException("Адреса майданчика не може бути порожньою");
        }
        if (site.getDistrict() == null || site.getDistrict().isBlank()) {
            throw new IllegalArgumentException("Район майданчика не може бути порожнім");
        }
        if (site.getContainersCount() <= 0) {
            throw new IllegalArgumentException("Кількість контейнерів має бути більшою за 0");
        }
    }
}