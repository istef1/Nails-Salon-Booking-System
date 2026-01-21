package com.nailappointments;

import javafx.geometry.*;
import javafx.scene.canvas.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;

public class LoginPane extends StackPane {

    public interface LoginCallback {
        void onLogin(boolean success, boolean isAdmin, String name);
    }

    public LoginPane(JdbcStorage storage, String ds, LoginCallback callback) {
        Canvas canvas = new Canvas(1000, 800);
        drawConstellations(canvas);

        VBox overlay = new VBox();
        overlay.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 100%, #0B0B15 0%, #16213E 100%);");

        VBox glassCard = new VBox(25);
        glassCard.setAlignment(Pos.CENTER);
        glassCard.setPadding(new Insets(40));
        glassCard.setMaxSize(380, 500);
        glassCard.setStyle("-fx-background-color: rgba(255, 255, 255, 0.07); " +
                "-fx-background-radius: 30; " +
                "-fx-border-color: rgba(255, 255, 255, 0.2); " +
                "-fx-border-width: 1.5; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 30, 0, 0, 0);");

        Label title = new Label("Nails Booking");
        title.setFont(Font.font("Orbitron", FontWeight.BOLD, 35));
        title.setTextFill(Color.WHITE);
        title.setStyle("-fx-effect: dropshadow(three-pass-box, #00D4FF, 15, 0.5, 0, 0);");

        Label subtitle = new Label("Timisoara Salon");
        subtitle.setTextFill(Color.LIGHTBLUE);
        subtitle.setFont(Font.font("System", 14));

        TextField nameField = new TextField();
        nameField.setPromptText("Enter your name...");
        nameField.setStyle("-fx-background-color: rgba(0,0,0,0.3); -fx-text-fill: white; -fx-background-radius: 15; -fx-padding: 12;");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password...");
        passField.setStyle("-fx-background-color: rgba(0,0,0,0.3); -fx-text-fill: white; -fx-background-radius: 15; -fx-padding: 12;");

        Button loginBtn = new Button("LOG IN");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setPrefHeight(45);
        loginBtn.setStyle("-fx-background-color: linear-gradient(to right, #6A11CB, #2575FC); " +
                "-fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 15; -fx-cursor: hand;");

        loginBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.equalsIgnoreCase("admin") && passField.getText().equals("admin123")) {
                callback.onLogin(true, true, "Admin");
            } else if (!name.isEmpty()) {
                try {
                    if (storage.accountExists(name, ds)) {
                        callback.onLogin(true, false, name);
                    } else {
                        showRegister(name, storage, ds, callback);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        glassCard.getChildren().addAll(title, subtitle, nameField, passField, loginBtn);
        getChildren().addAll(overlay, canvas, glassCard);
    }

    private void drawConstellations(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.WHITE);
        java.util.Random r = new java.util.Random();
        for(int i = 0; i < 200; i++) {
            gc.fillOval(r.nextInt(1000), r.nextInt(800), r.nextDouble() * 3, r.nextDouble() * 3);
        }
    }

    private void showRegister(String name, JdbcStorage storage, String ds, LoginCallback cb) {
        Dialog<String> d = new Dialog<>();
        d.setTitle("Register Client");
        d.setHeaderText("Welcome, " + name + "! Please enter your phone number.");

        TextField p = new TextField();
        p.setPromptText("07xx xxx xxx");

        VBox vb = new VBox(10, new Label("Phone Number:"), p);
        vb.setPadding(new Insets(20));
        d.getDialogPane().setContent(vb);

        ButtonType b = new ButtonType("REGISTER", ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(b, ButtonType.CANCEL);

        d.setResultConverter(bt -> bt == b ? p.getText() : null);

        d.showAndWait().ifPresent(phone -> {
            try {
                storage.createClient(name, phone, ds);
                cb.onLogin(true, false, name);
            } catch(Exception ex){
                ex.printStackTrace();
            }
        });
    }
}