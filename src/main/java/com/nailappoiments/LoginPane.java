package com.nailappoiments;

import com.nailappoiments.JdbcStorage;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.io.IOException;

public class LoginPane extends VBox {
    public interface LoginCallback { void onLogin(boolean success, boolean isAdmin, String name); }

    public LoginPane(JdbcStorage storage, String ds, LoginCallback callback) {
        setSpacing(10); setPadding(new Insets(20));
        TextField nameField = new TextField(); nameField.setPromptText("Numele tău");
        PasswordField passField = new PasswordField(); passField.setPromptText("Parolă (doar admin)");
        Button loginBtn = new Button("Login");

        loginBtn.setOnAction(e -> {
            String name = nameField.getText();
            if(name.equals("admin") && passField.getText().equals("admin123")) {
                callback.onLogin(true, true, "Admin");
            } else {
                try {
                    if(storage.accountExists(name, ds)) {
                        callback.onLogin(true, false, name);
                    } else {
                        showRegisterDialog(name, storage, ds, callback);
                    }
                } catch (IOException ex) { ex.printStackTrace(); }
            }
        });
        getChildren().addAll(new Label("Nail Salon Login"), nameField, passField, loginBtn);
    }

    private void showRegisterDialog(String name, JdbcStorage storage, String ds, LoginCallback callback) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Cont Nou");
        TextField phoneField = new TextField(); phoneField.setPromptText("Telefon");
        dialog.getDialogPane().setContent(new VBox(10, new Label("Telefon:"), phoneField));
        ButtonType registerType = new ButtonType("Înregistrare", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(registerType, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> btn == registerType ? phoneField.getText() : null);
        dialog.showAndWait().ifPresent(phone -> {
            try {
                storage.createClient(name, phone, ds);
                callback.onLogin(true, false, name);
            } catch (IOException ex) { ex.printStackTrace(); }
        });
    }

    public static class Main extends Application {
        @Override
        public void start(Stage stage) {
            String ds = "jdbc:mysql://localhost:3306/nail_salon_db?user=root&password=stefana2006";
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
}