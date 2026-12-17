/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pedro.tfg.model;

/**
 *
 * @author pedro
 */
public record RegressionResult (double r2, double mae, double rmse, double intercept, int rowsUsed, TableData coefficient){
    
}
