package dao;

import java.sql.*;
import java.util.*;
import bank.*;
import database.DBConnection;

public class ClientDAO {

    public void save(Client c) throws SQLException {
        String sql = "INSERT INTO clients (id, last_name, first_name, phone, address, email) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getId());
            ps.setString(2, c.getLast_name());
            ps.setString(3, c.getFirst_name());
            ps.setString(4, c.getPhone());
            ps.setString(5, c.getAddress());
            ps.setString(6, c.getEmail());
            ps.executeUpdate();
        }
    }

    public List<Client> findAll()
            throws SQLException, exceptionid, exceptionphone, exceptionmail, formatexception {
        List<Client> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM clients")) {
            while (rs.next()) {
                list.add(new Client(rs.getString("id"), rs.getString("last_name"),
                        rs.getString("first_name"), rs.getString("phone"),
                        rs.getString("address"), rs.getString("email")));
            }
        }
        return list;
    }
    public void delete(String id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM clients WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }
    public void update(Client c) throws SQLException {
        String sql = "UPDATE clients SET phone = ?, address = ?, email = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getPhone());
            ps.setString(2, c.getAddress());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getId());
            ps.executeUpdate();
        }
    }
}
