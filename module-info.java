/**
 * The main module for the Photos application.
 * Defines dependencies for JavaFX and desktop integration, 
 * and opens packages for FXML reflection and data binding.
 * * @author Youssef Elkamhawy
 */
module photos.app {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop; 

    // Opens the app package to allow JavaFX to load FXML controllers
    opens photos.app to javafx.fxml;
    
    // Opens the model package to allow JavaFX TableViews or ListViews to access data
    opens photos.model to javafx.base; 
    
    exports photos.app;
}
