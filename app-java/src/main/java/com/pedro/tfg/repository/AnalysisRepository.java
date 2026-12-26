/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pedro.tfg.repository;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
/**
 *
 * @author pedro
 */
/** En estaa clase creamos una forma de almacenar los análisis que realiza el usuario, de forma que a partir de objetos json desde la clase
Gson, podamos escribir en un archivo los resultados de cada operación.*/
public class AnalysisRepository {
    /**Lo primero es crear el objetoc Json*/
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    /**Luego creamos el Path para poder ubicar el archivo*/
    public final Path directorio;
    
    public AnalysisRepository(){
        this.directorio = Path.of(
        System.getProperty("user.home"),
        "AnalysisImpulse", "analyses");
    }
    /**El método save nos srive para crear la lógica de guardado, mediante objetos Json de la librería Gson*/
    public Path save(String tipo, Path archivoOrigen, JsonObject parametros, JsonObject resultados) throws IOException{
        /** Luego de crear el directorio, agregamos cada elemento que necesitamos, teniendo en cuenta que los elementos
         como Path, el addProperty no lo reconoce y debemos llevarlo a String y que los elementos como parámetros
        los llevamos como una deepcopy*/
        Files.createDirectories(directorio);
        JsonObject analisis = new JsonObject();
        analisis.addProperty("id", UUID.randomUUID().toString());
        analisis.addProperty("tipo",tipo);
        analisis.addProperty("fecha", LocalDateTime.now().toString());
        analisis.addProperty("archivoOrigen", archivoOrigen == null ? "" : archivoOrigen.getFileName().toString());
        analisis.add("parametros", parametros == null ? new JsonObject() : parametros.deepCopy());
        analisis.add("resultados", resultados.deepCopy());
        
        String nombre = tipo + "_" + System.currentTimeMillis() + ".json";
        Path destino = directorio.resolve(nombre);
        Files.writeString(destino, gson.toJson(analisis));
        
        return destino;
    }
    
    public JsonObject load(Path ruta) throws IOException{
        try(Reader reader = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)){
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
    public Path getDirectorio(){
        return directorio;
    }
    
}
