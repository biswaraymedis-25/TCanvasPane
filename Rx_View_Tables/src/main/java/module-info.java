module javafx.rx_view_tables {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens javafx.rx_view_tables to javafx.fxml;
    exports javafx.rx_view_tables;
}