package com.waste.server.web;

import com.waste.server.model.RemovalRequest;
import com.waste.server.model.RequestState;
import com.waste.server.service.RemovalRequestService;
import com.waste.server.util.JsonUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/requests/*")
public class RemovalRequestServlet extends HttpServlet {
    private final RemovalRequestService service = new RemovalRequestService();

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
            RemovalRequest request = JsonUtil.readBody(req, RemovalRequest.class);
            RemovalRequest created = service.add(request);
            JsonUtil.writeJson(resp, HttpServletResponse.SC_CREATED, created);
        } catch (IllegalArgumentException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (SQLException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Помилка БД: " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        try {
            if (pathInfo != null && pathInfo.endsWith("/state")) {
                String[] parts = pathInfo.split("/");
                long id = Long.parseLong(parts[1]);
                @SuppressWarnings("unchecked")
                Map<String, String> body = JsonUtil.readBody(req, Map.class);
                RequestState target = RequestState.fromString(body.get("state"));
                service.transitionState(id, target);
                JsonUtil.writeJson(resp, HttpServletResponse.SC_OK, service.getById(id));
                return;
            }

            Long id = JsonUtil.parseIdFromPath(req);
            RemovalRequest request = JsonUtil.readBody(req, RemovalRequest.class);
            if (id != null) {
                request.setId(id);
            }
            service.update(request);
            JsonUtil.writeJson(resp, HttpServletResponse.SC_OK, service.getById(request.getId()));
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Некоректний шлях запиту");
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
                JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Вкажіть id заявки у URL");
                return;
            }
            service.delete(id);
            JsonUtil.writeJson(resp, HttpServletResponse.SC_OK, Map.of("deletedId", id));
        } catch (NumberFormatException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Некоректний формат id");
        } catch (IllegalArgumentException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (SQLException e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_CONFLICT, "Неможливо видалити заявку, на яку призначено виїзд");
        }
    }
}