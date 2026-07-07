package app;

import db.DBConnection;
import javafx.application.Application;
import javafx.stage.Stage;
import ui.MainDashboard;

/**
 * MainApp — JavaFX application entry point.
 *
 * Launches MainDashboard and wires clean DB shutdown on exit.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        MainDashboard dashboard = new MainDashboard();
        dashboard.show(primaryStage);
    }

    @Override
    public void stop() {
        DBConnection.closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
