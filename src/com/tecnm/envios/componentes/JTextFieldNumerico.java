package com.tecnm.envios.componentes;

import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class JTextFieldNumerico extends JTextField {

    private static final long serialVersionUID = 1L;

    private int maxInt;
    private int maxDouble;

    public JTextFieldNumerico() {
        this(8, 2);
    }

    // Sobrecarga para decirle cuántos numéros aplican en enteros y cuántos aplican para después del punto
    public JTextFieldNumerico(int maxInt, int maxDouble) {
        this.maxInt = maxInt;
        this.maxDouble = maxDouble;
        ((AbstractDocument) getDocument()).setDocumentFilter(new NumericFilter());
    }

    // Clase auxiliar para hacer más facilmente el comportamiento de números en el componente
    private class NumericFilter extends DocumentFilter {

        @Override
        public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
                throws BadLocationException {
            replace(fb, offset, 0, text, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attr)
                throws BadLocationException {
            if (text == null) return;
            String actual = fb.getDocument().getText(0, fb.getDocument().getLength());
            String neww = actual.substring(0, offset) + text + actual.substring(offset + length);
            if (rightFormat(neww)) {
                super.replace(fb, offset, length, text, attr);
            }
        }
    }
    
    // Regresa el valor escrito en el componente y si está vacío regresa 0
    public double gettValue() {
        String t = getText().trim();
        if (t.isEmpty() || t.equals(".")) return 0;
        return Double.parseDouble(t);
    }

    // Verifica que el campo no esté vacío o no sea solamente un punto
    public boolean issValid() {
        String t = getText().trim();
        return !t.isEmpty() && !t.equals(".");
    }

    // Valida que tenga el formato para el que se hace el componente, enteros empezando de cero hasta la cantidad dicha
    // el decimal maximo después del punto
    private boolean rightFormat(String text) {
        String regex = "\\d{0," + maxInt + "}(\\.\\d{0," + maxDouble + "})?";
        return text.matches(regex);
    }

}