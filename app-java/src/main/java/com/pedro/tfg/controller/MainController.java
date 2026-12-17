/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.pedro.tfg.controller;



import com.pedro.tfg.model.TableData;
import com.pedro.tfg.service.AnalysisService;
import com.pedro.tfg.util.TableUtil;
import java.io.File;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;


/**
 *
 * @author pedro
 */
public class MainController {
    
    @FXML private TableView<List<String>> tablaDatos;
    @FXML private TableView<List<String>> tablaResultados;
    @FXML private TextArea txtResumen;
    @FXML private TabPane tabs;
    @FXML private Label lblEstado;
    @FXML private Button btnDescribir, btnCorrelacion, btnAgrupar, btnRegresion;
    @FXML private ComboBox<String> cbMetodo, cbGrupo, cbValor, cbFuncion, cbObjetivo;
    @FXML private ListView<String> lvPredictoras;
    
    private AnalysisService service;
    
    public void init(AnalysisService service){this.service = service;}
    
    @FXML 
    private void initialize(){
        cbMetodo.getItems().addAll("pearson","spearman", "kendall");
        cbMetodo.getSelectionModel().selectFirst();
        cbFuncion.getItems().addAll("mean", "sum", "count", "min", "max", "median");
        cbFuncion.getSelectionModel().selectFirst();
        lvPredictoras.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        
        
    }
    
    @FXML
    private void onAbrir() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV o Excel", "**.csv", "**.xlsx"));
        File f = fc.showOpenDialog(tablaDatos.getScene().getWindow());
        if(f == null) return;
        
        ejecutar("Cargando " + f.getName() + "...", ()->service.load(f.toPath()),info ->{
            TableUtil.fill(tablaDatos, info.preview());
            cbGrupo.getItems().setAll(info.columns());
            cbValor.getItems().setAll(info.numeric());
            cbObjetivo.getItems().setAll(info.numeric());
            lvPredictoras.getItems().setAll(info.numeric());
            activarBotones(true);
            tabs.getSelectionModel().select(0);
            lblEstado.setText(f.getName() +" . " + info.rows() + "filas . " + info.cols() + " columnas");
        });
        
    }
    

    @FXML
    private void onDescribir() {
        ejecutar("Calculando estadística ...", service::describe, t-> mostrarTabla(t, "Estadística descriptiva"));
        
    }

    @FXML
    private void onCorrelacion() {
        String metodo = cbMetodo.getValue();
        ejecutar("Calculando correlación...", ()-> service.correlation(metodo),
                t-> mostrarTabla(t, "Correlación (" + metodo + ")"));
    }

    @FXML
    private void onAgrupar() {
    }

    @FXML
    private void onRegresion() {
    }
    
    @FXML
    private <T> void ejecutar(String mensaje, Callable<T> trabajo, Consumer<T> alTerminar){
        lblEstado.setText(mensaje);
        Task<T> task = new Task<>(){
            @Override protected T call() throws Exception{
            return trabajo.call();}
        };
        task.setOnCancelled(e -> alTerminar.accept(task.getValue()));
        task.setOnFailed(e ->{
            lblEstado.setText("Error");
            mostrarError(task.getException());
        });
        Thread hilo = new Thread(task);
        hilo.start();
        
    }
    
    private void mostrarTabla(TableData t, String titulo){
        TableUtil.fill(tablaResultados, t);
        txtResumen.setText(titulo);
        tabs.getSelectionModel().select(1);
        lblEstado.setText("Listo");
    }
    
    private void activarBotones(boolean on){
        btnDescribir.setDisable(!on);
        btnCorrelacion.setDisable(!on);
        btnAgrupar.setDisable(!on);
        btnRegresion.setDisable(!on);
    }
    
    private void mostrarError(Throwable e) {
        Alert a = new Alert(Alert.AlertType.ERROR, e.getMessage());
        a.setHeaderText("No se pudo completar la operación");
        a.showAndWait();
    }
}
