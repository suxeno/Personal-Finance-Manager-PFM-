package com.pfm.util;

import javafx.scene.control.Alert;

public class LocalNotifier implements Notifier {

    @Override
    public void showInfo(String title, String message) {
        showAlert(Alert.AlertType.INFORMATION, title, message);
    }

    @Override
    public void showWarning(String title, String message) {
        showAlert(Alert.AlertType.WARNING, title, message);
    }

    @Override
    public void showError(String title, String message) {
        showAlert(Alert.AlertType.ERROR, title, message);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
}
