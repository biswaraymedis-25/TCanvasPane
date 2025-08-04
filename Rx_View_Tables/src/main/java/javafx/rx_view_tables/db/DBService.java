package db;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.util.List;

public class DBService {
    private final Connection conn;

    public DBService(Connection connection) {
        this.conn = connection;
    }

    public ObservableList<String> getAllTableNames() throws SQLException {
        ObservableList<String> tables = FXCollections.observableArrayList();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%';");

        while (rs.next()) {
            tables.add(rs.getString("name"));
        }
        return tables;
    }


    public ResultSet getTableData(String tableName) throws SQLException {
        Statement stmt = conn.createStatement();
        return stmt.executeQuery("SELECT * FROM " + tableName);
    }

    public ResultSetMetaData getTableMetaData(String tableName) throws SQLException {
        ResultSet rs = getTableData(tableName);
        return rs.getMetaData();
    }
}
