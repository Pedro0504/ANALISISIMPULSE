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
public record Histograma(String column, List<String> labels, List<Double> counts){
    
}
