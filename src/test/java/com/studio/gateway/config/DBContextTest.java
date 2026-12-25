package com.studio.gateway.config;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DBContextTest {

    @Test
    void resolvePasswordThrowsWhenUnset() {
        String previous = System.getProperty("DB_PASS");
        try {
            System.clearProperty("DB_PASS");
            if (System.getenv("DB_PASS") != null) {
                return;
            }
            SQLException ex = assertThrows(SQLException.class, () -> DBContext.resolvePassword(new Properties()));
            assertTrue(ex.getMessage().contains("DB_PASS"));
        } finally {
            restoreProperty("DB_PASS", previous);
        }
    }

    @Test
    void resolvePasswordReadsFromLocalPropertiesIncludingEmptyString() throws SQLException {
        String previous = System.getProperty("DB_PASS");
        try {
            System.clearProperty("DB_PASS");
            if (System.getenv("DB_PASS") != null) {
                return;
            }
            Properties props = new Properties();
            props.setProperty("DB_PASS", "LocalSecret#1");
            assertEquals("LocalSecret#1", DBContext.resolvePassword(props));

            props.setProperty("DB_PASS", "");
            assertEquals("", DBContext.resolvePassword(props));
        } finally {
            restoreProperty("DB_PASS", previous);
        }
    }

    @Test
    void resolvePasswordPrefersSystemProperty() throws SQLException {
        String previous = System.getProperty("DB_PASS");
        try {
            System.setProperty("DB_PASS", "SysPropSecret#2");
            Properties props = new Properties();
            props.setProperty("DB_PASS", "FileSecret#3");
            assertEquals("SysPropSecret#2", DBContext.resolvePassword(props));
        } finally {
            restoreProperty("DB_PASS", previous);
        }
    }

    private static void restoreProperty(String key, String previous) {
        if (previous == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, previous);
        }
    }
}
