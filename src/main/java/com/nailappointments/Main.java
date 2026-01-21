package com.nailappointments;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    private static Main instance;
    private Stage primaryStage;
    private JdbcStorage storage;
    private final String ds = "jdbc:mysql://localhost:3306/nail_salon?user=root&password=stefana2006";

    public static Main getInstance() { return instance; }

    @Override
    public void start(Stage stage) {
        instance = this;
        this.primaryStage = stage;
        this.storage = new JdbcStorage();

        try {
            storage.initSchema(ds);
        } catch (Exception e) {
            System.err.println("Eroare la conectarea cu baza de date: " + e.getMessage());
            e.printStackTrace();
        }

        showLogin();
    }

    /**
     * Încarcă ecranul de Login cu tema Cosmic Galaxy.
     */
    public void showLogin() {
        LoginPane login = new LoginPane(storage, ds, (success, isAdmin, name) -> {
            if (success) {
                showMainApp(isAdmin, name);
            }
        });

        primaryStage.setScene(new Scene(login, 1000, 800));
        primaryStage.setTitle("Nails Appointments");
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    /**
     * Încarcă Dashboard-ul principal (Calendar, Statistici, Loyalty).
     */
    public void showMainApp(boolean isAdmin, String name) {
        ScheduleView view = new ScheduleView(storage, ds, isAdmin, name, this::showLogin);

        primaryStage.setScene(new Scene(view, 1300, 850));
        primaryStage.setTitle("Cosmic Nails Management - " + (isAdmin ? "Admin Console" : "Client Dashboard"));
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}