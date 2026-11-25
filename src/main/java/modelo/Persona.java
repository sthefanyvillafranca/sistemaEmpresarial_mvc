package modelo;

import java.sql.SQLException;
import java.util.ArrayList;

public class Persona {
    private int id;
    private String nombre;
    private String apellidos;
    private String direccion;
    private String cargo;


    public Persona(int id, String nombre, String apellidos, String direccion, String cargo) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.direccion = direccion;
        this.cargo = cargo;
    }

    public Persona(String nombre, String apellidos, String direccion, String cargo) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.direccion = direccion;
        this.cargo = cargo;
    }

    public Persona(String cadena) {
        String[] datos = cadena.split("\\|", -1); //  split con -1: sugerencia de Claude (IA)
        // para conservar los campos vacíos del final de la línea
        this.id = Integer.parseInt(datos[0]);
        this.nombre = datos[1];
        this.apellidos = datos[2];
        this.direccion = datos[3];
        this.cargo = datos[4];
    } // este constructor lo vimos en clases, solo reutilicé adaptándolo a Persona.


    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;

    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String toFichero() {
        return id + "|" + nombre + "|" + apellidos + "|" + direccion + "|" + cargo;
    }


    public String toInsertSql() {
        return String.format("INSERT INTO persona (nombre, apellidos," +
                " direccion, cargo) VALUES ('%s', '%s', '%s', '%s')", nombre, apellidos, direccion, cargo);
    }

    public String toUpdateSql() {
        return String.format("UPDATE persona SET nombre='%s', apellidos='%s'," +
                " direccion='%s', cargo='%s' WHERE id=%d", nombre, apellidos, direccion, cargo, id);
    }

    public String toDeleteSql() {
        return "DELETE FROM persona WHERE id=" + id;
    }


    @Override
    public String toString() {
        return String.format(
                "Persona{id=%d, nombre='%s', apellidos='%s', direccion='%s', cargo='%s'}",
                id, nombre, apellidos, direccion, cargo
        );
    }

    public static ArrayList<Persona> leerPersonas() throws SQLException, ClassNotFoundException {
        // entra un objeto
        //sale una sql
        ArrayList<Persona> lista;

        lista = BaseDeDatos.ejecutarConsultaPersona();

        return lista;
    }

    public static int eliminarPersona(Persona elemento) throws SQLException, ClassNotFoundException {
        int respuestaBd;
        respuestaBd = BaseDeDatos.ejecutarSQL(elemento.toDeleteSql());

        return respuestaBd;
    }

    public static int modificarPersona(Persona elemento) throws SQLException, ClassNotFoundException {
        int resultado;
        resultado = BaseDeDatos.ejecutarSQL(elemento.toUpdateSql());
        return resultado;
    }

    public static void insertarPersona(Persona elemento) throws SQLException, ClassNotFoundException {
        BaseDeDatos.ejecutarSQL(elemento.toInsertSql());
    }

    /**
     * BUSCA a una PERSONA por ID
     *
     * @param idPersona
     * @return Persona o null
     * @throws SQLException
     * @throws ClassNotFoundException
     */
    public static Persona buscarPersona(int idPersona) throws SQLException, ClassNotFoundException {

        ArrayList<Persona> lista = Persona.leerPersonas(); //llamo a servicioSql
        Persona personaBuscada = null;

        for (Persona persona : lista) {
            if (persona.getId() == idPersona) {
                personaBuscada = persona;
            }
        }

        return personaBuscada;

    } //


    public static Persona buscarPersonaNombreApellido(Persona personaBuscada) throws SQLException, ClassNotFoundException {

        ArrayList<Persona> lista = Persona.leerPersonas(); //llamo a servicioSql
        String nombre = personaBuscada.getNombre().trim(); // trim para remover espacios just in case
        String apellido = personaBuscada.getApellidos().trim();
        Persona personaResultado = null;

        for (Persona elemento : lista) { // equalsignorecase ignora si entra como mayus o minus
            if (elemento.getNombre().equalsIgnoreCase(nombre) && elemento.getApellidos().equalsIgnoreCase(apellido)) {
                personaResultado = elemento;
            }
        }

        return personaResultado;
    }//

}
