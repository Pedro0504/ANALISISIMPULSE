/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pedro.tfg.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

/**Aquí en esta clase la solución a enfrentar es crear un record que maneja un esquema de datos y que tenga
 * y que decuelva al final un onjeto que podamos leer en partes y extraer la información que luego
 * editamos.
 */
public record TableData(List<String> columns, List<List<String>> rows){
    public static TableData fromJson(JsonObject split){
        List<String> cols = new ArrayList<>();
        cols.add("");
        split.getAsJsonArray("columns").forEach(c -> cols.add(c.getAsString()));
        
        JsonArray index = split.getAsJsonArray("index");
        JsonArray data = split.getAsJsonArray("data");
        List<List<String>> rows = new ArrayList<>();
        
        for (int i = 0; i< data.size(); i++){
            List<String> fila = new ArrayList<>();
            fila.add(texto(index.get(i)));
            data.get(i).getAsJsonArray().forEach(v-> fila.add(texto(v)));
            rows.add(fila);
        }
        return new TableData(cols, rows);
    }
    
    private static String texto(JsonElement e){
        return (e == null || e.isJsonNull()) ? "" : e.getAsString();
    }

}