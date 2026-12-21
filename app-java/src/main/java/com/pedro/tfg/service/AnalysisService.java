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
import com.pedro.tfg.model.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;


public class AnalysisService {
    
    private final PythonBridge bridge;
    
    public AnalysisService(PythonBridge bridge){
        this.bridge = bridge;
    }
    public LoadInfo load(Path path) throws IOException{
        JsonObject p = new JsonObject();
        p.addProperty("path",path.toAbsolutePath().toString());
        JsonObject d = bridge.send("load", p);
        return new LoadInfo(
                d.get("rows").getAsInt(),
                d.get("cols").getAsInt(),
                toList(d.getAsJsonArray("columns")),
                toList(d.getAsJsonArray("numeric")),
                TableData.fromJson(d.getAsJsonObject("preview")));
            
    }
    
    public TableData describe() throws IOException{
        return TableData.fromJson(bridge.send("describe", null));
    }
    
    public TableData correlation(String method) throws IOException{
       JsonObject p = new JsonObject();
       p.addProperty("method", method);
       return TableData.fromJson(bridge.send("correlation", p));
    }
    
    
    
    public TableData groupby(String by, String value, String func) throws IOException{
        JsonObject p = new JsonObject();
        p.addProperty("by",by);
        p.addProperty("value", value);
        p.addProperty("func", func);
        return TableData.fromJson(bridge.send("groupby", p));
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
        return new Histograma(
                d.get("column").getAsString(),
                toList(d.getAsJsonArray("labels")),
                toDoubles(d.getAsJsonArray("counts"))
        );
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
