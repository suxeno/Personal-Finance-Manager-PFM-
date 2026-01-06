package com.pfm.util;

public interface Notifier {
    void showInfo(String title, String message);

    void showWarning(String title, String message);

    void showError(String title, String message);
}
