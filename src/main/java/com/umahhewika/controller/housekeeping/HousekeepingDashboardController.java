package com.umahhewika.controller.housekeeping;

import com.umahhewika.App;
import com.umahhewika.util.Session;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class HousekeepingDashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    public void initialize() {
        if (Session.isLoggedIn()) {
            // Sesuaikan getter nama dengan yang ada di class Pengguna (misal getNamaLengkap() atau getNama())
            welcomeLabel.setText("Halo, " + Session.getUser().getNamaLengkap());
        }
    }

    @FXML
    private void handleLogout() {
        try {
            Session.clear();
            App.setRoot("auth/login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}