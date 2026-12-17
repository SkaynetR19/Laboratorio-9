/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.util.Scanner;

/**
 *
 * @author rojas
 */
public class Validador {
    public static int leerEnteroEntre(Scanner sc, int min, int max){
        while(true){
            String entrada = sc.nextLine().trim();
            try {
                int valor = Integer.parseInt(entrada);
                if (valor < min || valor > max) {
                    System.out.println("Opcion fuera de rango!");
                    System.out.println("Intente de nuevo: ");
                    continue;
                }
                return valor;
            }catch(NumberFormatException e){
                System.out.println("Entrada invalida. Ingrese un numero entero: " + e.getMessage());
            }
        }     
    }
}
