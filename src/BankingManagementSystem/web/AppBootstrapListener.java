package BankingManagementSystem.web;

import BankingManagementSystem.BankService;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppBootstrapListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            Class.forName("org.h2.Driver");
            BankService service = new BankService();
            service.initializeSchema();
        } catch (Exception ex) {
            throw new RuntimeException("Failed to initialize application", ex);
        }
    }
}
