package com.tecnm.envios.entidades;

// De la tabla familias, representación en una clase
public class Family {

    private int famId;
    private String famName;

    public Family() {
    }

    public Family(int famId, String famName) {
        this.famId = famId;
        this.famName = famName;
    }

    public int getFamId() { return famId; }
    public void setFamId(int famId) { this.famId = famId; }

    public String getFamName() { return famName; }
    public void setFamName(String famName) { this.famName = famName; }

    // Esto es lo que va a mostrar el combo
    @Override
    public String toString() {
        return famName;
    }
}