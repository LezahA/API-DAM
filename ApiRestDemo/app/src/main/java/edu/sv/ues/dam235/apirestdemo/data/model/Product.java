package edu.sv.ues.dam235.apirestdemo.data.model;

public class Product {
    private int code;
    private String name;
    private boolean status;

    public Product(int code, String name, boolean status) {
        this.code = code;
        this.name = name;
        this.status = status;
    }

    public int getCode() { return code; }
    public String getName() { return name; }
    public boolean isStatus() { return status; }
}
