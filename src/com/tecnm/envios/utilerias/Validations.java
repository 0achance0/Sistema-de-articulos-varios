package com.tecnm.envios.utilerias;

// Esta clase es un apoyo a las demás principales para que los errores se gestionen de la misma manera
public class Validations {

    private final StringBuilder errors = new StringBuilder();

    // Entonces acá cuando se usa este método lo que hace es verificar con cada componente en sus métodos 
    // de validación y asignar un mensaje para que salga en los mensajes de 'advertencia o infromación, etc'
    public Validations check(boolean condition, String message) {
        if (!condition) {
            errors.append("- ").append(message).append("\n");
        }
        return this;
    }

    public boolean isValid() {
        return errors.length() == 0;
    }

    public String getErrors() {
        return errors.toString();
    }

    public static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}