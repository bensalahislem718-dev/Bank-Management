package ui;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.sql.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import com.sun.net.httpserver.*;
import bank.*;
import dao.*;
import database.DBConnection;
import service.*;

public class WebServer {
    // logged-in users: session token -> client id
    static final Map<String, String> sessions = new HashMap<>();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 8080), 0);
        server.createContext("/", WebServer::handle);
        server.start();
        System.out.println("Open http://localhost:8080");
    }

    static void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        boolean post = ex.getRequestMethod().equals("POST");
        try {
            if (path.equals("/")) file(ex, "index.html", "text/html");
            else if (path.equals("/dashboard.html")) file(ex, "dashboard.html", "text/html");
            else if (path.equals("/style.css")) file(ex, "style.css", "text/css");
            else if (path.equals("/script.js")) file(ex, "script.js", "text/javascript");
            else if (path.equals("/register") && post) register(ex);
            else if (path.equals("/login") && post) login(ex);
            else if (path.equals("/logout") && post) {
                sessions.remove(token(ex));
                send(ex, 200, "text/plain", "Bye");
            }
            else if (path.equals("/me")) me(ex);
            else if (path.equals("/operation") && post) operation(ex);
            else send(ex, 404, "text/plain", "Not found");
        } catch (SQLException e) {
            e.printStackTrace();
            send(ex, 400, "text/plain", e.getErrorCode() == 1 ? "This client or account already exists." : "Database error.");
        } catch (Exception e) {
            send(ex, 400, "text/plain", e.getMessage() == null ? "Request failed." : e.getMessage());
        }
    }

    static void register(HttpExchange ex) throws Exception {
        Map<String, String> data = readForm(ex);
        String password = data.getOrDefault("password", "");
        if (password.length() < 8) throw new IllegalArgumentException("Password: 8 characters or more.");

        Client c = new Client(data.get("id"), data.get("last_name"), data.get("first_name"),
                data.get("phone"), data.get("address"), data.get("email"));
        new ClientDAO().save(c);

        AccountService accounts = new AccountService();
        AccountDAO accountDAO = new AccountDAO();
        accountDAO.loadInto(accounts, new client_service());
        int n = accounts.nextId();
        accountDAO.save(new account(n, "BTE-" + n, 0, "savings", c));

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String stored = Base64.getEncoder().encodeToString(salt) + ":" + hash(password, salt);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("INSERT INTO web_users VALUES (?, ?)")) {
            ps.setString(1, c.getId());
            ps.setString(2, stored);
            ps.executeUpdate();
        }
        send(ex, 200, "text/plain", "Account BTE-" + n + " created. You can now log in.");
    }

    static void login(HttpExchange ex) throws Exception {
        Map<String, String> data = readForm(ex);
        boolean ok = false;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT password_hash FROM web_users WHERE client_id = ?")) {
            ps.setString(1, data.get("id"));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String[] p = rs.getString(1).split(":");
                    ok = hash(data.getOrDefault("password", ""), Base64.getDecoder().decode(p[0])).equals(p[1]);
                }
            }
        }
        if (!ok) throw new IllegalArgumentException("Wrong identity number or password.");

        String token = UUID.randomUUID().toString();
        sessions.put(token, data.get("id"));
        ex.getResponseHeaders().add("Set-Cookie", "session=" + token + "; HttpOnly; SameSite=Strict; Path=/");
        send(ex, 200, "text/plain", "OK");
    }

    static AccountService loadAccounts() throws Exception {
        client_service clients = new client_service();
        for (Client c : new ClientDAO().findAll()) clients.add(c);
        AccountService accounts = new AccountService();
        new AccountDAO().loadInto(accounts, clients);
        return accounts;
    }

    static void me(HttpExchange ex) throws Exception {
        String id = sessions.get(token(ex));
        if (id == null) { send(ex, 401, "text/plain", "Please log in."); return; }

        StringBuilder text = new StringBuilder();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT acc_number, balance FROM accounts WHERE client_id = ? ORDER BY account_id")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    text.append(rs.getString(1)).append(" : ").append(rs.getDouble(2)).append(" TND\n");
            }
        }
        send(ex, 200, "text/plain", text.toString());
    }

    static void operation(HttpExchange ex) throws Exception {
        String id = sessions.get(token(ex));
        if (id == null) { send(ex, 401, "text/plain", "Please log in."); return; }
        Map<String, String> data = readForm(ex);

        AccountService accounts = loadAccounts();
        account a = accounts.find(data.get("account"));
        if (a == null || !a.getOwner().getId().equals(id))
            throw new IllegalArgumentException("This is not one of your accounts.");

        double amount = Double.parseDouble(data.get("amount"));
        if (!Double.isFinite(amount)) throw new IllegalArgumentException("Invalid amount!");

        BankService bank = new BankService();
        String type = data.get("type");
        account to = null;
        if ("deposit".equals(type)) bank.deposit(a, amount);
        else if ("withdraw".equals(type)) bank.withdraw(a, amount);
        else if ("transfer".equals(type)) {
            to = accounts.find(data.get("to"));
            if (to == null) throw new IllegalArgumentException("Destination account not found.");
            bank.transfer(a, to, amount);
        } else throw new IllegalArgumentException("Unknown operation.");

        transaction t = bank.getHistory().get(0);
        if (to == null) new AccountDAO().saveOperation(t, a);
        else new AccountDAO().saveOperation(t, a, to);
        send(ex, 200, "text/plain", "Done!");
    }

    static String hash(String password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120000, 256);
        byte[] h = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        return Base64.getEncoder().encodeToString(h);
    }

    static String token(HttpExchange ex) {
        String cookies = ex.getRequestHeaders().getFirst("Cookie");
        if (cookies != null)
            for (String c : cookies.split("; "))
                if (c.startsWith("session=")) return c.substring(8);
        return "";
    }

    static Map<String, String> readForm(HttpExchange ex) throws IOException {
        Map<String, String> data = new HashMap<>();
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        for (String pair : body.split("&")) {
            String[] p = pair.split("=", 2);
            if (p.length == 2) data.put(p[0], URLDecoder.decode(p[1], StandardCharsets.UTF_8));
        }
        return data;
    }

    static void file(HttpExchange ex, String name, String type) throws IOException {
        send(ex, 200, type, Files.readString(Path.of("web", name)));
    }

    static void send(HttpExchange ex, int status, String type, String text) throws IOException {
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type + "; charset=UTF-8");
        ex.sendResponseHeaders(status, body.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(body);
        }
    }
}