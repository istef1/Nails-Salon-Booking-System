package com.nailappoiments;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        String ds = "jdbc:mysql://localhost:3306/nail_salon_db?user=root&password=PAROLA_TA";
        JdbcStorage storage = new JdbcStorage();

        LoginPane login = new LoginPane(storage, ds, (success, isAdmin, name) -> {
            // Aici vei deschide ScheduleView (pe care o vei adapta similar)
            System.out.println("Logat ca: " + name + " Admin: " + isAdmin);
        });

        stage.setScene(new Scene(login, 400, 300));
        stage.show();
    }
    public static void main(String[] args) { launch(args); }
}
