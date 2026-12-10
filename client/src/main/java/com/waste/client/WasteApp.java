package com.waste.client;

import com.waste.client.model.*;
import com.waste.client.net.ApiClient;
import com.waste.client.service.CsvImportTask;
import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class WasteApp extends Application {
    private final ApiClient api = new ApiClient();
    private final Label statusLabel = new Label("Готово до роботи");
    private final ProgressBar progressBar = new ProgressBar(0);

    private final ObservableList<ContainerSite> sitesData = FXCollections.observableArrayList();
    private final ObservableList<Vehicle> vehiclesData = FXCollections.observableArrayList();
    private final ObservableList<RemovalRequest> requestsData = FXCollections.observableArrayList();
    private final ObservableList<Trip> tripsData = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(
            buildSitesTab(),
            buildVehiclesTab(),
            buildRequestsTab(),
            buildTripsTab()
        );

        Button refreshAllBtn = new Button("Оновити всі дані з сервера");
        refreshAllBtn.setOnAction(e -> refreshAll());

        Button importCsvBtn = new Button("Імпорт майданчиків з CSV");
        importCsvBtn.setOnAction(e -> startCsvImport(stage, importCsvBtn));

        progressBar.setPrefWidth(180);
        progressBar.setVisible(false);

        HBox topBar = new HBox(10, refreshAllBtn, importCsvBtn, progressBar);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(8));

        HBox statusBar = new HBox(statusLabel);
        statusBar.setPadding(new Insets(6, 10, 6, 10));
        statusBar.setStyle("-fx-background-color: #efefef; -fx-border-color: #cccccc; -fx-border-width: 1 0 0 0;");

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(tabs);
        root.setBottom(statusBar);

        stage.setTitle("Інформаційна система планування вивезення відходів (Варіант 7)");
        stage.setScene(new Scene(root, 1060, 670));
        stage.show();

        refreshAll();
    }

    private void startCsvImport(Stage stage, Button importBtn) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Оберіть CSV-файл із контейнерними майданчиками");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV файли (*.csv)", "*.csv"));
        File file = chooser.showOpenDialog(stage);
        if (file == null) {
            return;
        }

        CsvImportTask task = new CsvImportTask(file, api);
        importBtn.setDisable(true);
        progressBar.setVisible(true);
        progressBar.progressProperty().bind(task.progressProperty());
        setStatus("Виконується фоновий імпорт CSV...");

        task.setOnSucceeded(e -> {
            progressBar.progressProperty().unbind();
            progressBar.setVisible(false);
            importBtn.setDisable(false);
            refreshAll();
            String result = task.getValue();
            setStatus("Фоновий імпорт CSV завершено");
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Результат імпорту CSV");
            info.setHeaderText(null);
            info.setContentText(result);
            info.showAndWait();
        });

        task.setOnFailed(e -> {
            progressBar.progressProperty().unbind();
            progressBar.setVisible(false);
            importBtn.setDisable(false);
            Throwable ex = task.getException();
            showError("Помилка фонового імпорту CSV", ex == null ? "Невідома помилка" : ex.getMessage());
        });

        Thread worker = new Thread(task, "csv-import-thread");
        worker.setDaemon(true);
        worker.start();
    }

    private void refreshAll() {
        try {
            sitesData.setAll(api.getSites());
            vehiclesData.setAll(api.getVehicles());
            requestsData.setAll(api.getRequests());
            tripsData.setAll(api.getTrips());
            setStatus("Дані успішно завантажено з сервера");
        } catch (Exception ex) {
            showError("Помилка з'єднання з сервером", ex.getMessage());
        }
    }

    // ==================== 1. МАЙДАНЧИКИ ====================
    private Tab buildSitesTab() {
        TableView<ContainerSite> table = new TableView<>(sitesData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ContainerSite, Long> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        TableColumn<ContainerSite, String> cCode = new TableColumn<>("Код");
        cCode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCode()));
        TableColumn<ContainerSite, String> cAddr = new TableColumn<>("Адреса");
        cAddr.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAddress()));
        TableColumn<ContainerSite, String> cDist = new TableColumn<>("Район");
        cDist.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDistrict()));
        TableColumn<ContainerSite, Integer> cCnt = new TableColumn<>("Контейнерів");
        cCnt.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getContainersCount()));
        table.getColumns().addAll(cId, cCode, cAddr, cDist, cCnt);

        TextField codeF = new TextField(); codeF.setPromptText("Код (CS-004)");
        TextField addrF = new TextField(); addrF.setPromptText("Адреса");
        TextField distF = new TextField(); distF.setPromptText("Район");
        TextField cntF = new TextField();  cntF.setPromptText("К-ть контейнерів");

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, sel) -> {
            if (sel != null) {
                codeF.setText(sel.getCode());
                addrF.setText(sel.getAddress());
                distF.setText(sel.getDistrict());
                cntF.setText(String.valueOf(sel.getContainersCount()));
            }
        });

        Button addBtn = new Button("Додати");
        addBtn.setOnAction(e -> {
            try {
                int count = parseIntField(cntF, "Кількість контейнерів");
                ContainerSite s = new ContainerSite(null, codeF.getText(), addrF.getText(), distF.getText(), count);
                api.addSite(s);
                refreshAll();
                setStatus("Додано майданчик " + s.getCode());
            } catch (Exception ex) {
                showError("Помилка додавання майданчика", ex.getMessage());
            }
        });

        Button updBtn = new Button("Оновити обраний");
        updBtn.setOnAction(e -> {
            ContainerSite sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Увага", "Оберіть рядок у таблиці"); return; }
            try {
                int count = parseIntField(cntF, "Кількість контейнерів");
                sel.setCode(codeF.getText());
                sel.setAddress(addrF.getText());
                sel.setDistrict(distF.getText());
                sel.setContainersCount(count);
                api.updateSite(sel);
                refreshAll();
                setStatus("Оновлено майданчик ID=" + sel.getId());
            } catch (Exception ex) {
                showError("Помилка оновлення майданчика", ex.getMessage());
            }
        });

        Button delBtn = new Button("Видалити");
        delBtn.setOnAction(e -> {
            ContainerSite sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Увага", "Оберіть рядок у таблиці"); return; }
            try {
                api.deleteSite(sel.getId());
                refreshAll();
                setStatus("Видалено майданчик ID=" + sel.getId());
            } catch (Exception ex) {
                showError("Помилка видалення майданчика", ex.getMessage());
            }
        });

        HBox form = new HBox(8, codeF, addrF, distF, cntF, addBtn, updBtn, delBtn);
        form.setPadding(new Insets(10));

        VBox box = new VBox(8, table, form);
        box.setPadding(new Insets(10));
        VBox.setVgrow(table, Priority.ALWAYS);
        return new Tab("Контейнерні майданчики", box);
    }

    // ==================== 2. ТРАНСПОРТ ====================
    private Tab buildVehiclesTab() {
        TableView<Vehicle> table = new TableView<>(vehiclesData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Vehicle, Long> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        TableColumn<Vehicle, String> cPlate = new TableColumn<>("Держномер");
        cPlate.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPlateNumber()));
        TableColumn<Vehicle, String> cModel = new TableColumn<>("Модель");
        cModel.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getModel()));
        TableColumn<Vehicle, Double> cCap = new TableColumn<>("Об'єм (м³)");
        cCap.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getCapacityM3()));
        table.getColumns().addAll(cId, cPlate, cModel, cCap);

        TextField plateF = new TextField(); plateF.setPromptText("Держномер (BI 1122 AA)");
        TextField modelF = new TextField(); modelF.setPromptText("Модель");
        TextField capF = new TextField();   capF.setPromptText("Об'єм м³");

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, sel) -> {
            if (sel != null) {
                plateF.setText(sel.getPlateNumber());
                modelF.setText(sel.getModel());
                capF.setText(String.valueOf(sel.getCapacityM3()));
            }
        });

        Button addBtn = new Button("Додати");
        addBtn.setOnAction(e -> {
            try {
                double cap = parseDoubleField(capF, "Об'єм кузова");
                Vehicle v = new Vehicle(null, plateF.getText(), modelF.getText(), cap);
                api.addVehicle(v);
                refreshAll();
                setStatus("Додано транспорт " + v.getPlateNumber());
            } catch (Exception ex) {
                showError("Помилка додавання транспорту", ex.getMessage());
            }
        });

        Button updBtn = new Button("Оновити обраний");
        updBtn.setOnAction(e -> {
            Vehicle sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Увага", "Оберіть рядок у таблиці"); return; }
            try {
                double cap = parseDoubleField(capF, "Об'єм кузова");
                sel.setPlateNumber(plateF.getText());
                sel.setModel(modelF.getText());
                sel.setCapacityM3(cap);
                api.updateVehicle(sel);
                refreshAll();
                setStatus("Оновлено транспорт ID=" + sel.getId());
            } catch (Exception ex) {
                showError("Помилка оновлення транспорту", ex.getMessage());
            }
        });

        Button delBtn = new Button("Видалити");
        delBtn.setOnAction(e -> {
            Vehicle sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Увага", "Оберіть рядок у таблиці"); return; }
            try {
                api.deleteVehicle(sel.getId());
                refreshAll();
                setStatus("Видалено транспорт ID=" + sel.getId());
            } catch (Exception ex) {
                showError("Помилка видалення транспорту", ex.getMessage());
            }
        });

        HBox form = new HBox(8, plateF, modelF, capF, addBtn, updBtn, delBtn);
        form.setPadding(new Insets(10));

        VBox box = new VBox(8, table, form);
        box.setPadding(new Insets(10));
        VBox.setVgrow(table, Priority.ALWAYS);
        return new Tab("Транспортні засоби", box);
    }

    // ==================== 3. ЗАЯВКИ (ЖИТТЄВИЙ ЦИКЛ + ПОКАЗНИК I) ====================
    private Tab buildRequestsTab() {
        TableView<RemovalRequest> table = new TableView<>(requestsData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<RemovalRequest, Long> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        TableColumn<RemovalRequest, Long> cSite = new TableColumn<>("ID майданчика");
        cSite.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getSiteId()));
        TableColumn<RemovalRequest, String> cState = new TableColumn<>("Стан");
        cState.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getState() == null ? "" : d.getValue().getState().toString()
        ));
        TableColumn<RemovalRequest, Double> cF1 = new TableColumn<>("Заповнення (F1)");
        cF1.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getFillLevel()));
        TableColumn<RemovalRequest, Double> cF2 = new TableColumn<>("Сан. ризик (F2)");
        cF2.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getSanitaryRisk()));
        TableColumn<RemovalRequest, Double> cF3 = new TableColumn<>("Прострочення (F3)");
        cF3.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getOverdueScore()));
        TableColumn<RemovalRequest, Double> cIdx = new TableColumn<>("Показник I");
        cIdx.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getIntegralIndex()));
        TableColumn<RemovalRequest, String> cDate = new TableColumn<>("Створено");
        cDate.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCreatedAt()));

        table.getColumns().addAll(cId, cSite, cState, cF1, cF2, cF3, cIdx, cDate);

        TextField siteIdF = new TextField(); siteIdF.setPromptText("ID майданчика");
        TextField f1F = new TextField();     f1F.setPromptText("F1 (0..100)");
        TextField f2F = new TextField();     f2F.setPromptText("F2 (0..100)");
        TextField f3F = new TextField();     f3F.setPromptText("F3 (0..100)");

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, sel) -> {
            if (sel != null) {
                siteIdF.setText(String.valueOf(sel.getSiteId()));
                f1F.setText(String.valueOf(sel.getFillLevel()));
                f2F.setText(String.valueOf(sel.getSanitaryRisk()));
                f3F.setText(String.valueOf(sel.getOverdueScore()));
            }
        });

        Button addBtn = new Button("Створити заявку");
        addBtn.setOnAction(e -> {
            try {
                long siteId = parseLongField(siteIdF, "ID майданчика");
                double f1 = parseDoubleField(f1F, "F1");
                double f2 = parseDoubleField(f2F, "F2");
                double f3 = parseDoubleField(f3F, "F3");

                RemovalRequest r = new RemovalRequest(
                    null, siteId, RequestState.CREATED, f1, f2, f3, 0.0, null
                );
                api.addRequest(r);
                refreshAll();
                setStatus("Створено нову заявку (стан: СТВОРЕНО)");
            } catch (Exception ex) {
                showError("Помилка створення заявки", ex.getMessage());
            }
        });

        Button updBtn = new Button("Перерахувати показник I");
        updBtn.setOnAction(e -> {
            RemovalRequest sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Увага", "Оберіть заявку в таблиці"); return; }
            try {
                sel.setSiteId(parseLongField(siteIdF, "ID майданчика"));
                sel.setFillLevel(parseDoubleField(f1F, "F1"));
                sel.setSanitaryRisk(parseDoubleField(f2F, "F2"));
                sel.setOverdueScore(parseDoubleField(f3F, "F3"));
                api.updateRequest(sel);
                refreshAll();
                setStatus("Оновлено параметри заявки ID=" + sel.getId());
            } catch (Exception ex) {
                showError("Помилка оновлення заявки", ex.getMessage());
            }
        });

        Button delBtn = new Button("Видалити");
        delBtn.setOnAction(e -> {
            RemovalRequest sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Увага", "Оберіть заявку в таблиці"); return; }
            try {
                api.deleteRequest(sel.getId());
                refreshAll();
                setStatus("Видалено заявку ID=" + sel.getId());
            } catch (Exception ex) {
                showError("Помилка видалення заявки", ex.getMessage());
            }
        });

        Button toPlannedBtn = new Button("-> ЗАПЛАНОВАНО");
        toPlannedBtn.setOnAction(e -> transitionSelectedRequest(table, RequestState.PLANNED));

        Button toProgressBtn = new Button("-> ВИКОНУЄТЬСЯ");
        toProgressBtn.setOnAction(e -> transitionSelectedRequest(table, RequestState.IN_PROGRESS));

        Button toCompletedBtn = new Button("-> ВИКОНАНО");
        toCompletedBtn.setOnAction(e -> transitionSelectedRequest(table, RequestState.COMPLETED));

        HBox crudForm = new HBox(8, siteIdF, f1F, f2F, f3F, addBtn, updBtn, delBtn);
        HBox stateBar = new HBox(8, new Label("Життєвий цикл:"), toPlannedBtn, toProgressBtn, toCompletedBtn);

        VBox box = new VBox(8, table, crudForm, stateBar);
        box.setPadding(new Insets(10));
        VBox.setVgrow(table, Priority.ALWAYS);
        return new Tab("Заявки на вивезення", box);
    }

    private void transitionSelectedRequest(TableView<RemovalRequest> table, RequestState target) {
        RemovalRequest sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showError("Увага", "Оберіть заявку в таблиці");
            return;
        }
        try {
            api.changeRequestState(sel.getId(), target);
            refreshAll();
            setStatus("Заявка ID=" + sel.getId() + " переведена у стан " + target.getDisplayName());
        } catch (Exception ex) {
            showError("Заборонений перехід стану", ex.getMessage());
        }
    }

    // ==================== 4. ВИЇЗДИ ====================
    private Tab buildTripsTab() {
        TableView<Trip> table = new TableView<>(tripsData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Trip, Long> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        TableColumn<Trip, Long> cReq = new TableColumn<>("ID заявки");
        cReq.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getRequestId()));
        TableColumn<Trip, Long> cVeh = new TableColumn<>("ID транспорту");
        cVeh.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getVehicleId()));
        TableColumn<Trip, String> cDate = new TableColumn<>("Дата виїзду");
        cDate.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getScheduledDate()));
        TableColumn<Trip, String> cDriver = new TableColumn<>("Водій");
        cDriver.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDriverName()));
        table.getColumns().addAll(cId, cReq, cVeh, cDate, cDriver);

        TextField reqIdF = new TextField();  reqIdF.setPromptText("ID заявки");
        TextField vehIdF = new TextField();  vehIdF.setPromptText("ID транспорту");
        TextField dateF = new TextField();   dateF.setPromptText("Дата (2026-12-10 09:00)");
        TextField driverF = new TextField(); driverF.setPromptText("ПІБ водія");

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, sel) -> {
            if (sel != null) {
                reqIdF.setText(String.valueOf(sel.getRequestId()));
                vehIdF.setText(String.valueOf(sel.getVehicleId()));
                dateF.setText(sel.getScheduledDate());
                driverF.setText(sel.getDriverName());
            }
        });

        Button addBtn = new Button("Призначити виїзд");
        addBtn.setOnAction(e -> {
            try {
                Trip t = new Trip(
                    null,
                    parseLongField(reqIdF, "ID заявки"),
                    parseLongField(vehIdF, "ID транспорту"),
                    dateF.getText(),
                    driverF.getText()
                );
                api.addTrip(t);
                refreshAll();
                setStatus("Призначено виїзд на заявку ID=" + t.getRequestId());
            } catch (Exception ex) {
                showError("Помилка створення виїзду", ex.getMessage());
            }
        });

        Button updBtn = new Button("Оновити обраний");
        updBtn.setOnAction(e -> {
            Trip sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Увага", "Оберіть виїзд у таблиці"); return; }
            try {
                sel.setRequestId(parseLongField(reqIdF, "ID заявки"));
                sel.setVehicleId(parseLongField(vehIdF, "ID транспорту"));
                sel.setScheduledDate(dateF.getText());
                sel.setDriverName(driverF.getText());
                api.updateTrip(sel);
                refreshAll();
                setStatus("Оновлено виїзд ID=" + sel.getId());
            } catch (Exception ex) {
                showError("Помилка оновлення виїзду", ex.getMessage());
            }
        });

        Button delBtn = new Button("Видалити");
        delBtn.setOnAction(e -> {
            Trip sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Увага", "Оберіть виїзд у таблиці"); return; }
            try {
                api.deleteTrip(sel.getId());
                refreshAll();
                setStatus("Видалено виїзд ID=" + sel.getId());
            } catch (Exception ex) {
                showError("Помилка видалення виїзду", ex.getMessage());
            }
        });

        HBox form = new HBox(8, reqIdF, vehIdF, dateF, driverF, addBtn, updBtn, delBtn);
        form.setPadding(new Insets(10));

        VBox box = new VBox(8, table, form);
        box.setPadding(new Insets(10));
        VBox.setVgrow(table, Priority.ALWAYS);
        return new Tab("Виїзди", box);
    }

    private long parseLongField(TextField field, String label) {
        String raw = field.getText() == null ? "" : field.getText().trim();
        if (raw.isEmpty()) {
            throw new IllegalArgumentException("Заповніть поле «" + label + "»");
        }
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле «" + label + "» має бути цілим числом");
        }
    }

    private int parseIntField(TextField field, String label) {
        String raw = field.getText() == null ? "" : field.getText().trim();
        if (raw.isEmpty()) {
            throw new IllegalArgumentException("Заповніть поле «" + label + "»");
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле «" + label + "» має бути цілим числом");
        }
    }

    private double parseDoubleField(TextField field, String label) {
        String raw = field.getText() == null ? "" : field.getText().trim().replace(',', '.');
        if (raw.isEmpty()) {
            throw new IllegalArgumentException("Заповніть поле «" + label + "»");
        }
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле «" + label + "» має бути числом");
        }
    }

    private void setStatus(String text) {
        statusLabel.setText(text);
    }

    private void showError(String title, String message) {
        setStatus("Помилка: " + message);
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}