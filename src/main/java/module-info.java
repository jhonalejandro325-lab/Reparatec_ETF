module cl.duoc.reparatec {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;              // JDBC: Connection, PreparedStatement, ResultSet
    requires mysql.connector.j;     // el driver de MySQL (módulo automático del jar mysql-connector-j)

    // FXMLLoader entra por reflexión a los atributos @FXML de los controladores
    opens cl.duoc.reparatec.controller to javafx.fxml;

    exports cl.duoc.reparatec;
}
