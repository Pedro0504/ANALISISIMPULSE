/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pedro.tfg.util;



import com.pedro.tfg.model.TableData;
import com.pedro.tfg.model.Histograma;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.chart.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

/**
 *
 * @author pedro
 */
public final class ChartUtil{
    /**Tenemos el constructor de la clase*/
    private ChartUtil(){   
    }
    
    public static BarChart<String, Number> barras(List<String> categorias, List<Double> valores, String titulo, String ejeY){
        
        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        y.setLabel(ejeY);
        
        BarChart<String, Number> chart = new BarChart<>(x, y);
        chart.setTitle(titulo);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (int i = 0; i < categorias.size(); i++){
            serie.getData().add(new XYChart.Data<>(categorias.get(i), valores.get(i)));
        }
        chart.getData().add(serie);
        return chart;
        
    }
    public static BarChart<String, Number> barrasDesdeTabla (TableData t, String titulo, String ejeY){
        List<String> cats = new ArrayList<>();
        List<Double> vals = new ArrayList<>();
        for (List<String> fila : t.rows()){
            if(fila.get(2).isBlank()) continue;
            cats.add(fila.get(1));
            vals.add(Double.parseDouble(fila.get(2)));
           
        }
        return barras(cats, vals, titulo, ejeY);
    }
    
    public static BarChart<String, Number> histograma(List<String> rangos, List<Double> frecuencias, String columna){
        BarChart<String, Number> chart = barras(rangos, frecuencias, "Distribución de "+ columna, "Frecuencia");
        chart.setCategoryGap(0);
        chart.setBarGap(0);
        return chart;
    }
    
    public static ScatterChart<Number, Number> realVsPredicho(List<Double> real, List<Double> pred){
        NumberAxis x = new NumberAxis();
        x.setLabel("Valor real");
        x.setForceZeroInRange(false);
        NumberAxis y = new NumberAxis();
        y.setLabel("Valor predicho");
        y.setForceZeroInRange(false);
        
        ScatterChart<Number, Number> chart = new ScatterChart<>(x,y);
        chart.setTitle("Real vs. Predicho");
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        
        XYChart.Series<Number, Number> serie = new XYChart.Series<>();
        for (int i = 0; i< real.size(); i++){
            serie.getData().add(new XYChart.Data<>(real.get(i), pred.get(i)));
        }
        chart.getData().add(serie);
        return chart;
    }
    
    public static GridPane mapaCalor(TableData t){
        GridPane g = new GridPane();
        g.setHgap(3);
        g.setVgap(3);
        g.setAlignment(Pos.CENTER);
        
        List<String> cols = t.columns();
        for (int c = 1; c < cols.size(); c++){
            g.add(celda(cols.get(c), null),c, 0); 
        }
        for (int r = 0; r < t.rows().size();r++){
            List<String> fila = t.rows().get(r);
            g.add(celda(fila.get(0), null), 0, r+1);
            for (int c = 1; c < fila.size(); c++){
                double v = fila.get(c).isBlank() ? 0 : Double.parseDouble(fila.get(c));
                g.add(celda(String.format("%.2f",v), v), c, r+1);
            }
        }
        return g;
    }
    private static Label celda(String texto, Double valor){
        Label l = new Label(texto);
        l.setMinSize(100, 38);
        l.setAlignment(Pos.CENTER);
        if(valor == null){
            l.setStyle("-fx-font-weight: bold;");
            return l;
        }
        Color base = valor >= 0 ? Color.web("#2563eb") : Color.web("#dc2626");
        Color color = Color.WHITE.interpolate(base, Math.min(1, Math.abs(valor)));
        l.setBackground(new Background(new BackgroundFill(color, new CornerRadii(6), Insets.EMPTY)));
        l.setTextFill(Math.abs(valor) > 0.5 ? Color.WHITE : Color.BLACK);
        return l;
    }
        
        
    
}
