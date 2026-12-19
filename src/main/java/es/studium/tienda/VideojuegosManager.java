package es.studium.tienda;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

/**
 * Clase con los métodos CRUD (Create, Read, Update, Delete)
 * sobre la tabla videojuegos usando Hibernate.
 */
public class VideojuegosManager
{
	// Una sola SessionFactory para todo el programa. Lee hibernate.cfg.xml,
	// donde está la conexión y el mapeo de la clase Videojuegos.
	private static final SessionFactory sessionFactory =
			new Configuration().configure().buildSessionFactory();

	// Abre una sesión nueva (una conexión de trabajo con la BD)
	private static Session getSession()
	{
		return sessionFactory.openSession();
	}

	// ===================== CREATE =====================
	public static void crear(Videojuegos v)
	{
		Session session = getSession();
		Transaction tx = null;
		try
		{
			tx = session.beginTransaction();
			session.persist(v);   // Marca el objeto para guardarlo
			tx.commit();          // Aquí se ejecuta el INSERT en MySQL
			System.out.println("CREADO -> " + v);
		}
		catch (Exception e)
		{
			if (tx != null) tx.rollback();   // Deshace los cambios si hay error
			System.err.println("Error al crear: " + e.getMessage());
		}
		finally
		{
			session.close();
		}
	}

	// ===================== READ (todos) =====================
	public static List<Videojuegos> leerTodos()
	{
		Session session = getSession();
		try
		{
			// Consulta HQL: se usa el nombre de la CLASE, no el de la tabla.
			// No hace falta transacción porque solo leemos.
			List<Videojuegos> lista = session
					.createQuery("FROM Videojuegos", Videojuegos.class)
					.list();
			System.out.println("LISTADO DE VIDEOJUEGOS (" + lista.size() + "):");
			for (Videojuegos v : lista)
			{
				System.out.println("   " + v);
			}
			return lista;
		}
		finally
		{
			session.close();
		}
	}

	// ===================== READ (por id) =====================
	public static Videojuegos leerPorId(int id)
	{
		Session session = getSession();
		try
		{
			// get() busca por clave primaria; devuelve null si no existe
			return session.get(Videojuegos.class, id);
		}
		finally
		{
			session.close();
		}
	}

	// ===================== UPDATE (objeto completo) =====================
	public static void actualizar(Videojuegos v)
	{
		Session session = getSession();
		Transaction tx = null;
		try
		{
			tx = session.beginTransaction();
			// merge() copia los datos del objeto en la fila con su mismo id
			session.merge(v);
			tx.commit();   // Aquí se ejecuta el UPDATE
			System.out.println("ACTUALIZADO -> " + v);
		}
		catch (Exception e)
		{
			if (tx != null) tx.rollback();
			System.err.println("Error al actualizar: " + e.getMessage());
		}
		finally
		{
			session.close();
		}
	}

	// ===================== UPDATE (solo el precio) =====================
	public static void actualizarPrecio(int id, double nuevoPrecio)
	{
		Session session = getSession();
		Transaction tx = null;
		try
		{
			tx = session.beginTransaction();
			Videojuegos v = session.get(Videojuegos.class, id);
			if (v != null)
			{
				// El objeto está en estado PERSISTENT (asociado a la sesión):
				// basta con cambiarlo y hacer commit, Hibernate genera el UPDATE.
				v.setPrecio(nuevoPrecio);
				tx.commit();
				System.out.println("PRECIO ACTUALIZADO -> " + v);
			}
			else
			{
				tx.rollback();
				System.out.println("No existe ningún videojuego con id " + id);
			}
		}
		catch (Exception e)
		{
			if (tx != null) tx.rollback();
			System.err.println("Error al actualizar el precio: " + e.getMessage());
		}
		finally
		{
			session.close();
		}
	}

	// ===================== DELETE =====================
	public static void eliminar(Videojuegos v)
	{
		Session session = getSession();
		Transaction tx = null;
		try
		{
			tx = session.beginTransaction();
			// Primero se recupera el objeto gestionado por la sesión y luego se borra
			Videojuegos gestionado = session.get(Videojuegos.class, v.getIdVideojuego());
			if (gestionado != null)
			{
				session.remove(gestionado);
				tx.commit();   // Aquí se ejecuta el DELETE
				System.out.println("ELIMINADO -> videojuego con id " + v.getIdVideojuego());
			}
			else
			{
				tx.rollback();
				System.out.println("No existe ningún videojuego con id " + v.getIdVideojuego());
			}
		}
		catch (Exception e)
		{
			if (tx != null) tx.rollback();
			System.err.println("Error al eliminar: " + e.getMessage());
		}
		finally
		{
			session.close();
		}
	}

	// Cierra la SessionFactory al terminar el programa
	public static void cerrar()
	{
		sessionFactory.close();
	}
}