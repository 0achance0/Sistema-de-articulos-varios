package com.tecnm.envios.componentes;

import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class JTextFieldValidado extends JTextField {

    private static final long serialVersionUID = 1L;

    private int maxLength;
    private boolean required;
    private boolean uppercase;

    public JTextFieldValidado(int maxLength) {
        this(maxLength, true, true);
    }
    // sobrecarga del constructor para usar el mismo componente en el programa y desactivar las mayúsculas
    // y si es obligatorio o escribirle información al componente
    public JTextFieldValidado(int maxLength, boolean required, boolean uppercase) {
        this.maxLength = maxLength;
        this.required = required;
        this.uppercase = uppercase;
        ((AbstractDocument) getDocument()).setDocumentFilter(new TextFilter());
    }

    // Clase auxiliar para controlar el comportamiento a mayúsuclas del componente
    private class TextFilter extends DocumentFilter {

        @Override
        public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
                throws BadLocationException {
            replace(fb, offset, 0, text, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attr)
                throws BadLocationException {
            if (text == null) return;
            if (uppercase) text = text.toUpperCase();

            int actualLength = fb.getDocument().getLength();
            int availableSpace = maxLength - (actualLength - length);
            if (availableSpace <= 0) return;
            if (text.length() > availableSpace) {
                text = text.substring(0, availableSpace);
            }
            super.replace(fb, offset, length, text, attr);
        }
    }

    // Regresa true si todos los campos obligatorios están llenados
    public boolean issValid() {
        return !(required && getText().trim().isEmpty());
    }

    public boolean isRequired() { return required; }
    public void setRequired(boolean required) { this.required = required; }

    public int getMaxLength() { return maxLength; }
    public void setMaxLength(int maxLength) { this.maxLength = maxLength; }

}