package com.maoyu.maoyuchatlogger.database;

import java.sql.Connection;
import java.sql.SQLException;

public interface DatabaseConnection {
    void connect();
    Connection getConnection() throws SQLException;
    void close();
}