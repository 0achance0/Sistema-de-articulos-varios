package com.tecnm.envios.utilerias;

import java.awt.Color;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.UIManager;

//  Esta clase es para tener los colores que queremos para la interface y usarlos todos sin repetir código
public final class Styles {

    // Colores
    public static final Color BLUE = new Color(44, 62, 80);
    // public static final Color GREEN = new Color(90, 140, 40);
    public static final Color RED = new Color(192, 57, 43);

    // Tipografía
    public static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font PLAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);

    private Styles() {
    }

    // Método para indicar qué componentes son los que van a participar en la modificación de colores y tipografía
    public static void apply() {
        
        UIManager.put("Label.font", BOLD_FONT);
        UIManager.put("Label.foreground", BLUE);
        UIManager.put("RadioButton.font", BOLD_FONT);
        UIManager.put("RadioButton.foreground", BLUE);
        UIManager.put("CheckBox.font", BOLD_FONT);
        UIManager.put("CheckBox.foreground", BLUE);

        UIManager.put("Button.font", BOLD_FONT);

        UIManager.put("TextField.font", PLAIN_FONT);
        UIManager.put("PasswordField.font", PLAIN_FONT);
        UIManager.put("ComboBox.font", PLAIN_FONT);

        UIManager.put("MenuBar.font", BOLD_FONT);
        UIManager.put("Menu.font", BOLD_FONT);
        UIManager.put("MenuItem.font", BOLD_FONT);

        UIManager.put("TitledBorder.font", BOLD_FONT);
        UIManager.put("TitledBorder.titleColor", BLUE);

        UIManager.put("Table.font", PLAIN_FONT);
        UIManager.put("TableHeader.font", BOLD_FONT);
    }

    // Este es para dejar el estilo del botón que usamos porque lo usamos en todos los botones
    public static void primaryButton(JButton button) {
        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);          // Para que pinte bien bien el botón
        button.setBorderPainted(false);
        button.setFocusPainted(false);
    }
}