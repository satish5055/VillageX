package com.villagex.util;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;

@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            String realRoot = sce.getServletContext().getRealPath("/");
            if (realRoot != null) {
                java.nio.file.Path rootPath = java.nio.file.Paths.get(realRoot).toAbsolutePath().normalize();
                // Support .env at project root when running via SmartTomcat (src/main/webapp -> project root)
                if (rootPath.getParent() != null && rootPath.getParent().getParent() != null
                        && rootPath.getParent().getParent().getParent() != null) {
                    java.nio.file.Path projectEnv = rootPath.getParent().getParent().getParent().resolve(".env");
                    if (java.nio.file.Files.isRegularFile(projectEnv)) {
                        ConfigUtil.registerExtraEnvPath(projectEnv);
                    }
                }
            }
            AdminBootstrap.bootstrapFromConfigIfNeeded();
        } catch (RuntimeException e) {
            sce.getServletContext().log("Skipping optional admin bootstrap: " + e.getMessage());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        HibernateUtil.shutdown();

        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() == cl) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException ignored) {
                    // Best-effort cleanup on webapp undeploy
                }
            }
        }
        AbandonedConnectionCleanupThread.checkedShutdown();
    }
}

