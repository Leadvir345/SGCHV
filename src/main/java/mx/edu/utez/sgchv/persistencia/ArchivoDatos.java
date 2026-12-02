package mx.edu.utez.sgchv.persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

// Guarda y lee los datos del taller en un archivo usando la serialización de Java
// (por defecto: C:\Users\<usuario>\sgchv-datos\sgchv.dat)
public class ArchivoDatos {

    // Escribe el objeto completo (con todas sus listas, pilas y colas) en el archivo
    public static void guardar(Object datos, File archivo) throws IOException {
        archivo.getParentFile().mkdirs(); // crea la carpeta si no existe
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(archivo))) {
            salida.writeObject(datos);
        }
    }

    // Lee el objeto guardado; regresa null si el archivo no existe o no se pudo leer
    public static Object cargar(File archivo) {
        if (!archivo.exists()) {
            return null;
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(archivo))) {
            return entrada.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return null;
        }
    }
}
