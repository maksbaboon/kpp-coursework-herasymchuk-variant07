package com.waste.server.web;

import com.waste.server.model.Vehicle;
import com.waste.server.service.VehicleService;
import com.waste.server.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/vehicles/*")
public class VehicleServlet extends HttpServlet {
    private final VehicleService service = new VehicleService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = JsonUtil.parseIdFromPath(req);
            if (id == null) {
                JsonUtil.writeJson(resp, HttpServletResponse.SC_OK, service.getAll());
            } else {
                JsonUtil.writeJson(resp, HttpServletResponse.SC_OK, service.getById(id));
            }
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Некоректний формат id");
        } catch (IllegalArgumentException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (SQLException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Помилка БД: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Vehicle vehicle = JsonUtil.readBody(req, Vehicle.class);
            Vehicle created = service.add(vehicle);
            JsonUtil.writeJson(resp, HttpServletResponse.SC_CREATED, created);
        } catch (IllegalArgumentException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (SQLException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_CONFLICT, "Помилка збереження (можливо, дублікат держномера): " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = JsonUtil.parseIdFromPath(req);
            Vehicle vehicle = JsonUtil.readBody(req, Vehicle.class);
            if (id != null) {
                vehicle.setId(id);
            }
            service.update(vehicle);
            JsonUtil.writeJson(resp, HttpServletResponse.SC_OK, vehicle);
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Некоректний формат id");
        } catch (IllegalArgumentException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (SQLException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Помилка БД: " + e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = JsonUtil.parseIdFromPath(req);
            if (id == null) {
                JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Вкажіть id транспорту у URL");
                return;
            }
            service.delete(id);
            JsonUtil.writeJson(resp, HttpServletResponse.SC_OK, Map.of("deletedId", id));
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Некоректний формат id");
        } catch (IllegalArgumentException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (SQLException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_CONFLICT, "Неможливо видалити транспорт, який задіяний у виїздах");
        }
    }
}