package es.studium.tienda;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


 //Las anotaciones indican a Hibernate con qué tabla y columnas se corresponde.
 
@Entity                        // Esta clase es una entidad que Hibernate puede guardar
@Table(name = "videojuegos")   // Se corresponde con la tabla "videojuegos"
public class Videojuegos
{
	@Id                                                 // Clave primaria
	@GeneratedValue(strategy = GenerationType.IDENTITY) // La genera MySQL (AUTO_INCREMENT)
	@Column(name = "idVideojuego")
	private int idVideojuego;

	@Column(name = "titulo", nullable = false, length = 100)
	private String titulo;

	@Column(name = "plataforma", nullable = false, length = 50)
	private String plataforma;

	@Column(name = "precio", nullable = false)
	private double precio;

	// Constructor vacío: Hibernate lo necesita para crear los objetos al leer de la BD
	public Videojuegos()
	{
		this.idVideojuego = 0;
		this.titulo = "";
		this.plataforma = "";
		this.precio = 0;
	}

	// Constructor sin id: para CREAR (el id lo asigna MySQL)
	public Videojuegos(String titulo, String plataforma, double precio)
	{
		this.idVideojuego = 0;
		this.titulo = titulo;
		this.plataforma = plataforma;
		this.precio = precio;
	}

	// Constructor completo: para ACTUALIZAR con merge() (el id indica qué fila cambiar)
	public Videojuegos(int idVideojuego, String titulo, String plataforma, double precio)
	{
		this.idVideojuego = idVideojuego;
		this.titulo = titulo;
		this.plataforma = plataforma;
		this.precio = precio;
	}

	// Constructor solo con id: para ELIMINAR
	public Videojuegos(int idVideojuego)
	{
		this.idVideojuego = idVideojuego;
	}

	public int getIdVideojuego()
	{
		return idVideojuego;
	}

	public void setIdVideojuego(int idVideojuego)
	{
		this.idVideojuego = idVideojuego;
	}

	public String getTitulo()
	{
		return titulo;
	}

	public void setTitulo(String titulo)
	{
		this.titulo = titulo;
	}

	public String getPlataforma()
	{
		return plataforma;
	}

	public void setPlataforma(String plataforma)
	{
		this.plataforma = plataforma;
	}

	public double getPrecio()
	{
		return precio;
	}

	public void setPrecio(double precio)
	{
		this.precio = precio;
	}

	// Para mostrar el videojuego por consola de forma legible
	@Override
	public String toString()
	{
		return idVideojuego + " - " + titulo + " - " + plataforma + " - " + precio + " €";
	}
}