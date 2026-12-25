package dao;

import java.sql.*;
import java.util.*;
import bank.transaction;
import database.DBConnection;

public class TransactionDAO {
    public List<transaction> findAll() throws SQLException {
        List<transaction> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM transactions ORDER BY id")) {
            while (rs.next()) {
                list.add(new transaction(rs.getString("type"), rs.getDouble("amount"),
                        rs.getString("source"), rs.getString("destination"),
                        rs.getTimestamp("trans_date").toLocalDateTime()));
            }
        }
        return list;
    }
}
