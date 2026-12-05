package com.cybermonday.dao;

import java.sql.SQLException;

/**
 * Unchecked or checked wrapper for data access errors with diagnostic context.
 */
public class DAOException extends SQLException {

    public DAOException(String reason) {
        super(reason);
    }

    public DAOException(String reason, Throwable cause) {
        super(reason, cause);
    }
}
