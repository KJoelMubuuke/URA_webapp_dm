package org.ura.web;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.ura.infrastructure.Application;

/** Closes database connections when the site stops. */
@WebListener
public class ApplicationLifecycle implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        Application.shutdown();
    }
}
