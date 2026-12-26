/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.pedro.tfg.controller;



import com.pedro.tfg.model.TableData;
import com.pedro.tfg.service.AnalysisService;
import com.pedro.tfg.util.TableUtil;
import com.pedro.tfg.util.ChartUtil;
import com.pedro.tfg.model.Histograma;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import java.io.File;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.scene.Node;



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
    @FXML private Label lblArchivo;
    @FXML private Button btnTema, btnHistograma;
    @FXML private ComboBox<String> cbHistograma;
    @FXML private StackPane panelGrafico;
    @FXML private ProgressIndicator spinner;
    @FXML private StackPane rootPane;
    @FXML private Button btnGuardar, btnCargar;
    
    private boolean oscuro = false;
    
    private AnalysisService service;
    
    public void init(AnalysisService service){this.service = service;}
    
    @FXML 
    private void initialize(){
        rootPane.getStyleClass().add("tema-claro");
        cbMetodo.getItems().addAll("pearson","spearman", "kendall");
        cbMetodo.getSelectionModel().selectFirst();
        cbFuncion.getItems().addAll("mean", "sum", "count", "min", "max", "median");
        cbFuncion.getSelectionModel().selectFirst();
        lvPredictoras.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        
        
    }
    
    @FXML
    private void onAbrir() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV o Excel", "*.csv", "*.xlsx"));
        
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
            lblEstado.setText(f.getName() +" . " + info.rows() + "filas · " + info.cols() + " columnas");
            cbHistograma.getItems().setAll(info.numeric());
            lblArchivo.setText(f.getName());
        });
        
    }
    

    @FXML
    private void onDescribir() {
        ejecutar("Calculando estadística ...", service::describe, t-> mostrarTabla(t, "Estadística descriptiva"));
        panelGrafico.getChildren().clear();
        habilitarGuardar();
    }

    @FXML
    private void onCorrelacion() {
        String metodo = cbMetodo.getValue();
        ejecutar("Calculando correlación...", ()-> service.correlation(metodo),
                t-> {mostrarTabla(t, "Correlación (" + metodo + ")");
                    mostrarGrafico(ChartUtil.mapaCalor(t));}
        );
        habilitarGuardar();       
    }

    @FXML
    private void onAgrupar() {
        String grupo = cbGrupo.getValue();
        String valor = cbValor.getValue();
        String funcion = cbFuncion.getValue();
        
        if(grupo == null || valor == null || funcion== null){
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Datos Incompletos");
            alerta.setHeaderText("No se puede realizar la agrupación");
            alerta.setContentText("Debes seleccionar una columna de agrupación, una columna de valores y una función");
            alerta.showAndWait();
            
            return;
            
        }
        
        ejecutar("Agrupando columnas...", ()-> service.groupby(grupo, valor, funcion), t-> {
            mostrarTabla(t, "Agrupación: " + funcion + " de " + valor + " por " + grupo);
            mostrarGrafico(ChartUtil.barrasDesdeTabla(t, funcion + " de " + valor, valor));
        });
        
        habilitarGuardar();
    }

    @FXML
    private void onRegresion() {
        String objetivo = cbObjetivo.getValue();
        
        List<String> predictoras = new ArrayList<>(lvPredictoras.getSelectionModel().getSelectedItems());
        
        if(objetivo == null || predictoras.isEmpty()){
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Selección incompleta");
            alerta.setHeaderText("No se puede realizar la regresión");
            alerta.setContentText("Selecciona una variable objetivo y al menos una variable predictora");
            
            alerta.showAndWait();
            return;
            
        }
        if(predictoras.contains(objetivo)){
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Selección incorrecta");
            alerta.setHeaderText("Variables incompatibles");
            alerta.setContentText("La variable objetivo no puede ser parte de las predictoras");
            alerta.showAndWait();
            
            return;
        }
        ejecutar("Calculando regresión...", ()-> service.regression(objetivo, predictoras),
        r->{
            TableUtil.fill(tablaResultados, r.coefficient());
            txtResumen.setText(
                    "REGRESIÓN LINEAL\n\n"
                    + "Variable objetivo: " + objetivo + "\n"
                    + "Variables predictoras: " + predictoras + "\n\n"
                    + "R2: " + r.r2()+ "\n"
                    + "MAE: " + r.mae()+ "\n"
                    + "RMSE: " + r.rmse() + "\n"
                    + "Filas utilizadas: " + r.rowsUsed() 
            );
            tabs.getSelectionModel().select(1);
            lblEstado.setText("Regresión terminada");
            mostrarGrafico(ChartUtil.realVsPredicho(r.real(), r.predicho()));
        }
        );
        habilitarGuardar();
    }
    
    @FXML
    private void onHistograma() {
        String columna = cbHistograma.getValue();
        if (columna == null) {
            aviso("Selección incompleta", "No se puede crear el histograma", "Elige una columna numérica");
            return;
        }
        ejecutar("Calculando histograma...", () -> service.histograma(columna, 10), h -> {
            tablaResultados.getColumns().clear();
            tablaResultados.getItems().clear();
            txtResumen.setText("Histograma de " + h.column() + " (10 intervalos)");
            mostrarGrafico(ChartUtil.histograma(h.labels(), h.counts(), h.column()));
            tabs.getSelectionModel().select(1);
            lblEstado.setText("Listo");
        });
        habilitarGuardar();
    }
    @FXML
    private void onGuardar(){
        try{
            Path archivo = service.guardarAnalisis();
            aviso("Análisis guardado","El análisis se ha guardado de forma correcta","Ubicación" + archivo.toString());
            btnGuardar.setDisable(true);
        }catch(IOException | IllegalStateException e){
            aviso("Error al guardar","No se pudo guardar",e.getMessage());
        }
        
    }
    @FXML
    public void onCargarAnalisis(){
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Abrir análisis guardado");
        
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos JSON", "*.json"));
        
        Path carpeta = service.getAnalisisDirectory();
        if(Files.isDirectory(carpeta)){
            chooser.setInitialDirectory(carpeta.toFile());
        }
        File archivo = chooser.showOpenDialog(tabs.getScene().getWindow());
        if(archivo == null){
            return;
        }
        try{
            JsonObject analisis = service.cargarAnalisis(archivo.toPath());
            mostrarAnalisisCargado(
                    analisis.get("tipo").getAsString(),
                    analisis.getAsJsonObject("resultados"),
                    analisis.getAsJsonObject("parametros")
            );
            lblEstado.setText("Análisis cargado: " + archivo.getName());
            
        }catch(Exception e){
            aviso("Error", "No se pudo abrir el archivo", e.getMessage());
        }
    }
    
    public void mostrarAnalisisCargado(String tipo, JsonObject r, JsonObject p){
        switch(tipo){
            case "descriptiva"->{
                TableData t = TableData.fromJson(r);
                mostrarTabla(t, "Estadística descriptiva");
                panelGrafico.getChildren().clear();
               
            }
            case "correlation" ->{
                String metodo = p.get("method").getAsString();
                TableData t = TableData.fromJson(r);
                mostrarTabla(t, "Correlacion (" + metodo + ")");
                mostrarGrafico(ChartUtil.mapaCalor(t));
            }
            case "groupby" ->{
                String grupo = p.get("by").getAsString();
                String valor = p.get("value").getAsString();
                String funcion = p.get("func").getAsString();
                
                TableData t = TableData.fromJson(r);
                mostrarTabla(t, "Agrupación: " + funcion + " de " + valor + " por " + grupo);
                mostrarGrafico(ChartUtil.barrasDesdeTabla(t, funcion + " de " + valor, valor));
            }
            case "regression"->{
                TableData coeficientes = TableData.fromJson(r.getAsJsonObject("coefficients"));
                JsonObject plot = r.getAsJsonObject("plot");
                
                TableUtil.fill(tablaResultados, coeficientes);
                txtResumen.setText(
                        "REGRESIÓN LINEAL\n\n" + "Variable objetivo: " + p.get("target").getAsString() + 
                        "\n" + "Predictoras: " + p.getAsJsonArray("features") + "\n\n"
                        + "R2: " + r.get("r2").getAsDouble()+ "\n"
                        + "MAE: " + r.get("mae").getAsDouble() + "\n"
                        + "RMSE: " + r.get("rmse").getAsDouble() + "\n"
                        + "Filas utilizadas: " + r.get("rows_used").getAsInt()
                                    
                );
                mostrarGrafico(ChartUtil.realVsPredicho(
                leerDoubles(plot.getAsJsonArray("real")),
                leerDoubles(plot.getAsJsonArray("pred"))));
            }
            case "histogram" ->{
                String columna = r.get("column").getAsString();
                List<String> etiquetas = new ArrayList<>();
                r.getAsJsonArray("labels").forEach(e-> etiquetas.add(e.getAsString()));
                
                tablaResultados.getColumns().clear();
                tablaResultados.getItems().clear();
                txtResumen.setText("Histograma de " + columna);
                mostrarGrafico(ChartUtil.histograma(etiquetas, leerDoubles(r.getAsJsonArray("counts")), columna));
            }
            default ->{
                aviso("Tipo no disponible","No se reconoce el tipo de análisis", tipo);
                return;
            }
        }
        tabs.getSelectionModel().select(1);
        btnGuardar.setDisable(true);
    }
    
    private <T> void ejecutar(String mensaje, Callable<T> trabajo, Consumer<T> alTerminar){
        lblEstado.setText(mensaje);
        spinner.setVisible(true);
        Task<T> task = new Task<>(){
            @Override protected T call() throws Exception{
            return trabajo.call();}
        };
        task.setOnSucceeded(e -> {
            spinner.setVisible(false);
            alTerminar.accept(task.getValue());
        });
        task.setOnFailed(e ->{
            spinner.setVisible(false);
            lblEstado.setText("Error");
            mostrarError(task.getException());
        });
        Thread hilo = new Thread(task);
        hilo.setDaemon(true);
        hilo.start();
        
    }
    
    private void mostrarTabla(TableData t, String titulo){
        TableUtil.fill(tablaResultados, t);
        txtResumen.setText(titulo);
        tabs.getSelectionModel().select(1);
        lblEstado.setText("Listo");
    }
    
    private void mostrarGrafico(Node grafico){
        panelGrafico.getChildren().setAll(grafico);
    }
    private List<Double> leerDoubles(JsonArray arr){
        List<Double> lista = new ArrayList<>();
        arr.forEach(e->lista.add(e.getAsDouble()));
        return lista;
    }
    
    private void activarBotones(boolean on){
        btnDescribir.setDisable(!on);
        btnCorrelacion.setDisable(!on);
        btnAgrupar.setDisable(!on);
        btnRegresion.setDisable(!on);
        btnHistograma.setDisable(!on);
    }
    
    private void mostrarError(Throwable e) {
        Alert a = new Alert(Alert.AlertType.ERROR, e.getMessage());
        a.setHeaderText("No se pudo completar la operación");
        a.showAndWait();
    }
    
    @FXML
    private void onTema(){
        oscuro = !oscuro;
        Application.setUserAgentStylesheet(oscuro
                ? new PrimerDark().getUserAgentStylesheet()
                : new PrimerLight().getUserAgentStylesheet()
        );
        btnTema.setText(oscuro ? "Modo Claro" : "Modo Oscuro");
        
        if(oscuro){
            rootPane.getStyleClass().remove("tema-claro");
        }else{
            if(!rootPane.getStyleClass().contains("tema-claro")){
                rootPane.getStyleClass().add("tema-claro");
            }
        }
    }
    
    
    public static void aviso(String title, String header, String content){
        Alert aviso = new Alert(Alert.AlertType.WARNING);
        aviso.setTitle(title);
        aviso.setHeaderText(header);
        aviso.setContentText(content);
        aviso.showAndWait();
        
    }
    
    
    private void habilitarGuardar(){
        btnGuardar.setDisable(false);
    }
}
