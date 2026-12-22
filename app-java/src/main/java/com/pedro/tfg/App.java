package com.pedro.tfg;

import com.pedro.tfg.controller.MainController;
import com.pedro.tfg.integration.PythonBridge;
import com.pedro.tfg.service.AnalysisService;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Properties;
import atlantafx.base.theme.PrimerLight;



import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;

import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.control.Alert;
import javafx.stage.Stage;


import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends Application {

    private static PythonBridge bridge;
    
    
    @Override
    public void start(Stage stage) throws Exception {
        
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        
        Properties cfg = new Properties();
        try (InputStream in = App.class.getResourceAsStream("config.properties")){
            cfg.load(in);
        }
        
        try{
            bridge = new PythonBridge(
                    Path.of(cfg.getProperty("python.exe")).toAbsolutePath().normalize(),
                    Path.of(cfg.getProperty("engine.script")).toAbsolutePath().normalize());
                    
        } catch(IOException e){
            new Alert(Alert.AlertType.ERROR, "No se pudo iniciar Python: \n" + e.getMessage()).showAndWait();
            Platform.exit();
            return;
        }
        
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("view/main.fxml")
        );
        
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(App.class.getResource("view/styles.css").toExternalForm());
        
        MainController controller = loader.getController();
        controller.init(new AnalysisService(bridge));
        
        stage.setTitle("AnalysisImpulse");
        Image icono = new Image(App.class.getResourceAsStream("/images/app-logo.jpeg"));
        stage.getIcons().add(icono);
        stage.setScene(scene);
        stage.show();
    }
    
    @Override
    public void stop(){
        if(bridge!= null) bridge.close();
    }
    
    public static void main(String[] args) {
        launch();
    }

}