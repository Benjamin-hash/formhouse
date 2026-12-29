package com.formhouse.controller;

import com.formhouse.config.Settings;
import com.formhouse.dao.ClassDao;
import com.formhouse.dao.GradeDao;
import com.formhouse.dao.SubjectDao;
import com.formhouse.model.GradeRecord;
import com.formhouse.model.SchoolClass;
import com.formhouse.model.User;
import com.formhouse.service.GradeCalculator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.util.converter.DoubleStringConverter;

public class GradeController {

    @FXML private ChoiceBox<SchoolClass> classChoice;
    @FXML private ChoiceBox<SubjectDao.Subject> subjectChoice;
    @FXML private ChoiceBox<Integer> termChoice;
    @FXML private TableView<GradeRecord> table;
    @FXML private TableColumn<GradeRecord, String> colName;
    @FXML private TableColumn<GradeRecord, Double> colClass;
    @FXML private TableColumn<GradeRecord, Double> colExam;
    @FXML private TableColumn<GradeRecord, Double> colTotal;
    @FXML private Label msgLabel;

    private User currentUser;
    private final ObservableList<GradeRecord> rows = FXCollections.observableArrayList();

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    @FXML
    private void initialize() {
        classChoice.setItems(FXCollections.observableArrayList(ClassDao.getAll()));
        subjectChoice.setItems(FXCollections.observableArrayList(SubjectDao.getAll()));
        termChoice.setItems(FXCollections.observableArrayList(1, 2, 3));
        termChoice.setValue(Settings.currentTerm());
        if (!classChoice.getItems().isEmpty()) {
            classChoice.getSelectionModel().selectFirst();
        }
        if (!subjectChoice.getItems().isEmpty()) {
            subjectChoice.getSelectionModel().selectFirst();
        }

        colName.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        colClass.setCellValueFactory(cd -> cd.getValue().classScoreProperty().asObject());
        colExam.setCellValueFactory(cd -> cd.getValue().examScoreProperty().asObject());
        colTotal.setCellValueFactory(cd -> cd.getValue().totalScoreProperty().asObject());

        colClass.setCellFactory(TextFieldTableCell.forTableColumn(new DoubleStringConverter()));
        colExam.setCellFactory(TextFieldTableCell.forTableColumn(new DoubleStringConverter()));

        colClass.setOnEditCommit(e -> {
            double v = clamp(e.getNewValue(), 0, GradeCalculator.CLASS_MAX);
            e.getRowValue().setClassScore(v);
            table.refresh();
        });
        colExam.setOnEditCommit(e -> {
            double v = clamp(e.getNewValue(), 0, GradeCalculator.EXAM_MAX);
            e.getRowValue().setExamScore(v);
            table.refresh();
        });

        table.setEditable(true);
        table.setItems(rows);

        classChoice.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> load());
        subjectChoice.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> load());
        termChoice.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> load());
        load();
    }

    private static double clamp(Double value, double min, double max) {
        if (value == null || value.isNaN()) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }

    private void load() {
        SchoolClass c = classChoice.getValue();
        SubjectDao.Subject s = subjectChoice.getValue();
        Integer t = termChoice.getValue();
        if (c == null || s == null || t == null) {
            rows.clear();
            return;
        }
        rows.setAll(GradeDao.forClassSubject(c.getId(), s.id, t, Settings.academicYear()));
        msgLabel.setText("");
    }

    @FXML
    private void handleSave() {
        if (currentUser == null) {
            msgLabel.setText("Not signed in.");
            return;
        }
        SubjectDao.Subject s = subjectChoice.getValue();
        Integer t = termChoice.getValue();
        if (s == null || t == null) {
            msgLabel.setText("Choose class, subject and term.");
            return;
        }

        String year = Settings.academicYear();
        for (GradeRecord r : rows) {
            GradeDao.save(
                    r.getStudentId(),
                    s.id,
                    t,
                    year,
                    r.getClassScore(),
                    r.getExamScore(),
                    currentUser.getId()
            );
        }
        msgLabel.setText("Saved " + rows.size() + " grade(s).");
        load();
    }
}
