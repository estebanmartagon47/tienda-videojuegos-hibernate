# 🎮 Video Game Store · Persistence with Hibernate

![Java](https://img.shields.io/badge/Java-22-ED8B00?logo=openjdk&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-6.6-59666C?logo=hibernate&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8%2B-4479A1?logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-build-C71A36?logo=apachemaven&logoColor=white)

A Java console application that manages a video game store's catalogue and persists it to MySQL using **Hibernate** as the ORM (object-relational mapping) layer. It implements full CRUD (create, read, update, delete) with the entity mapped through **JPA annotations**, with no `.hbm.xml` mapping files.

## Table of contents

- [Tech stack](#tech-stack)
- [Project structure](#project-structure)
- [Data model](#data-model)
- [CRUD operations](#crud-operations)
- [Getting started](#getting-started)
- [Sample run](#sample-run)
- [Design decisions](#design-decisions)
- [Author](#author)

## Tech stack

| Technology | Version | Purpose |
| --- | --- | --- |
| Java (JDK) | 22 | Language |
| Hibernate ORM (`hibernate-core`) | 6.6.22.Final | Persistence and object-relational mapping |
| Jakarta Persistence (JPA) | bundled with Hibernate | Mapping annotations |
| MySQL Connector/J | 9.1.0 | JDBC driver |
| MySQL Server | 8+ | Database |
| Maven | — | Build and dependency management |

## Project structure

```
.
├── pom.xml                         # Maven configuration and dependencies
├── tienda_videojuegos.sql          # Database, table and user creation script
└── src/main/
    ├── java/es/studium/tienda/
    │   ├── Videojuegos.java        # Entity (POJO) mapped with JPA annotations
    │   ├── VideojuegosManager.java # CRUD operations using Hibernate
    │   └── Principal.java          # Demo entry point (main)
    └── resources/
        └── hibernate.cfg.xml       # MySQL connection and mapped classes
```

## Data model

The `Videojuegos` entity maps to the `videojuegos` table in the `tienda_videojuegos` database:

| Java field | Column | SQL type | Constraints |
| --- | --- | --- | --- |
| `int idVideojuego` | `idVideojuego` | `INT` | Primary key, `AUTO_INCREMENT` |
| `String titulo` (title) | `titulo` | `VARCHAR(100)` | `NOT NULL` |
| `String plataforma` (platform) | `plataforma` | `VARCHAR(50)` | `NOT NULL` |
| `double precio` (price) | `precio` | `DOUBLE` | `NOT NULL` |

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

## CRUD operations

All operations live in `VideojuegosManager`:

| Method | Operation | Hibernate API | Generated SQL |
| --- | --- | --- | --- |
| `crear(Videojuegos v)` | Create | `persist()` | `INSERT` |
| `leerTodos()` | Read all | HQL `FROM Videojuegos` | `SELECT` |
| `leerPorId(int id)` | Read by id | `get()` | `SELECT … WHERE` |
| `actualizar(Videojuegos v)` | Update | `merge()` | `UPDATE` |
| `actualizarPrecio(int id, double precio)` | Update price | `get()` + dirty checking | `UPDATE` |
| `eliminar(Videojuegos v)` | Delete | `get()` + `remove()` | `DELETE` |

Every write runs inside a transaction (`commit()` on success, `rollback()` on any exception), and the session is always closed in a `finally` block.

## Getting started

### Prerequisites

- JDK 22 (or set `maven.compiler.source`/`target` in `pom.xml` to your version)
- MySQL Server running on `localhost:3306`
- Maven, or an IDE with Maven support (Eclipse, IntelliJ IDEA)

### 1. Create the database

Run the script as `root` (for example from MySQL Workbench):

```bash
mysql -u root -p < tienda_videojuegos.sql
```

This creates the `tienda_videojuegos` database, the `videojuegos` table and a `hibernateUser` account with privileges limited to that database.

### 2. Check the connection settings

Connection details are in `src/main/resources/hibernate.cfg.xml`. Change them if you use a different user or password:

```xml
<property name="hibernate.connection.url">jdbc:mysql://localhost:3306/tienda_videojuegos</property>
<property name="hibernate.connection.username">hibernateUser</property>
<property name="hibernate.connection.password">Studium2025#</property>
```

> These credentials belong to a local development environment. In production they would be supplied through environment variables and kept out of version control.

### 3. Run

- **Eclipse:** *File → Import → Maven → Existing Maven Projects*, select the project folder and run `Principal.java` (*Run As → Java Application*).
- **Command line:**

  ```bash
  mvn compile exec:java -Dexec.mainClass="es.studium.tienda.Principal"
  ```

## Sample run

`Principal` creates three games, lists them, looks one up by id, sets its price to €99.99, updates another one with `merge()`, deletes the third and prints the final list (console messages are in Spanish):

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

| Console (SQL generated by Hibernate) | Final state of the table |
| --- | --- |
| ![Console: price update](docs/capturas/consola-update-precio.jpg) | ![videojuegos table after the CRUD run](docs/capturas/bd-resultado-final.jpg) |

## Design decisions

- **JPA annotation mapping** (`@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column`) instead of `.hbm.xml` files: the mapping lives next to the code and follows the current standard.
- **A single `SessionFactory`** for the whole application: it is expensive to build, so it is created once and each operation opens a lightweight `Session`.
- **Transaction handling with `rollback()`** on any exception, so the database is never left half-updated.
- **`hbm2ddl.auto = update`**: Hibernate keeps the table created by the script and preserves data between runs.
- **Least-privilege database user** (`hibernateUser`), restricted to `tienda_videojuegos`, instead of `root`.

## Author

**Esteban Martagón Ávalos** · [@estebanmartagon47](https://github.com/estebanmartagon47)
