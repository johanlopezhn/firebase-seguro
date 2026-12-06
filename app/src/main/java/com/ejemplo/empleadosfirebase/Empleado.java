package com.ejemplo.empleadosfirebase;

import java.io.Serializable;

public class Empleado implements Serializable {
    private String id;
    private String nombre;
    private String apellido;
    private String puesto;
    private String departamento;
    private String correo;
    private String telefono;
    private double salario;
    private String fechaIngreso;
    private String uid; // uid del usuario que creó el registro (dueño)

    public Empleado() {
        // Constructor vacío requerido por Firebase
    }

    public Empleado(String id, String nombre, String apellido, String puesto, String departamento,
                    String correo, String telefono, double salario, String fechaIngreso, String uid) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.puesto = puesto;
        this.departamento = departamento;
        this.correo = correo;
        this.telefono = telefono;
        this.salario = salario;
        this.fechaIngreso = fechaIngreso;
        this.uid = uid;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getPuesto() { return puesto; }
    public void setPuesto(String puesto) { this.puesto = puesto; }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public double getSalario() { return salario; }
    public void setSalario(double salario) { this.salario = salario; }

    public String getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(String fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    @Override
    public String toString() {
        return nombre + " " + apellido + " - " + puesto;
    }
}