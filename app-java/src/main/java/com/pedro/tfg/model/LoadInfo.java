/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pedro.tfg.model;


import java.util.List;

/**
 *
 * @author pedro
 */
public record LoadInfo (int rows, int cols, List<String> columns, List<String> numeric, TableData preview) {
    
}
