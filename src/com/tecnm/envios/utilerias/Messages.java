package com.tecnm.envios.utilerias;

import java.awt.Component;

import javax.swing.JOptionPane;

// Como estamos usando uchos cuadros de diálogo para diferentes mensajes mejor en una sola clase se gestionan
public final class Messages {

    private Messages() {
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Este diálogo es para responder sí o no
    public static boolean confirm(Component parent, String message) {
        int answer = JOptionPane.showConfirmDialog(parent, message, "Confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return answer == JOptionPane.YES_OPTION;
    }

    // Este es por ejemplo cuando quieres buscar un producto en la vista de ConsultArticle y te pide que registres el ID
    public static String input(Component parent, String message) {
        return JOptionPane.showInputDialog(parent, message, "Input", JOptionPane.QUESTION_MESSAGE);
    }
}