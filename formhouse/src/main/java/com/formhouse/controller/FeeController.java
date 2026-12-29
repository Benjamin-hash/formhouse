package com.formhouse.controller;

import com.formhouse.config.Settings;
import com.formhouse.dao.FeeDao;
import com.formhouse.model.User;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;

public class FeeController {

    @FXML private ChoiceBox<Integer> termChoice;
    @FXML private TableView<FeeDao.FeeRow> table;
    @FXML private TableColumn<FeeDao.FeeRow, String> colName;
    @FXML private TableColumn<FeeDao.FeeRow, String> colClass;
    @FXML private TableColumn<FeeDao.FeeRow, Double> colDue;
    @FXML private TableColumn<FeeDao.FeeRow, Double> colPaid;
    @FXML private TableColumn<FeeDao.FeeRow, String> colStatus;
    @FXML private Label msgLabel;
    @FXML private Label unpaidLabel;

    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    @FXML
    private void initialize() {
        termChoice.setItems(FXCollections.observableArrayList(1, 2, 3));
        termChoice.setValue(Settings.currentTerm());

        colName.setCellValueFactory(cd ->
                new javafx.beans.property.SimpleStringProperty(cd.getValue().studentName));
        colClass.setCellValueFactory(cd ->
                new javafx.beans.property.SimpleStringProperty(
                        cd.getValue().className == null ? "" : cd.getValue().className));
        colDue.setCellValueFactory(cd ->
                new javafx.beans.property.SimpleObjectProperty<>(cd.getValue().amountDue));
        colPaid.setCellValueFactory(cd ->
                new javafx.beans.property.SimpleObjectProperty<>(cd.getValue().amountPaid));
        colStatus.setCellValueFactory(cd ->
                new javafx.beans.property.SimpleStringProperty(cd.getValue().status));

        termChoice.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> load());
        load();
    }

    private void load() {
        Integer term = termChoice.getValue();
        if (term == null) {
            return;
        }
        String year = Settings.academicYear();
        table.setItems(FXCollections.observableArrayList(FeeDao.list(term, year)));
        unpaidLabel.setText(String.format("Unpaid balance: GHS %.2f", FeeDao.totalUnpaid(term, year)));
        msgLabel.setText("");
    }

    @FXML
    private void handleGenerate() {
        Integer term = termChoice.getValue();
        if (term == null) {
            return;
        }
        int n = FeeDao.generateBills(term, Settings.academicYear());
        msgLabel.setText(n == 0
                ? "No new bills (already generated or no fee structures)."
                : n + " new bill(s) created.");
        load();
    }

    @FXML
    private void handlePayment() {
        if (currentUser == null) {
            msgLabel.setText("Not signed in.");
            return;
        }
        FeeDao.FeeRow row = table.getSelectionModel().getSelectedItem();
        if (row == null) {
            msgLabel.setText("Select a row first.");
            return;
        }
        if ("PAID".equals(row.status)) {
            msgLabel.setText("This bill is already paid in full.");
            return;
        }

        double remaining = row.amountDue - row.amountPaid;
        TextInputDialog dialog = new TextInputDialog(String.format("%.2f", remaining));
        dialog.setTitle("Record payment");
        dialog.setHeaderText(row.studentName + " — remaining GHS " + String.format("%.2f", remaining));
        dialog.setContentText("Amount (GHS):");
        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) {
            return;
        }
        try {
            double amount = Double.parseDouble(result.get().trim());
            if (amount <= 0) {
                msgLabel.setText("Amount must be greater than zero.");
                return;
            }
            if (amount > remaining + 0.001) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setHeaderText("Amount is higher than the balance");
                alert.setContentText("Remaining is GHS " + String.format("%.2f", remaining));
                alert.showAndWait();
                return;
            }
            FeeDao.recordPayment(row.feeId, amount, currentUser.getId());
            msgLabel.setText("Payment of GHS " + String.format("%.2f", amount) + " recorded.");
            load();
        } catch (NumberFormatException e) {
            msgLabel.setText("Enter a valid number.");
        }
    }
}
