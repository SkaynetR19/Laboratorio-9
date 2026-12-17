/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package App;

import java.util.Scanner;
import menu.Menu;

/**
 *
 * @author rojas
 */
public class App {

    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));
        
        try (Scanner sc = new Scanner(System.in)) {            
            Menu menuPrincipal = new Menu(sc);
            menuPrincipal.iniciar();
        }
    }
}
