package com.formhouse.controller;

import com.formhouse.dao.AttendanceDao;
import com.formhouse.dao.ClassDao;
import com.formhouse.model.AttendanceRecord;
import com.formhouse.model.SchoolClass;
import com.formhouse.model.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;

public class AttendanceController {

    private static final Set<String> ALLOWED = Set.of("PRESENT", "ABSENT", "LATE");
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    @FXML private ChoiceBox<SchoolClass> classChoice;
    @FXML private DatePicker datePicker;
    @FXML private TableView<AttendanceRecord> table;
    @FXML private TableColumn<AttendanceRecord, String> colName;
    @FXML private TableColumn<AttendanceRecord, String> colNo;
    @FXML private TableColumn<AttendanceRecord, String> colStatus;
    @FXML private Label msgLabel;

    private User currentUser;
    private final ObservableList<AttendanceRecord> rows = FXCollections.observableArrayList();

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    @FXML
    private void initialize() {
        classChoice.setItems(FXCollections.observableArrayList(ClassDao.getAll()));
        if (!classChoice.getItems().isEmpty()) {
            classChoice.getSelectionModel().selectFirst();
        }
        datePicker.setValue(LocalDate.now());

        colName.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        colNo.setCellValueFactory(new PropertyValueFactory<>("admissionNo"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(ComboBoxTableCell.forTableColumn("PRESENT", "ABSENT", "LATE"));
        colStatus.setOnEditCommit(e -> {
            String v = e.getNewValue();
            if (v != null && ALLOWED.contains(v)) {
                e.getRowValue().setStatus(v);
            }
            table.refresh();
        });
        table.setEditable(true);
        table.setItems(rows);

        classChoice.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> load());
        datePicker.valueProperty().addListener((o, a, b) -> load());
        load();
    }

    private void load() {
        SchoolClass c = classChoice.getValue();
        LocalDate d = datePicker.getValue();
        if (c == null || d == null) {
            rows.clear();
            return;
        }
        rows.setAll(AttendanceDao.rosterForClass(c.getId(), d.format(ISO)));
        msgLabel.setText(rows.size() + " student(s) in class.");
    }

    @FXML
    private void handleSave() {
        if (currentUser == null) {
            msgLabel.setText("Not signed in.");
            return;
        }
        if (datePicker.getValue() == null) {
            msgLabel.setText("Pick a date.");
            return;
        }
        if (rows.isEmpty()) {
            msgLabel.setText("No students to save.");
            return;
        }
        String date = datePicker.getValue().format(ISO);
        for (AttendanceRecord r : rows) {
            String status = ALLOWED.contains(r.getStatus()) ? r.getStatus() : "PRESENT";
            AttendanceDao.save(r.getStudentId(), date, status, currentUser.getId());
        }
        msgLabel.setText("Attendance saved for " + rows.size() + " student(s).");
    }
}
