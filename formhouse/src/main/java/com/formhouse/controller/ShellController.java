package com.formhouse.controller;

import com.formhouse.config.Session;
import com.formhouse.config.Settings;
import com.formhouse.dao.FeeDao;
import com.formhouse.dao.StudentDao;
import com.formhouse.model.Student;
import com.formhouse.model.User;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class ShellController {

    @FXML private Label schoolNameLabel;
    @FXML private Label sessionLabel;
    @FXML private Label welcomeLabel;
    @FXML private Label studentsCountLabel;
    @FXML private Label unpaidCountLabel;
    @FXML private Label dbPathLabel;
    @FXML private StackPane contentArea;
    @FXML private VBox deskPane;
    @FXML private VBox studentsPane;
    @FXML private TableView<Student> studentTable;
    @FXML private TableColumn<Student, String> colAdmission;
    @FXML private TableColumn<Student, String> colFirstName;
    @FXML private TableColumn<Student, String> colLastName;
    @FXML private TableColumn<Student, String> colClass;
    @FXML private TableColumn<Student, String> colStatus;

    @FXML
    private void initialize() {
        schoolNameLabel.setText(Settings.schoolName());
        sessionLabel.setText(Settings.academicYear() + " · Term " + Settings.currentTerm());
        dbPathLabel.setText(Settings.databasePath().toString());

        colAdmission.setCellValueFactory(new PropertyValueFactory<>("admissionNo"));
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colClass.setCellValueFactory(new PropertyValueFactory<>("className"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    public void setCurrentUser(User user) {
        Session.setUser(user);
        welcomeLabel.setText(user.getUsername() + " · " + user.getRole());
        refreshDeskStats();
        showDesk();
    }

    private void refreshDeskStats() {
        studentsCountLabel.setText(String.valueOf(StudentDao.countActive()));
        if (unpaidCountLabel != null) {
            double unpaid = FeeDao.totalUnpaid(Settings.currentTerm(), Settings.academicYear());
            unpaidCountLabel.setText(String.format("GHS %.0f", unpaid));
        }
    }

    @FXML
    private void showDesk() {
        refreshDeskStats();
        showEmbedded(deskPane);
    }

    @FXML
    private void showStudents() {
        studentTable.setItems(FXCollections.observableArrayList(StudentDao.getActive()));
        showEmbedded(studentsPane);
    }

    @FXML
    private void showAttendance() {
        loadModule("/fxml/attendance.fxml");
    }

    @FXML
    private void showGrades() {
        loadModule("/fxml/grades.fxml");
    }

    @FXML
    private void showFees() {
        loadModule("/fxml/fees.fxml");
    }

    private void showEmbedded(VBox pane) {
        deskPane.setVisible(pane == deskPane);
        deskPane.setManaged(pane == deskPane);
        studentsPane.setVisible(pane == studentsPane);
        studentsPane.setManaged(pane == studentsPane);
        contentArea.getChildren().setAll(pane);
    }

    private void loadModule(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Object controller = loader.getController();
            if (controller instanceof AttendanceController ac) {
                ac.setCurrentUser(Session.getUser());
            } else if (controller instanceof GradeController gc) {
                gc.setCurrentUser(Session.getUser());
            } else if (controller instanceof FeeController fc) {
                fc.setCurrentUser(Session.getUser());
            }
            deskPane.setVisible(false);
            deskPane.setManaged(false);
            studentsPane.setVisible(false);
            studentsPane.setManaged(false);
            contentArea.getChildren().setAll(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {
        Session.clear();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();
            javafx.stage.Stage stage = (javafx.stage.Stage) welcomeLabel.getScene().getWindow();
            javafx.scene.Scene scene = new javafx.scene.Scene(root, 1100, 720);
            scene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Formhouse");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
