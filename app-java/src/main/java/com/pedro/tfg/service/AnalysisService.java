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
        JsonObject d = bridge.send("laod", p);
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
    
    
    //Para luego agregar groupby y regression.
    public TableData groupby(String by, String value, String func) throws IOException{
        JsonObject p = new JsonObject();
        p.addProperty("by",by);
        p.addProperty("value", value);
        p.addProperty("func", func);
        return TableData.fromJson(bridge.send("groupby", p));
    }
    
    public void regression(){
        
    }
    
    private static List<String> toList(JsonArray arr){
        List<String> lista = new ArrayList<>();
        arr.forEach(e -> lista.add(e.getAsString()));
        return lista;
    }
}
