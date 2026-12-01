package com.tecnm.envios.principal;

import javax.swing.UIManager;

import com.tecnm.envios.utilerias.Styles;
import com.tecnm.envios.vistas.*;

public class Main {
    public static void main (String[] arg){

       FrmLogin app = new FrmLogin();
    // Para asegurarnos de que se apliquen todos los estilos que generamos
       try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        Styles.apply();
        
        app.setVisible(true);
    }
}
