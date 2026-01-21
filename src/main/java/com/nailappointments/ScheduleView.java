package com.nailappointments;

import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import java.io.File;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

public class ScheduleView extends HBox {
    private final JdbcStorage storage;
    private final String ds, user;
    private final boolean isAdmin;
    private final VBox calendarContainer = new VBox(20);
    private final String[] HOURS = {"09:00", "11:00", "13:00", "15:00", "17:00"};
    private LocalDate currentWeekStart = LocalDate.now().with(java.time.DayOfWeek.MONDAY);

    public ScheduleView(JdbcStorage storage, String ds, boolean isAdmin, String name, Runnable logoutAction) {
        this.storage = storage; this.ds = ds; this.isAdmin = isAdmin; this.user = name;

        this.setPadding(new Insets(20));
        this.setSpacing(25);
        this.setStyle("-fx-background-color: #F0F4F8;");

        VBox sidebar = new VBox(25);
        sidebar.setPrefWidth(300);
        sidebar.setPadding(new Insets(25));
        sidebar.setStyle("-fx-background-color: white; -fx-background-radius: 25; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 15, 0, 0, 0);");

        Button btnLogout = new Button("🚪 LOG OUT");
        btnLogout.setMaxWidth(Double.MAX_VALUE);
        btnLogout.setStyle("-fx-background-color: linear-gradient(to right, #FF4B2B, #FF416C); -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 12;");
        btnLogout.setOnAction(e -> logoutAction.run());

        if (!isAdmin) {
            VBox loyaltyBox = new VBox(12);
            loyaltyBox.setStyle("-fx-background-color: #F8FAFF; -fx-padding: 15; -fx-background-radius: 15;");
            Label loyaltyTitle = new Label("✨ Loyalty Points");
            loyaltyTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #4A90E2;");

            int points = 0;
            try { points = storage.getLoyaltyPoints(user, ds); } catch (Exception e) { e.printStackTrace(); }

            ProgressBar pb = new ProgressBar((double) points / 10);
            pb.setMaxWidth(Double.MAX_VALUE);
            pb.setStyle("-fx-accent: #6A11CB;");

            Label pbText = new Label(points + "/10 visits to 100% Discount!");
            pbText.setStyle("-fx-font-size: 11px;");

            loyaltyBox.getChildren().addAll(loyaltyTitle, pb, pbText);
            sidebar.getChildren().add(loyaltyBox);
        }

        VBox prices = new VBox(15);
        prices.getChildren().add(new Label("💎 List of Prices"));
        String[][] treatments = {{"Classic Manicure", "80 RON"}, {"Gel Extensions", "150 RON"}, {"Semi-permanent", "100 RON"}};
        for(String[] item : treatments) {
            HBox row = new HBox();
            Label n = new Label(item[0]); Label p = new Label(item[1]);
            p.setStyle("-fx-font-weight: bold; -fx-text-fill: #2575FC;");
            Region s = new Region(); HBox.setHgrow(s, Priority.ALWAYS);
            row.getChildren().addAll(n, s, p);
            prices.getChildren().add(row);
        }

        sidebar.getChildren().addAll(btnLogout, new Separator(), prices);

        if (isAdmin) {
            updateStatsBar();
        }

        calendarContainer.getChildren().add(createCalendarHeader());
        HBox.setHgrow(calendarContainer, Priority.ALWAYS);
        this.getChildren().addAll(calendarContainer, sidebar);
        refresh();
    }

    private void updateStatsBar() {
        if (!calendarContainer.getChildren().isEmpty() && calendarContainer.getChildren().get(0) instanceof HBox) {
            calendarContainer.getChildren().remove(0);
        }
        String start = currentWeekStart.toString();
        String end = currentWeekStart.plusDays(6).toString();
        try {
            int total = storage.getWeekStats(ds, start, end, "COUNT");
            int revenue = storage.getWeekStats(ds, start, end, "SUM");
            int pending = storage.getWeekStats(ds, start, end, "PENDING");

            HBox statsBar = new HBox(40);
            statsBar.setAlignment(Pos.CENTER);
            statsBar.setStyle("-fx-background-color: #16213E; -fx-padding: 20; -fx-background-radius: 20;");
            statsBar.getChildren().addAll(
                    createStat("Orders this Week", String.valueOf(total), "#00D4FF"),
                    createStat("Pending Actions", String.valueOf(pending), "#FFD700"),
                    createStat("Weekly Revenue", revenue + " RON", "#00FF7F")
            );
            calendarContainer.getChildren().add(0, statsBar);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private HBox createCalendarHeader() {
        HBox nav = new HBox(20); nav.setAlignment(Pos.CENTER_LEFT);
        Button btnPrev = new Button("<"); btnPrev.setOnAction(e -> { currentWeekStart = currentWeekStart.minusWeeks(1); refresh(); });
        Button btnNext = new Button(">"); btnNext.setOnAction(e -> { currentWeekStart = currentWeekStart.plusWeeks(1); refresh(); });
        Label month = new Label(currentWeekStart.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + currentWeekStart.getYear());
        month.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1A1A1B;");
        nav.getChildren().addAll(btnPrev, btnNext, month);
        return nav;
    }

    private VBox createStat(String title, String val, String color) {
        VBox v = new VBox(5); v.setAlignment(Pos.CENTER);
        Label t = new Label(title); t.setTextFill(Color.web("#AAAAAA")); t.setStyle("-fx-font-size: 12px;");
        Label vL = new Label(val); vL.setTextFill(Color.web(color)); vL.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        v.getChildren().addAll(t, vL);
        return v;
    }

    public void refresh() {
        if(calendarContainer.getChildren().size() > (isAdmin ? 2 : 1)) {
            calendarContainer.getChildren().remove(calendarContainer.getChildren().size()-1);
        }
        if(isAdmin) updateStatsBar();

        GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(10);
        for (int i = 0; i < 7; i++) {
            LocalDate d = currentWeekStart.plusDays(i);
            Label dayLabel = new Label(d.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + d.getDayOfMonth());
            dayLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #5F6368;");
            grid.add(dayLabel, i + 1, 0);
        }

        try {
            DataSnapshot snap = storage.loadFullSnapshot(ds);
            for (int h = 0; h < HOURS.length; h++) {
                grid.add(new Label(HOURS[h]), 0, h + 1);
                for (int d = 0; d < 7; d++) {
                    String date = currentWeekStart.plusDays(d).toString();
                    String time = HOURS[h];
                    TimetableEntry entry = snap.getEntries().stream()
                            .filter(e -> e.getDay().equals(date) && e.getStartTime().equals(time))
                            .findFirst().orElse(null);
                    grid.add(createCell(date, time, entry), d + 1, h + 1);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        calendarContainer.getChildren().add(grid);
    }

    private StackPane createCell(String date, String time, TimetableEntry e) {
        StackPane cell = new StackPane();
        cell.setPrefSize(140, 80);
        cell.setStyle("-fx-border-color: #E8EAED; -fx-border-width: 0.5; -fx-background-radius: 8;");
        Button btn = new Button();
        btn.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        AppointmentStatus s = (e == null) ? AppointmentStatus.CLOSED : e.getStatus();
        boolean isOwner = e != null && e.getClientName().equals(user);

        switch (s) {
            case FREE:
                btn.setText("AVAILABLE");
                btn.setStyle("-fx-background-color: #E8F0FE; -fx-text-fill: #1967D2; -fx-background-radius: 8;");
                if(!isAdmin) btn.setOnAction(ev -> showBookingDialog(date, time));
                break;
            case PENDING:
                btn.setText("PENDING");
                btn.setStyle("-fx-background-color: #FEF7E0; -fx-text-fill: #E37400; -fx-background-radius: 8;");
                if(isAdmin) btn.setOnAction(ev -> showAdminApproval(e));
                else if(isOwner) btn.setOnAction(ev -> showInfoDialog(e));
                break;
            case CONFIRMED:
                if (isAdmin || isOwner) {
                    btn.setText("BOOKED\n" + e.getImagePath() + " RON");
                    btn.setOnAction(ev -> showInfoDialog(e));
                } else {
                    btn.setText("BOOKED");
                }
                btn.setStyle("-fx-background-color: #E6F4EA; -fx-text-fill: #137333; -fx-background-radius: 8; -fx-font-weight: bold;");
                break;
            case CLOSED:
                btn.setStyle("-fx-background-color: transparent;");
                if(isAdmin) btn.setOnAction(ev -> handleAdminAction(date, time, "FREE"));
                break;
        }
        cell.getChildren().add(btn);
        return cell;
    }

    private void handleAdminAction(String date, String time, String status) {
        try {
            storage.requestAppointment("Admin", date, time, "", "", status, ds);
            refresh();
        } catch(Exception ex) {
            ex.printStackTrace();
        }
    }

    private void showInfoDialog(TimetableEntry e) {
        Dialog<Void> d = new Dialog<>();
        d.setTitle("Appointment Details");

        VBox vb = new VBox(10);
        vb.setPadding(new Insets(20));

        Hyperlink pinLink = new Hyperlink("✨ View Inspiration Board");
        pinLink.setOnAction(ev -> Main.getInstance().getHostServices().showDocument(AIService.getPinterestLink(e.getKeywords())));

        vb.getChildren().addAll(
                new Label("Date: " + e.getDay() + " @ " + e.getStartTime()),
                new Label("Client: " + e.getClientName()),
                new Label("Model: " + e.getKeywords()),
                pinLink,
                new Label("AI Advice: " + e.getAiSuggestion()),
                new Label("Price: " + e.getImagePath() + " RON")
        );

        d.getDialogPane().setContent(vb);
        d.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        d.showAndWait();
    }

    private void showBookingDialog(String date, String time) {
        Dialog<ButtonType> d = new Dialog<>(); d.setTitle("Appointment Design");
        VBox vb = new VBox(15); vb.setPadding(new Insets(20));
        TextField kw = new TextField(); kw.setPromptText("Describe your style keywords...");
        Hyperlink pin = new Hyperlink("✨ Match Inspiration on Pinterest");
        pin.setOnAction(e -> Main.getInstance().getHostServices().showDocument(AIService.getPinterestLink(kw.getText())));
        Button ai = new Button("🚀 AI Hand Shape Analysis"); Label res = new Label("AI Suggestion: -");
        ai.setOnAction(e -> { File f = new FileChooser().showOpenDialog(null); if(f!=null) res.setText(AIService.analyzeHandAndSuggestStyle(f.getAbsolutePath())); });
        vb.getChildren().addAll(new Label(date + " @ " + time), new Label("Your Model Vision:"), kw, pin, new Separator(), ai, res);
        d.getDialogPane().setContent(vb); d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        d.showAndWait().ifPresent(b -> {
            if(b == ButtonType.OK) {
                try { storage.requestAppointment(user, date, time, kw.getText(), "TBD", res.getText(), ds); refresh(); }
                catch(Exception ex){ex.printStackTrace();}
            }
        });
    }

    private void showAdminApproval(TimetableEntry e) {
        Dialog<String> d = new Dialog<>();
        d.setTitle("Review Appointment");

        VBox vb = new VBox(12);
        vb.setPadding(new Insets(20));

        TextField pField = new TextField();
        pField.setPromptText("Enter Price (RON)");

        Button btnPinterest = new Button("🔍 View Pinterest Inspiration");
        btnPinterest.setStyle("-fx-background-color: #E60023; -fx-text-fill: white; -fx-font-weight: bold;");
        btnPinterest.setOnAction(ev -> {
            Main.getInstance().getHostServices().showDocument(AIService.getPinterestLink(e.getKeywords()));
        });

        vb.getChildren().addAll(
                new Label("👤 Client: " + e.getClientName()),
                new Label("💅 Requested Model: " + e.getKeywords()),
                new Label("🤖 AI Advice: " + e.getAiSuggestion()),
                btnPinterest,
                new Separator(),
                new Label("💰 Set Price for this service:"),
                pField
        );

        d.getDialogPane().setContent(vb);
        ButtonType acc = new ButtonType("ACCEPT", ButtonBar.ButtonData.OK_DONE);
        ButtonType rej = new ButtonType("REJECT", ButtonBar.ButtonData.CANCEL_CLOSE);
        d.getDialogPane().getButtonTypes().addAll(acc, rej, ButtonType.CLOSE);

        d.setResultConverter(btn -> {
            if (btn == acc) return pField.getText();
            if (btn == rej) return "REJECT";
            return null;
        });

        d.showAndWait().ifPresent(result -> {
            try {
                if (result.equals("REJECT")) {
                    storage.requestAppointment("Admin", e.getDay(), e.getStartTime(), "", "", "FREE", ds);
                } else if (!result.isEmpty()) {
                    storage.approveWithPrice(e.getDay(), e.getStartTime(), e.getClientName(), result, ds);
                }
                refresh();
            } catch (Exception ex) { ex.printStackTrace(); }
        });
    }
}