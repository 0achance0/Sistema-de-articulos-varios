package com.tecnm.envios.entidades;

// De la tabla artículos, representación de su tupla en una clase
public class Product {

    private int id;
    private String name;
    private String description;
    private double price;
    private char size;
    private int familyId;
    private String familyName;

    public Product() {
    }

    public Product(int id, String name, String description, double price, char size, int familyId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.size = size;
        this.familyId = familyId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public char getSize() { return size; }
    public void setSize(char size) { this.size = size; }

    public int getFamilyId() { return familyId; }
    public void setFamilyId(int familyId) { this.familyId = familyId; }

    public String getFamilyName() { return familyName; }
    public void setFamilyName(String familyName) { this.familyName = familyName; }

    // Es para cuando quieras ver el tamaño no te salga sólo la letra y ya
    public String getSizeLabel() {
        switch (size) {
            case 'C': return "Small";
            case 'M': return "Medium";
            case 'G': return "Large";
            default:  return "?";
        }
    }
}