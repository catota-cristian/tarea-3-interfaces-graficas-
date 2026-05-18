package modelo;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class personaDAO {
    
    private File archivo;
    private persona persona;
    
    public personaDAO(persona persona) {
        this.persona = persona;
        archivo = new File("c:/gestionContactos");
        prepararArchivo();
    }
    
    private void prepararArchivo() {
        if (!archivo.exists()) {
            archivo.mkdir();
        }
        
        archivo = new File(archivo.getAbsolutePath(), "datosContactos.csv");
        if (!archivo.exists()) {
            try {
                archivo.createNewFile();
                String encabezado = "NOMBRE;TELEFONO;EMAIL;CATEGORIA;FAVORITO";
                escribir(encabezado);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void escribir(String texto) {
        try {
            FileWriter escribir = new FileWriter(archivo.getAbsolutePath(), true);
            escribir.write(texto + "\n");
            escribir.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public synchronized boolean escribirArchivo() {
        escribir(persona.datosContacto());
        return true;
    }
    
    public boolean escribirArchivo(persona p) {
        this.persona = p;
        return escribirArchivo();
    }
    
    public synchronized List<persona> leerArchivo() throws IOException {
        String contactosTexto = "";
        FileReader leer = new FileReader(archivo.getAbsolutePath());
        int c;
        while ((c = leer.read()) != -1) {
            contactosTexto += String.valueOf((char) c);
        }
        leer.close();
        
        String[] lineas = contactosTexto.split("\n");
        List<persona> personas = new ArrayList<>();
        
        for (int i = 1; i < lineas.length; i++) {
            String linea = lineas[i];
            if (linea.trim().isEmpty()) continue;
            
            String[] datos = linea.split(";");
            if (datos.length >= 5) {
                persona p = new persona();
                p.setNombre(datos[0]);
                p.setTelefono(datos[1]);
                p.setEmail(datos[2]);
                p.setCategoria(datos[3]);
                p.setFavorito(Boolean.parseBoolean(datos[4]));
                personas.add(p);
            }
        }
        return personas;
    }
    
    public synchronized void actualizarContactos(List<persona> personas) throws IOException {
        archivo.delete();
        archivo.createNewFile();
        String encabezado = "NOMBRE;TELEFONO;EMAIL;CATEGORIA;FAVORITO";
        escribir(encabezado);
        
        for (persona p : personas) {
            new personaDAO(p).escribirArchivo();
        }
    }
    
    public void exportarCSV(List<persona> personas, String ruta) throws IOException {
        FileWriter writer = new FileWriter(ruta);
        writer.append("NOMBRE;TELEFONO;EMAIL;CATEGORIA;FAVORITO\n");
        
        for (persona p : personas) {
            writer.append(p.getNombre()).append(";");
            writer.append(p.getTelefono()).append(";");
            writer.append(p.getEmail()).append(";");
            writer.append(p.getCategoria()).append(";");
            writer.append(String.valueOf(p.isFavorito())).append("\n");
        }
        
        writer.flush();
        writer.close();
    }
}