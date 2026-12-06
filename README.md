# sistemaEmpresarial (MVC)

Gestor empresarial por consola en Java: personas, nóminas y proyectos, con MySQL (JDBC) y ficheros de texto. Proyecto de Acceso a Datos, 2.º DAM.

> *Console business manager in Java (people, payroll and projects) with MySQL via JDBC and text files, reorganized into Model–View–Controller, with Maven and 91 JUnit 5 tests. Data Access course, 2nd year of DAM.*

Es la **tercera versión** de un mismo programa que reconstruí tres veces, cada una organizada de una forma distinta:

| | Versión | Qué añade |
|:-:|---|---|
| ① | [sistemaEmpresarial](https://github.com/sthefanyvillafranca/sistemaEmpresarial) | Consola en Java + MySQL/JDBC + ficheros |
| ② | [sistemaEmpresarial_maven](https://github.com/sthefanyvillafranca/sistemaEmpresarial_maven) | + Maven y 91 tests con JUnit 5 |
| ③ | **sistemaEmpresarial_mvc** · *estás aquí* | + Arquitectura MVC: modelo, vista y controlador |

## Qué cambia respecto a la versión Maven

El código pasa de cinco paquetes a tres: `modelo`, `vista` y `controlador`. Lo que antes estaba repartido entre `servicio` y `repositorio` ahora vive en `modelo`.

Cada entidad (`Persona`, `Nomina`, `Proyecto`) sabe convertirse en su propia sentencia SQL (`toInsertSql()`, `toUpdateSql()`, `toDeleteSql()`) y tiene sus operaciones de lectura, guardado y búsqueda.

```mermaid
flowchart LR
    subgraph antes["② versión Maven: 5 paquetes"]
        direction TB
        a1[vista] ~~~ a2[controlador] ~~~ a3[servicio] ~~~ a4[repositorio] ~~~ a5[modelo]
    end
    subgraph ahora["③ versión MVC: 3 paquetes"]
        direction TB
        b1[vista] ~~~ b2[controlador] ~~~ b3["modelo<br/>entidades + servicio + datos"]
    end
    antes ==> ahora
```

## Cómo viaja un dato

Ejemplo: registrar a una persona nueva, desde que la escribes hasta que llega a MySQL.

```mermaid
sequenceDiagram
    actor U as Usuario
    participant V as vista<br/>Consola · Lector
    participant C as controlador<br/>ControladorPersona
    participant P as modelo<br/>Persona
    participant B as modelo<br/>BaseDeDatos
    participant DB as MySQL
    U->>V: elige «Registrar empleado»
    C->>V: pide nombre, apellidos, dirección y cargo
    V-->>C: datos tecleados
    C->>P: new Persona(...)
    C->>P: Persona.insertarPersona(persona)
    P->>P: toInsertSql()
    P->>B: ejecutarSQL(sql)
    B->>DB: INSERT
    C->>V: mostrarOperacionCorrecta()
```

## Tests

91 tests con JUnit 5, divididos por lo que necesitan:

- **Sin base de datos:** `PersonaTest`, `NominaTest`, `ProyectoTest`, `FicheroTest`.
- **Con base de datos:** `BaseDeDatosTest`, `CrudYRelacionesTest`, `PersonaBdTest`, `NominaBdTest`, `ProyectoBdTest`, `ServicioMaestroTest`.
- **De controlador**, también con base de datos: comprueban lo que queda en la base y lo que se imprime por consola (`SalidaCapturada` guarda lo impreso).

Los tests usan una base de datos propia, `empresa_test`, y antes de borrar nada comprueban que la URL termina en `_test`.

## Configuración

Los datos de conexión a MySQL no están en el repositorio. Antes de ejecutar:

1. Copia `src/main/resources/application.properties.example` como
   `application.properties` en esa misma carpeta y rellena usuario y contraseña.
2. Haz lo mismo con `src/test/resources/application.properties.example`.

Los tests vacían las tablas antes de cada prueba, así que la base de datos de
los tests tiene que terminar en `_test`. Si no, los tests se paran sin borrar nada.

```
mvn test
```

Más detalles en [docs/maven_junit.md](docs/maven_junit.md).
