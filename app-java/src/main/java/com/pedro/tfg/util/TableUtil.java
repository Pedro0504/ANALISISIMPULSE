/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pedro.tfg.util;



import com.pedro.tfg.model.TableData;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
/**
 *
 * @author pedro
 */
public final class TableUtil {
    private TableUtil(){}
    
    public static void fill(TableView<List<String>> table, TableData data){
        table.getColumns().clear();
        for(int i = 0; i < data.columns().size(); i++){
            final int col = i;
            TableColumn<List<String>, String> tc = new TableColumn<>(data.columns().get(i));
            tc.setCellValueFactory(c-> new SimpleStringProperty(c.getValue().get(col)));
            table.getColumns().add(tc);
        }
        table.setItems(FXCollections.observableArrayList(data.rows()));
    }
    
}
