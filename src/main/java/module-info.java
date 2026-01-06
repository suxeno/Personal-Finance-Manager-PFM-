module com.pfm {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    // Open models to Gson for reflection-based serialization
    opens com.pfm.model to com.google.gson, javafx.base;
    
    // Open UI to JavaFX for FXML loading
    opens com.pfm.ui to javafx.fxml, javafx.graphics;
    
    exports com.pfm.ui;
    exports com.pfm.model;
    exports com.pfm.service;
}
