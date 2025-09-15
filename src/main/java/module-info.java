module todo.tutorials.campustransitapplicationui {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires jdk.jsobject;
    requires com.fasterxml.jackson.databind;
    requires java.net.http;

    requires tyrus.standalone.client;


    opens todo.tutorials.campustransitapplicationui.auth to javafx.fxml;
    opens todo.tutorials.campustransitapplicationui.booking to javafx.fxml;
    opens todo.tutorials.campustransitapplicationui.dashboard to javafx.fxml;
    opens todo.tutorials.campustransitapplicationui.user to javafx.fxml, javafx.base;
    opens todo.tutorials.campustransitapplicationui.driver to javafx.fxml, javafx.base;
    opens todo.tutorials.campustransitapplicationui.ride to javafx.fxml, javafx.base;
    opens todo.tutorials.campustransitapplicationui.payment to javafx.fxml, javafx.base;
    opens todo.tutorials.campustransitapplicationui.rating to javafx.fxml, javafx.base;
    opens todo.tutorials.campustransitapplicationui to javafx.fxml;
    exports todo.tutorials.campustransitapplicationui;

}