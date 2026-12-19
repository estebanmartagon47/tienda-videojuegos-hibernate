package es.studium.tienda;

/**
 * Clase principal: prueba todos los métodos CRUD de VideojuegosManager.
 */
public class Principal
{
	public static void main(String[] args)
	{
		// ---------- 1. CREATE ----------
		System.out.println("===== 1. CREATE =====");
		Videojuegos v1 = new Videojuegos("The Legend of Zelda: Tears of the Kingdom", "Nintendo Switch", 59.99);
		Videojuegos v2 = new Videojuegos("Gran Turismo 7", "PS5", 49.95);
		Videojuegos v3 = new Videojuegos("Halo Infinite", "Xbox Series X", 29.99);
		VideojuegosManager.crear(v1);
		VideojuegosManager.crear(v2);
		VideojuegosManager.crear(v3);
		// Tras el commit, cada objeto ya tiene el id que le ha asignado MySQL

		// ---------- 2. READ (todos) ----------
		System.out.println("\n===== 2. READ (todos) =====");
		VideojuegosManager.leerTodos();

		// ---------- 3. READ (por id) ----------
		System.out.println("\n===== 3. READ (por id) =====");
		Videojuegos encontrado = VideojuegosManager.leerPorId(v1.getIdVideojuego());
		System.out.println("Encontrado -> " + encontrado);

		// ---------- 4. UPDATE: precio a 99.99 euros ----------
		System.out.println("\n===== 4. UPDATE: precio a 99.99 € =====");
		VideojuegosManager.actualizarPrecio(v1.getIdVideojuego(), 99.99);

		// ---------- 5. UPDATE (objeto completo con merge) ----------
		System.out.println("\n===== 5. UPDATE con merge() =====");
		Videojuegos v2Modificado = new Videojuegos(v2.getIdVideojuego(),
				"Gran Turismo 7 - 25th Anniversary", "PS5", 69.99);
		VideojuegosManager.actualizar(v2Modificado);

		// ---------- 6. DELETE ----------
		System.out.println("\n===== 6. DELETE =====");
		VideojuegosManager.eliminar(new Videojuegos(v3.getIdVideojuego()));

		// ---------- 7. READ final para comprobar los cambios ----------
		System.out.println("\n===== 7. LISTADO FINAL =====");
		VideojuegosManager.leerTodos();

		VideojuegosManager.cerrar();
	}
}