/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pedro.tfg.integration;



import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
/**
 *
 * @author pedro
 */
public class PythonBridge implements AutoCloseable{
    
    private final Process process;
    private final BufferedWriter entrada;
    private final BufferedReader salida;
    private final Gson gson = new Gson();
    private int nextId = 1;
    
    public PythonBridge(Path pythonExe, Path script) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(pythonExe.toString(), "-u", script.toString());
        pb.environment().put("PYTHONIOENCODING", "utf-8");
        pb.redirectError(ProcessBuilder.Redirect.INHERIT);
        process = pb.start();

        entrada = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8));
        salida = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
    }
    
    public synchronized JsonObject send(String action, JsonObject params) throws IOException{
        JsonObject req = new JsonObject();
        req.addProperty("id", nextId++);
        req.addProperty("action", action);
        req.add("params", params == null ? new JsonObject(): params);
        entrada.write(gson.toJson(req));
        entrada.newLine();
        entrada.flush();
        
        String linea = salida.readLine();
        if(linea == null){
            throw new IOException("El motor de Python se ha cerrado inseperadamente");   
        }
        JsonObject resp = JsonParser.parseString(linea).getAsJsonObject();
        if(!resp.get("ok").getAsBoolean()){
            throw new PythonException(resp.get("error").getAsString());
        }
        return resp.getAsJsonObject("data");
    }
    
    @Override
    public void close(){
        try {send("exit", null); } catch(IOException ignored){}
        process.destroy();
    }
    
    
}
