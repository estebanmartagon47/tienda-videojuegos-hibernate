# 🎮 Tienda de videojuegos · Persistencia con Hibernate

![Java](https://img.shields.io/badge/Java-22-ED8B00?logo=openjdk&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-6.6-59666C?logo=hibernate&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8%2B-4479A1?logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-build-C71A36?logo=apachemaven&logoColor=white)

Aplicación de consola en Java que gestiona el catálogo de videojuegos de una tienda y lo guarda en MySQL usando **Hibernate** como ORM (mapeo objeto-relacional). Implementa el CRUD completo (crear, leer, actualizar y eliminar) mapeando la entidad con **anotaciones JPA**, sin ficheros `.hbm.xml`.

> Práctica del **Tema 3: Herramientas de mapeo objeto-relacional (Hibernate)** del módulo *Acceso a Datos*, 2.º CFGS Desarrollo de Aplicaciones Web, Studium FP.

## Contenido

- [Tecnologías](#tecnologías)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Modelo de datos](#modelo-de-datos)
- [Operaciones CRUD](#operaciones-crud)
- [Puesta en marcha](#puesta-en-marcha)
- [Ejemplo de ejecución](#ejemplo-de-ejecución)
- [Decisiones de diseño](#decisiones-de-diseño)
- [Autor](#autor)

## Tecnologías

| Tecnología | Versión | Uso |
| --- | --- | --- |
| Java (JDK) | 22 | Lenguaje |
| Hibernate ORM (`hibernate-core`) | 6.6.22.Final | Persistencia y mapeo objeto-relacional |
| Jakarta Persistence (JPA) | incluida en Hibernate | Anotaciones de mapeo |
| MySQL Connector/J | 9.1.0 | Driver JDBC |
| MySQL Server | 8 o superior | Base de datos |
| Maven | — | Gestión del proyecto y dependencias |
| Eclipse IDE | 2026-09 | Desarrollo |

## Estructura del proyecto

```
.
├── pom.xml                         # Configuración de Maven y dependencias
├── tienda_videojuegos.sql          # Script de la base de datos, la tabla y el usuario
└── src/main/
    ├── java/es/studium/tienda/
    │   ├── Videojuegos.java        # Entidad (POJO) mapeada con anotaciones JPA
    │   ├── VideojuegosManager.java # Operaciones CRUD con Hibernate
    │   └── Principal.java          # Programa de prueba (main)
    └── resources/
        └── hibernate.cfg.xml       # Conexión a MySQL y clases mapeadas
```

## Modelo de datos

La clase `Videojuegos` se corresponde con la tabla `videojuegos` de la base de datos `tienda_videojuegos`:

| Atributo Java | Columna | Tipo SQL | Restricciones |
| --- | --- | --- | --- |
| `int idVideojuego` | `idVideojuego` | `INT` | Clave primaria, `AUTO_INCREMENT` |
| `String titulo` | `titulo` | `VARCHAR(100)` | `NOT NULL` |
| `String plataforma` | `plataforma` | `VARCHAR(50)` | `NOT NULL` |
| `double precio` | `precio` | `DOUBLE` | `NOT NULL` |

```java
@Entity
@Table(name = "videojuegos")
public class Videojuegos {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idVideojuego")
    private int idVideojuego;

    @Column(name = "titulo", nullable = false, length = 100)
    private String titulo;
    // ...
}
```

## Operaciones CRUD

Todas están en `VideojuegosManager`:

| Método | Operación | Hibernate | SQL generado |
| --- | --- | --- | --- |
| `crear(Videojuegos v)` | Create | `persist()` | `INSERT` |
| `leerTodos()` | Read | HQL `FROM Videojuegos` | `SELECT` |
| `leerPorId(int id)` | Read | `get()` | `SELECT … WHERE` |
| `actualizar(Videojuegos v)` | Update | `merge()` | `UPDATE` |
| `actualizarPrecio(int id, double precio)` | Update | `get()` + *dirty checking* | `UPDATE` |
| `eliminar(Videojuegos v)` | Delete | `get()` + `remove()` | `DELETE` |

Las operaciones que modifican datos se ejecutan dentro de una transacción (`commit()` si todo va bien, `rollback()` si hay un error) y siempre cierran la sesión en un bloque `finally`.

## Puesta en marcha

### Requisitos

- JDK 22 (o ajustar `maven.compiler.source`/`target` en `pom.xml` a tu versión)
- MySQL Server en `localhost:3306`
- Maven, o un IDE con soporte Maven (Eclipse, IntelliJ IDEA)

### 1. Crear la base de datos

Ejecuta el script como `root` (por ejemplo, desde MySQL Workbench):

```bash
mysql -u root -p < tienda_videojuegos.sql
```

Crea la base de datos `tienda_videojuegos`, la tabla `videojuegos` y el usuario `hibernateUser` con permisos solo sobre esa base de datos.

### 2. Revisar la conexión

Los datos de conexión están en `src/main/resources/hibernate.cfg.xml`. Si usas otro usuario o contraseña, cámbialos ahí:

```xml
<property name="hibernate.connection.url">jdbc:mysql://localhost:3306/tienda_videojuegos</property>
<property name="hibernate.connection.username">hibernateUser</property>
<property name="hibernate.connection.password">Studium2025#</property>
```

> Las credenciales del repositorio son de un entorno local de prácticas. En un proyecto real irían en variables de entorno, fuera del control de versiones.

### 3. Ejecutar

- **Eclipse:** *File → Import → Maven → Existing Maven Projects*, selecciona la carpeta del proyecto y ejecuta `Principal.java` (*Run As → Java Application*).
- **Terminal:**

  ```bash
  mvn compile exec:java -Dexec.mainClass="es.studium.tienda.Principal"
  ```

## Ejemplo de ejecución

`Principal` crea tres videojuegos, los lista, busca uno por id, pone su precio a 99.99 €, modifica otro con `merge()`, elimina el tercero y muestra el listado final:

```
CREADO -> 1 - The Legend of Zelda: Tears of the Kingdom - Nintendo Switch - 59.99 €
CREADO -> 2 - Gran Turismo 7 - PS5 - 49.95 €
CREADO -> 3 - Halo Infinite - Xbox Series X - 29.99 €
...
PRECIO ACTUALIZADO -> 1 - The Legend of Zelda: Tears of the Kingdom - Nintendo Switch - 99.99 €
ACTUALIZADO -> 2 - Gran Turismo 7 - 25th Anniversary - PS5 - 69.99 €
ELIMINADO -> videojuego con id 3

LISTADO DE VIDEOJUEGOS (2):
   1 - The Legend of Zelda: Tears of the Kingdom - Nintendo Switch - 99.99 €
   2 - Gran Turismo 7 - 25th Anniversary - PS5 - 69.99 €
```

| Consola (SQL generado por Hibernate) | Estado final de la tabla |
| --- | --- |
| ![Consola: actualización del precio](docs/capturas/consola-update-precio.jpg) | ![Tabla videojuegos tras el CRUD](docs/capturas/bd-resultado-final.jpg) |

## Decisiones de diseño

- **Mapeo con anotaciones JPA** (`@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column`) en lugar de ficheros `.hbm.xml`: el mapeo vive junto al código y es el enfoque estándar actual.
- **Una única `SessionFactory`** para toda la aplicación: crearla es costoso, así que se crea una vez y cada operación abre una `Session` ligera.
- **Gestión de transacciones con `rollback()`** ante cualquier excepción, para no dejar la base de datos a medias.
- **`hbm2ddl.auto = update`**: Hibernate respeta la tabla creada con el script y conserva los datos entre ejecuciones.
- **Usuario de base de datos con mínimos privilegios** (`hibernateUser`), limitado a `tienda_videojuegos`, en lugar de `root`.

## Autor

**Esteban Martagón Ávalos** · [@estebanmartagon47](https://github.com/estebanmartagon47)
2.º CFGS Desarrollo de Aplicaciones Web (dual) · Studium Formación Profesional
