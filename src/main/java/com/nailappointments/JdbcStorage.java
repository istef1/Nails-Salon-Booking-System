package com.nailappointments;

import java.sql.*;

/**
 * Gestionează operațiunile de persistență a datelor folosind JDBC pentru baza de date Cosmic Nails.
 * Include logica pentru inițializarea schemei, gestionarea clienților, procesarea programărilor
 * și calcularea statisticilor de business.
 *
 */
public class JdbcStorage {

    /**
     * Inițializează schema bazei de date prin crearea tabelelor 'clients' și 'appointments' dacă acestea nu există.
     * @param ds String-ul de conexiune (Data Source) către baza de date.
     * @throws Exception Dacă apar erori la executarea instrucțiunilor SQL.
     */
    public void initSchema(String ds) throws Exception {
        try (Connection conn = DriverManager.getConnection(ds); Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS clients (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(255) UNIQUE, " +
                    "phone VARCHAR(20), " +
                    "appointment_count INT DEFAULT 0)");

            st.execute("CREATE TABLE IF NOT EXISTS appointments (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "client_name VARCHAR(255), " +
                    "day VARCHAR(50), " +
                    "start_time TIME, " +
                    "status VARCHAR(50), " +
                    "image_path VARCHAR(512), " +
                    "keywords VARCHAR(255), " +
                    "ai_suggestion TEXT)");
        }
    }

    /**
     * Înregistrează un client nou în baza de date.
     * @param name Numele de utilizator al clientului.
     * @param phone Numărul de telefon al clientului.
     * @param ds String-ul de conexiune către baza de date.
     * @throws Exception Dacă inserarea eșuează sau numele există deja (UNIQUE constraint).
     */
    public void createClient(String name, String phone, String ds) throws Exception {
        try (Connection conn = DriverManager.getConnection(ds);
             PreparedStatement ps = conn.prepareStatement("INSERT INTO clients (name, phone) VALUES (?, ?)")) {
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.executeUpdate();
        }
    }

    /**
     * Verifică dacă un cont de client există deja pe baza numelui.
     * @param name Numele căutat.
     * @param ds String-ul de conexiune către baza de date.
     * @return true dacă numele este găsit, false altfel.
     * @throws Exception În caz de eroare la nivelul driver-ului JDBC.
     */
    public boolean accountExists(String name, String ds) throws Exception {
        try (Connection conn = DriverManager.getConnection(ds);
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM clients WHERE name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    /**
     * Calculează statistici pentru dashboard-ul Administratorului pe o anumită perioadă.
     * @param ds String-ul de conexiune către baza de date.
     * @param start Data de început a perioadei (yyyy-MM-dd).
     * @param end Data de sfârșit a perioadei (yyyy-MM-dd).
     * @param type Tipul de statistică cerut: 'COUNT' (nr. confirmate), 'SUM' (venit total) sau 'PENDING' (nr. cereri).
     * @return Valoarea întreagă reprezentând rezultatul calculului.
     * @throws Exception În caz de eroare SQL sau conversie de date.
     */
    public int getWeekStats(String ds, String start, String end, String type) throws Exception {
        String sql = "";
        if(type.equals("COUNT")) sql = "SELECT COUNT(*) FROM appointments WHERE day BETWEEN ? AND ? AND status='CONFIRMED'";
        if(type.equals("SUM")) sql = "SELECT SUM(CAST(NULLIF(image_path, '') AS UNSIGNED)) FROM appointments WHERE day BETWEEN ? AND ? AND status='CONFIRMED'";
        if(type.equals("PENDING")) sql = "SELECT COUNT(*) FROM appointments WHERE day BETWEEN ? AND ? AND status='PENDING'";

        try (Connection conn = DriverManager.getConnection(ds);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, start);
            ps.setString(2, end);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * Returnează numărul de vizite confirmate pentru un client pentru a calcula nivelul de loialitate.
     * @param name Numele clientului.
     * @param ds String-ul de conexiune către baza de date.
     * @return Numărul total de vizite confirmate.
     * @throws Exception Dacă interogarea SQL eșuează.
     */
    public int getLoyaltyPoints(String name, String ds) throws Exception {
        try (Connection conn = DriverManager.getConnection(ds);
             PreparedStatement ps = conn.prepareStatement("SELECT appointment_count FROM clients WHERE name=?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * Înregistrează o cerere nouă de programare sau eliberează un slot orar.
     * @param client Numele clientului care cere programarea sau 'Admin' pentru eliberarea unui slot.
     * @param day Data programării.
     * @param time Ora programării.
     * @param keywords Termeni cheie pentru modelul de unghii dorit.
     * @param img Calea către imaginea de referință.
     * @param ai Sugestia generată de asistentul AI.
     * @param ds String-ul de conexiune către baza de date.
     * @throws Exception Dacă apar erori la scrierea în tabelul 'appointments'.
     */
    public void requestAppointment(String client, String day, String time, String keywords, String img, String ai, String ds) throws Exception {
        String status = client.equals("Admin") ? AppointmentStatus.FREE.name() : AppointmentStatus.PENDING.name();
        try (Connection conn = DriverManager.getConnection(ds)) {
            PreparedStatement del = conn.prepareStatement("DELETE FROM appointments WHERE day=? AND start_time=?");
            del.setString(1, day);
            del.setString(2, time);
            del.executeUpdate();

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO appointments (client_name, day, start_time, status, keywords, image_path, ai_suggestion) VALUES (?,?,?,?,?,?,?)");
            ps.setString(1, client);
            ps.setString(2, day);
            ps.setString(3, time);
            ps.setString(4, status);
            ps.setString(5, keywords);
            ps.setString(6, img);
            ps.setString(7, ai);
            ps.executeUpdate();
        }
    }

    /**
     * Încarcă toate programările existente pentru a popula calendarul aplicației.
     * @param ds String-ul de conexiune către baza de date.
     * @return Un obiect {@link DataSnapshot} conținând toate programările sub formă de {@link TimetableEntry}.
     * @throws Exception Dacă interogarea SQL eșuează.
     */
    public DataSnapshot loadFullSnapshot(String ds) throws Exception {
        DataSnapshot snap = new DataSnapshot();
        try (Connection conn = DriverManager.getConnection(ds);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM appointments")) {
            while (rs.next()) {
                String rawTime = rs.getString("start_time");
                String formattedTime = (rawTime != null && rawTime.length() >= 5) ? rawTime.substring(0, 5) : rawTime;

                snap.getEntries().add(new TimetableEntry(
                        rs.getString("day"),
                        formattedTime,
                        AppointmentStatus.valueOf(rs.getString("status").toUpperCase()),
                        rs.getString("client_name"),
                        rs.getString("image_path"),
                        rs.getString("keywords"),
                        rs.getString("ai_suggestion")
                ));
            }
        }
        return snap;
    }

    /**
     * Aprobă o programare, setează prețul acesteia și actualizează sistemul de loialitate al clientului.
     * @param day Data programării.
     * @param time Ora programării.
     * @param client Numele clientului pentru care se confirmă programarea.
     * @param price Prețul final stabilit de Administrator.
     * @param ds String-ul de conexiune către baza de date.
     * @throws Exception În caz de erori SQL la actualizarea tabelelor 'appointments' sau 'clients'.
     */
    public void approveWithPrice(String day, String time, String client, String price, String ds) throws Exception {
        try (Connection conn = DriverManager.getConnection(ds)) {
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE appointments SET status='CONFIRMED', image_path=? WHERE day=? AND start_time=?"
            );
            ps.setString(1, price);
            ps.setString(2, day);
            ps.setString(3, time);
            ps.executeUpdate();

            PreparedStatement ps2 = conn.prepareStatement("UPDATE clients SET appointment_count = appointment_count + 1 WHERE name=?");
            ps2.setString(1, client);
            ps2.executeUpdate();
        }
    }
}