package modelo;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import soporte.BdDePruebas;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Tests del CRUD de Persona, Nomina y Proyecto y de sus relaciones,
// contra la base de datos de PRUEBAS (empresa_test).
// Es la clase más importante de probar: por aquí pasan todos los
// INSERT, UPDATE, DELETE y SELECT del programa.
class CrudYRelacionesTest {

    // @BeforeAll: UNA vez antes de todos los tests (por eso es static).
    @BeforeAll
    static void comprobarBaseDePruebas() throws Exception {
        BdDePruebas.comprobarQueEsDePruebas();
    }

    // @BeforeEach: antes de CADA test, tablas vacías.
    @BeforeEach
    void vaciarTablas() throws Exception {
        BdDePruebas.vaciarTablas();
    }

    // ───────────────────────────── PERSONA ─────────────────────────────

    @Test
    @DisplayName("Persona: insertar y leer devuelve la persona con sus datos")
    void insertarYLeerPersona() throws Exception {
        // Arrange
        Persona ada = new Persona("Ada", "Lovelace", "Calle Algoritmo 1, Madrid", "Desarrolladora Senior");

        // Act
        Persona.insertarPersona(ada);
        ArrayList<Persona> lista = Persona.leerPersonas();

        // Assert
        assertEquals(1, lista.size());
        assertEquals("Ada", lista.get(0).getNombre());
        assertEquals("Lovelace", lista.get(0).getApellidos());
        assertEquals("Calle Algoritmo 1, Madrid", lista.get(0).getDireccion());
        assertEquals("Desarrolladora Senior", lista.get(0).getCargo());
    }

    @Test
    @DisplayName("Persona: modificar devuelve 1 y el cambio queda guardado")
    void modificarPersona() throws Exception {
        // Arrange: la leemos de la base para tenerla con el id que le dio MySQL
        Persona.insertarPersona(new Persona("Ada", "Lovelace", "Madrid", "Desarrolladora"));
        Persona ada = Persona.leerPersonas().get(0);

        // Act
        ada.setCargo("Jefa de equipo");
        int filas = Persona.modificarPersona(ada);

        // Assert: volvemos a leerla de la base
        assertEquals(1, filas);
        assertEquals("Jefa de equipo", Persona.leerPersonas().get(0).getCargo());
    }

    @Test
    @DisplayName("Persona: eliminar devuelve 1 y la persona desaparece")
    void eliminarPersona() throws Exception {
        // Arrange
        Persona.insertarPersona(new Persona("Ada", "Lovelace", "Madrid", "Desarrolladora"));
        Persona ada = Persona.leerPersonas().get(0);

        // Act
        int filas = Persona.eliminarPersona(ada);

        // Assert
        assertEquals(1, filas);
        assertTrue(Persona.leerPersonas().isEmpty());
    }

    // ───────────────────────────── PROYECTO ─────────────────────────────

    // Tres tests, uno por operación, igual que con Persona.
    // Antes era un solo test: si fallaba el insertar, no se sabía
    // si modificar y eliminar funcionaban.

    @Test
    @DisplayName("Proyecto: insertar y leer devuelve el proyecto con sus datos")
    void insertarYLeerProyecto() throws Exception {
        // Arrange
        Proyecto web = new Proyecto("Web corporativa", LocalDate.of(2026, 12, 15), "Nueva web", false);

        // Act
        Proyecto.insertarProyecto(web);
        ArrayList<Proyecto> lista = Proyecto.leerProyecto();

        // Assert
        assertEquals(1, lista.size());
        assertEquals("Web corporativa", lista.get(0).getNombre());
        assertEquals(LocalDate.of(2026, 12, 15), lista.get(0).getDeadLine());
    }

    @Test
    @DisplayName("Proyecto: modificar devuelve 1 y el cambio queda guardado")
    void modificarProyecto() throws Exception {
        // Arrange: lo leemos de la base para tenerlo con el id que le dio MySQL
        Proyecto.insertarProyecto(new Proyecto("Web corporativa", LocalDate.of(2026, 12, 15), "Nueva web", false));
        Proyecto web = Proyecto.leerProyecto().get(0);

        // Act
        web.setTerminado(true);
        int filas = Proyecto.modificarProyecto(web);

        // Assert: volvemos a leerlo de la base
        assertEquals(1, filas);
        assertTrue(Proyecto.leerProyecto().get(0).isTerminado());
    }

    @Test
    @DisplayName("Proyecto: eliminar devuelve 1 y el proyecto desaparece")
    void eliminarProyecto() throws Exception {
        // Arrange
        Proyecto.insertarProyecto(new Proyecto("Web corporativa", LocalDate.of(2026, 12, 15), "Nueva web", false));
        Proyecto web = Proyecto.leerProyecto().get(0);

        // Act
        int filas = Proyecto.eliminarProyecto(web);

        // Assert
        assertEquals(1, filas);
        assertTrue(Proyecto.leerProyecto().isEmpty());
    }

    // ─────────────────────── NOMINA y la relación 1:N ───────────────────────

    @Test
    @DisplayName("Nomina: insertar y leer devuelve la nómina con sus datos")
    void insertarYLeerNomina() throws Exception {
        // Arrange: una nómina necesita una persona
        int idAda = guardarAdaYDevolverSuId();

        // Act
        Nomina.insertarNomina(new Nomina(new BigDecimal("1500.50"), 2026, "noviembre", idAda));
        ArrayList<Nomina> lista = Nomina.leerNomina();

        // Assert
        assertEquals(1, lista.size());
        assertEquals("noviembre", lista.get(0).getMes());
        assertEquals(idAda, lista.get(0).getPersonaId());
        // Con BigDecimal se compara con compareTo: devuelve 0 si valen lo mismo.
        assertEquals(0, new BigDecimal("1500.50").compareTo(lista.get(0).getImporteFinal()));
    }

    @Test
    @DisplayName("Nomina: modificar devuelve 1 y el cambio queda guardado")
    void modificarNomina() throws Exception {
        // Arrange: la leemos de la base para tenerla con el id que le dio MySQL
        int idAda = guardarAdaYDevolverSuId();
        Nomina.insertarNomina(new Nomina(new BigDecimal("1500.50"), 2026, "noviembre", idAda));
        Nomina nomina = Nomina.leerNomina().get(0);

        // Act
        nomina.setMes("diciembre");
        int filas = Nomina.modificarNomina(nomina);

        // Assert: volvemos a leerla de la base
        assertEquals(1, filas);
        assertEquals("diciembre", Nomina.leerNomina().get(0).getMes());
    }

    @Test
    @DisplayName("Nomina: eliminar devuelve 1 y la nómina desaparece")
    void eliminarNomina() throws Exception {
        // Arrange
        int idAda = guardarAdaYDevolverSuId();
        Nomina.insertarNomina(new Nomina(new BigDecimal("1500.50"), 2026, "noviembre", idAda));
        Nomina nomina = Nomina.leerNomina().get(0);

        // Act
        int filas = Nomina.eliminarNomina(nomina);

        // Assert
        assertEquals(1, filas);
        assertTrue(Nomina.leerNomina().isEmpty());
    }

    @Test
    @DisplayName("1:N - una persona puede tener varias nóminas")
    void unaPersonaPuedeTenerVariasNominas() throws Exception {
        // Arrange
        int idAda = guardarAdaYDevolverSuId();
        Nomina.insertarNomina(new Nomina(new BigDecimal("1500.50"), 2026, "noviembre", idAda));
        Nomina.insertarNomina(new Nomina(new BigDecimal("1500.50"), 2026, "diciembre", idAda));

        // Act
        ArrayList<String> lista = ServicioMaestro.consultaGroupNominasPersona();

        // Assert
        assertEquals(1, lista.size());
        assertEquals("Persona: " + idAda + " - 2 nominas", lista.get(0));
    }

    @Test
    @DisplayName("1:N - una nómina no puede existir sin una persona")
    void nominaSinPersonaLanzaExcepcion() {
        // Arrange: no hay ninguna persona con id -1
        Nomina huerfana = new Nomina(new BigDecimal("1000.00"), 2026, "enero", -1);

        // Act + Assert: assertThrows devuelve el error para poder mirarlo.
        // "() -> ..." es el trozo de código que JUnit ejecuta y vigila.
        SQLException error = assertThrows(SQLException.class, () -> Nomina.insertarNomina(huerfana));

        // 1452: código de MySQL para "la llave foránea no encuentra a su padre"
        assertEquals(1452, error.getErrorCode());
    }

    @Test
    @DisplayName("1:N - no se puede eliminar a una persona que tiene nóminas")
    void eliminarPersonaConNominasLanzaExcepcion() throws Exception {
        // Arrange
        int idAda = guardarAdaYDevolverSuId();
        Nomina.insertarNomina(new Nomina(new BigDecimal("1500.50"), 2026, "noviembre", idAda));
        Persona ada = Persona.leerPersonas().get(0);

        // Act + Assert
        SQLException error = assertThrows(SQLException.class, () -> Persona.eliminarPersona(ada));

        // 1451: el mismo código que compruebo en ControladorPersona.deletePersona()
        // para mostrar "Hay registros asociados".
        assertEquals(1451, error.getErrorCode());
    }

    // ─────────────────── PERSONA_PROYECTO: la relación M:N ───────────────────

    @Test
    @DisplayName("M:N - vincular una persona a un proyecto devuelve 1 y el vínculo aparece")
    void vincularPersonaProyecto() throws Exception {
        // Arrange
        int idAda = guardarAdaYDevolverSuId();
        int idWeb = guardarWebYDevolverSuId();

        // Act
        int filas = ServicioMaestro.insertarPersonaProyecto(idAda, idWeb);
        ArrayList<String> vinculos = ServicioMaestro.leerPersonaProyectos();

        // Assert
        assertEquals(1, filas);
        assertEquals(1, vinculos.size());
        assertEquals("Persona: " + idAda + " - Proyecto: " + idWeb, vinculos.get(0));
    }

    @Test
    @DisplayName("M:N - quitar un vínculo que existe devuelve 1 y el vínculo desaparece")
    void quitarVinculoPersonaProyecto() throws Exception {
        // Arrange: la persona y el proyecto ya están vinculados
        int idAda = guardarAdaYDevolverSuId();
        int idWeb = guardarWebYDevolverSuId();
        ServicioMaestro.insertarPersonaProyecto(idAda, idWeb);

        // Act
        int filas = ServicioMaestro.deletePersonaProyecto(idAda, idWeb);

        // Assert
        assertEquals(1, filas);
        assertTrue(ServicioMaestro.leerPersonaProyectos().isEmpty());
    }

    @Test
    @DisplayName("M:N - quitar un vínculo que no existe devuelve 0")
    void eliminarVinculoInexistenteDevuelveCero() throws Exception {
        // Arrange: existen la persona y el proyecto, pero no están vinculados
        int idAda = guardarAdaYDevolverSuId();
        int idWeb = guardarWebYDevolverSuId();

        // Act
        int filas = ServicioMaestro.deletePersonaProyecto(idAda, idWeb);

        // Assert
        assertEquals(0, filas);
    }

    @Test
    @DisplayName("M:N - vincular dos veces a la misma persona y proyecto lanza el error 1062")
    void vincularDosVecesLanzaExcepcion() throws Exception {
        // Arrange
        int idAda = guardarAdaYDevolverSuId();
        int idWeb = guardarWebYDevolverSuId();
        ServicioMaestro.insertarPersonaProyecto(idAda, idWeb);

        // Act + Assert
        SQLException error = assertThrows(SQLException.class,
                () -> ServicioMaestro.insertarPersonaProyecto(idAda, idWeb));

        // 1062: duplicado. Es el código que compruebo en
        // ControladorMaestro.insertarPersonaProyecto().
        assertEquals(1062, error.getErrorCode());
    }

    @Test
    @DisplayName("M:N - no se puede eliminar a una persona vinculada a un proyecto")
    void eliminarPersonaVinculadaLanzaExcepcion() throws Exception {
        // Arrange
        int idAda = guardarAdaYDevolverSuId();
        int idWeb = guardarWebYDevolverSuId();
        ServicioMaestro.insertarPersonaProyecto(idAda, idWeb);
        Persona ada = Persona.leerPersonas().get(0);

        // Act + Assert: primero habría que eliminar el vínculo
        SQLException error = assertThrows(SQLException.class, () -> Persona.eliminarPersona(ada));
        assertEquals(1451, error.getErrorCode());
    }

    // ───────────── Métodos de ayuda (no son tests: no llevan @Test) ─────────────

    private int guardarAdaYDevolverSuId() throws Exception {
        Persona.insertarPersona(new Persona("Ada", "Lovelace", "Madrid", "Desarrolladora"));
        return Persona.leerPersonas().get(0).getId();
    }

    private int guardarWebYDevolverSuId() throws Exception {
        Proyecto.insertarProyecto(new Proyecto("Web corporativa", LocalDate.of(2026, 12, 15), "Nueva web", false));
        return Proyecto.leerProyecto().get(0).getId();
    }
}
