package dao;

import java.sql.*;
import bank.*;
import database.DBConnection;
import service.*;

public class AccountDAO {
	public void delete(String number) throws SQLException {
	    try (Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement("DELETE FROM accounts WHERE acc_number = ?")) {
	        ps.setString(1, number);
	        ps.executeUpdate();
	    }
	}
    public void save(account a) throws SQLException {
        String sql = "INSERT INTO accounts (acc_number, account_id, balance, acc_type, client_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getAccountnumber());
            ps.setInt(2, a.getAccountId());
            ps.setDouble(3, a.getBalance());
            ps.setString(4, a.getAccountType());
            ps.setString(5, a.getOwner().getId());
            ps.executeUpdate();
        }
    }

    // balances and history are saved together, or not at all
    public void saveOperation(transaction t, account... list) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement up = con.prepareStatement(
                         "UPDATE accounts SET balance = ? WHERE acc_number = ?");
                 PreparedStatement in = con.prepareStatement(
                         "INSERT INTO transactions (type, amount, source, destination, trans_date) VALUES (?, ?, ?, ?, ?)")) {
                for (account a : list) {
                    up.setDouble(1, a.getBalance());
                    up.setString(2, a.getAccountnumber());
                    up.executeUpdate();
                }
                in.setString(1, t.getType());
                in.setDouble(2, t.getAmount());
                in.setString(3, t.getSource());
                in.setString(4, t.getDestination());
                in.setTimestamp(5, Timestamp.valueOf(t.getDate()));
                in.executeUpdate();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public void loadInto(AccountService accounts, client_service clients) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM accounts")) {
            while (rs.next()) {
                accounts.add(new account(rs.getInt("account_id"), rs.getString("acc_number"),
                        rs.getDouble("balance"), rs.getString("acc_type"),
                        clients.find(rs.getString("client_id"))));
            }
        }
    }
}