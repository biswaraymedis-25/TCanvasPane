package javafx.rx_view_tables;

import javafx.rx_view_tables.db.DBConnection;
import db.DBService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;

import java.sql.*;

public class MainController {

    @FXML
    private ListView<String> tableListView;

    @FXML
    private TableView<ObservableList<String>> dataTableView;

    private DBService dbService;

    @FXML

    public void initialize() {
        try {
            Connection conn = DBConnection.getConnection();
            dbService = new DBService(conn);

            ObservableList<String> tables = dbService.getAllTableNames();
            tableListView.setItems(tables);

            // Load table data when selected
            tableListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    try {
                        loadTableData(newVal);
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTableData(String tableName) throws SQLException {
        dataTableView.getColumns().clear();
        dataTableView.getItems().clear();

        ResultSet rs = dbService.getTableData(tableName);
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();

        // Set column headers
        for (int i = 1; i <= columnCount; i++) {
            final int colIndex = i - 1;
            TableColumn<ObservableList<String>, String> col = new TableColumn<>(metaData.getColumnName(i));
            col.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().get(colIndex)));
            dataTableView.getColumns().add(col);
        }

        // Fill rows
        while (rs.next()) {
            ObservableList<String> row = FXCollections.observableArrayList();
            for (int i = 1; i <= columnCount; i++) {
                row.add(rs.getString(i));
            }
            dataTableView.getItems().add(row);
        }
    }
}
