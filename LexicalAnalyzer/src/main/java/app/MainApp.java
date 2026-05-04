package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Objects;

/**
 * MainApp.java
 * Application entry point — bootstraps the JavaFX runtime.
 *
 * Launch sequence
 * ---------------
 *   1. JavaFX calls start(Stage) after the toolkit is initialised
 *   2. We load main.fxml → the controller is automatically instantiated
 *   3. style.css is attached to the scene
 *   4. The stage is configured and shown
 *
 * Module path note
 * ----------------
 * If you are using the JavaFX SDK as external JARs (not Maven/Gradle),
 * add the following to your run configuration VM arguments:
 *
 *   --module-path /path/to/javafx-sdk/lib
 *   --add-modules javafx.controls,javafx.fxml
 */
public class MainApp extends Application {

    // ---------------------------------------------------------------
    // Constants
    // ---------------------------------------------------------------

    private static final String WINDOW_TITLE  = "Mini Language — Lexical Analyzer";
    private static final double WINDOW_WIDTH  = 900;
    private static final double WINDOW_HEIGHT = 680;
    private static final double MIN_WIDTH     = 700;
    private static final double MIN_HEIGHT    = 500;

    // ---------------------------------------------------------------
    // JavaFX lifecycle
    // ---------------------------------------------------------------

    @Override
    public void start(Stage primaryStage) throws Exception {

        // ── Load FXML layout ─────────────────────────────────────────
        URL fxmlUrl = getClass().getResource("/view/main.fxml");
        Objects.requireNonNull(fxmlUrl,
            "Cannot find /view/main.fxml — check the resources folder.");
        Parent root = FXMLLoader.load(fxmlUrl);

        // ── Create scene ─────────────────────────────────────────────
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);

        // ── Attach CSS stylesheet ─────────────────────────────────────
        URL cssUrl = getClass().getResource("/css/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        } else {
            System.err.println("Warning: /css/style.css not found — running without custom styles.");
        }

        // ── Configure and show the stage ─────────────────────────────
        primaryStage.setTitle(WINDOW_TITLE);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(MIN_WIDTH);
        primaryStage.setMinHeight(MIN_HEIGHT);
        primaryStage.show();
    }

    // ---------------------------------------------------------------
    // Main method  (needed when not using module-info.java)
    // ---------------------------------------------------------------

    /**
     * Standard Java entry point.
     * Delegates to Application.launch() which invokes start() on the
     * JavaFX Application Thread.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
