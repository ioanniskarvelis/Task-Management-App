module com.example.taskmanagement {
    requires javafx.controls;
    requires com.google.gson;

    exports com.example.taskmanagement;
    exports com.example.taskmanagement.components;

    // Allow Gson reflective access to model classes
    opens com.example.taskmanagement.models to com.google.gson;
}