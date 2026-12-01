package com.tecnm.envios.utilerias;

import java.awt.Image;
import java.awt.Window;
import java.net.URL;

import javax.swing.ImageIcon;

// Clase de apoyo para cargar sin problemas los iconos del programa
public final class Icons {

    // Aquí se guarda la ruta de donde está el/los íconos de acuerdo a donde se ejecuta el programa
    private static final String[] BASE_PATHS = {
            "/recursos/iconos/",
            "/com/tecnm/envios/recursos/iconos/" };

    private Icons() {
    }

    // Método para buscar el archivo del ícono
    private static URL find(String fileName) {
        for (String base : BASE_PATHS) {
            URL url = Icons.class.getResource(base + fileName);
            if (url != null) {
                return url;
            }
        }
        System.err.println("Icon not found: " + fileName);
        return null;
    }

    // Este método carga el ícono cuando lo encuentra y deja elegir los píxeles para que se mire bien, como los de MenuItem
    public static ImageIcon load(String fileName, int size) {
        URL url = find(fileName);
        if (url == null) {
            return null;
        }
        Image scaled = new ImageIcon(url).getImage()
                .getScaledInstance(size, size, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    // Este método es como el anterior sólo que es únicamente para los íconos de las ventanas o vistas principales
    public static void setWindowIcon(Window window, String fileName) {
        URL url = find(fileName);
        if (url != null) {
            window.setIconImage(new ImageIcon(url).getImage());
        }
    }
}