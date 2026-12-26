/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pedro.tfg.service;
/**
 *
 * @author pedro
 */
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.pedro.tfg.integration.PythonBridge;
import com.pedro.tfg.repository.AnalysisRepository;
import com.pedro.tfg.model.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Esta clase está pensada para presentar los diferentes servicios, que recogen los resultados de cada Json que envía 
 Python a través del bridge, lo pasa como objeto TableData para poder utilizarlo en la UI.*/
public class AnalysisService {
    
    private final PythonBridge bridge;
    
    private final AnalysisRepository repository = new AnalysisRepository();
    private Path archivoActual;
    /** Se declaran estos valores para luego incorporarlos en cada método que  requirea salvar los valores devueltos.*/
    private JsonObject ultimoResultado;
    private JsonObject ultimosParametros;
    private String ultimoTipo;
    
    public AnalysisService(PythonBridge bridge){
        this.bridge = bridge;
    }
    
    public LoadInfo load(Path path) throws IOException{
        JsonObject p = new JsonObject();
        p.addProperty("path",path.toAbsolutePath().toString());
        JsonObject d = bridge.send("load", p);
        archivoActual = path.toAbsolutePath().normalize();
        ultimoResultado = null;
        ultimosParametros = null;
        ultimoTipo = null;
        return new LoadInfo(
                d.get("rows").getAsInt(),
                d.get("cols").getAsInt(),
                toList(d.getAsJsonArray("columns")),
                toList(d.getAsJsonArray("numeric")),
                TableData.fromJson(d.getAsJsonObject("preview")));
            
    }
    /**A partir de aquí en los métodos que devuelven resultados se guardan para tener a disposición 
     * en caso de que el usuario los quiera guardar*/
    public TableData describe() throws IOException{
        JsonObject resultado = bridge.send("describe", null);
        
        ultimoResultado = resultado.deepCopy();
        ultimosParametros = new JsonObject();
        ultimoTipo = "descriptiva";
        
        return TableData.fromJson(resultado);
    }
    
    public TableData correlation(String method) throws IOException{
       JsonObject p = new JsonObject();
       p.addProperty("method", method);
       JsonObject resultado = bridge.send("correlation", p);
       
       ultimoResultado = resultado.deepCopy();
       ultimosParametros = p.deepCopy();
       ultimoTipo = "correlacion";
       
       return TableData.fromJson(resultado);
    }
    
    
    
    public TableData groupby(String by, String value, String func) throws IOException{
        JsonObject p = new JsonObject();
        p.addProperty("by",by);
        p.addProperty("value", value);
        p.addProperty("func", func);
        
        JsonObject resultado = bridge.send("groupby", p);
        ultimoResultado = resultado.deepCopy();
        ultimosParametros = p.deepCopy();
        ultimoTipo = "groupby";
        
        return TableData.fromJson(resultado);
    }
    
    public RegressionResult regression(String target, List<String> features) throws IOException{
        JsonObject p = new JsonObject();
        p.addProperty("target", target);
        JsonArray arr = new JsonArray();
        for (String feature: features){
            arr.add(feature);
        }
        p.add("features", arr);
        JsonObject d = bridge.send("regression",p);
        
        ultimoResultado = d.deepCopy();
        ultimosParametros = p.deepCopy();
        ultimoTipo = "regression";
        
        double r2 = d.get("r2").getAsDouble();
        double mae = d.get("mae").getAsDouble();
        double rmse = d.get("rmse").getAsDouble();
        double intercept = d.get("intercept").getAsDouble();
        int rows_used = d.get("rows_used").getAsInt();
        JsonObject plot = d.getAsJsonObject("plot");
        List<Double> real = toDoubles(plot.getAsJsonArray("real"));
        List<Double> predicho = toDoubles(plot.getAsJsonArray("pred"));
        
        TableData coefficients = TableData.fromJson(d.getAsJsonObject("coefficients"));
        
        
        return new RegressionResult(r2, mae, rmse,intercept ,rows_used, coefficients , real, predicho);
        
        
    }
    
    
    public Histograma histograma(String column, int bins) throws IOException{
        JsonObject p = new JsonObject();
        p.addProperty("column", column);
        p.addProperty("bins", bins);
        JsonObject d = bridge.send("histogram", p);
        
        
        ultimoResultado = d.deepCopy();
        ultimosParametros = p.deepCopy();
        ultimoTipo = "histograma";
        
        return new Histograma(
                d.get("column").getAsString(),
                toList(d.getAsJsonArray("labels")),
                toDoubles(d.getAsJsonArray("counts"))
        );
    }
    
    public Path guardarAnalisis() throws IOException{
        if(ultimoResultado ==null){
            throw new IllegalStateException("No hay ningún análisis disponible para guardar.");
        }
        return repository.save(ultimoTipo, archivoActual, ultimosParametros, ultimoResultado);
    }
    /**En este método creamos la capacidad de cargar los análisis que se realizaron en otras sesiones
     alamacenados en la carpeta de directorio que se crea al guardar.*/
    public JsonObject cargarAnalisis(Path path) throws IOException{
        JsonObject fichero = repository.load(path);
        
        ultimoTipo = fichero.get("tipo").getAsString();
        
        ultimosParametros = fichero.getAsJsonObject("parametros").deepCopy();
        
        ultimoResultado = fichero.getAsJsonObject("resultados").deepCopy();
        return fichero;
    }
    
    public Path getAnalisisDirectory(){
        return repository.getDirectorio();
    }
    
    private static List<String> toList(JsonArray arr){
        List<String> lista = new ArrayList<>();
        arr.forEach(e -> lista.add(e.getAsString()));
        return lista;
        
    }
    private static List<Double> toDoubles(JsonArray arr){
        List<Double> lista = new ArrayList();
        arr.forEach(e-> lista.add(e.getAsDouble()));
        return lista;
    }
}
