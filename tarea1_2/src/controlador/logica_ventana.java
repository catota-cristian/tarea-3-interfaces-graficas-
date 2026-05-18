package controlador;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import vista.ventana;
import modelo.persona;
import modelo.personaDAO;

public class logica_ventana implements ActionListener {
    private ventana vista;
    private List<persona> contactos;
    private personaDAO dao;
    private TableRowSorter<DefaultTableModel> sorter;

    public logica_ventana(ventana vista) {
        this.vista = vista;
        this.dao = new personaDAO(new persona());
        cargarContactos();
        
        vista.btn_add.addActionListener(this);
        vista.btn_modificar.addActionListener(this);
        vista.btn_eliminar.addActionListener(this);
        vista.btn_exportar.addActionListener(this);
        
        vista.txt_filtro.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                filtrarTablaConcurrente();
            }
        });
        
        vista.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_G) {
                    agregarContactoConcurrente();
                } else if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_E) {
                    exportarCSVConcurrente();
                } else if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_F) {
                    vista.txt_filtro.requestFocus();
                }
            }
        });
        
        vista.tablaContactos.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON3) {
                    int fila = vista.tablaContactos.rowAtPoint(e.getPoint());
                    if (fila != -1) {
                        vista.tablaContactos.setRowSelectionInterval(fila, fila);
                        mostrarMenuContextual(e.getX(), e.getY(), fila);
                    }
                }
            }
        });
        
        sorter = new TableRowSorter<>(vista.modeloTabla);
        vista.tablaContactos.setRowSorter(sorter);
        
        vista.setFocusable(true);
        vista.requestFocus();
    }
    
    private void cargarContactos() {
        try {
            vista.progressBar.setValue(30);
            vista.progressBar.setString("Cargando contactos...");
            
            contactos = dao.leerArchivo();
            actualizarTabla();
            
            vista.progressBar.setValue(100);
            vista.progressBar.setString("Listo!");
            
            new Thread(() -> {
                try { Thread.sleep(1000); } catch (Exception e) {}
                SwingUtilities.invokeLater(() -> {
                    vista.progressBar.setValue(0);
                    vista.progressBar.setString("");
                });
            }).start();
            
            actualizarEstadisticas();
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(vista, "Error al cargar contactos");
            vista.progressBar.setValue(0);
        }
    }
    
    private void actualizarTabla() {
        vista.modeloTabla.setRowCount(0);
        for (persona p : contactos) {
            Object[] fila = {
                p.getNombre(),
                p.getTelefono(),
                p.getEmail(),
                p.getCategoria(),
                p.isFavorito() ? "Sí" : "No"
            };
            vista.modeloTabla.addRow(fila);
        }
    }
    
    private void filtrarTablaConcurrente() {
        String texto = vista.txt_filtro.getText();
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (texto.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + texto, 0));
                }
                return null;
            }
        };
        worker.execute();
    }
    
    private void agregarContactoConcurrente() {
        String nombre = vista.txt_nombres.getText();
        String telefono = vista.txt_telefono.getText();
        String email = vista.txt_email.getText();
        String categoria = (String) vista.cmb_categoria.getSelectedItem();
        boolean favorito = vista.chb_favorito.isSelected();
        
        if (nombre.isEmpty() || telefono.isEmpty() || email.isEmpty()) {
            vista.mostrarNotificacion("❌ Llena todos los campos");
            return;
        }
        
        Thread validador = new Thread(() -> {
            boolean existe = false;
            synchronized (contactos) {
                for (persona p : contactos) {
                    if (p.getTelefono().equals(telefono)) {
                        existe = true;
                        break;
                    }
                }
            }
            final boolean yaExiste = existe;
            SwingUtilities.invokeLater(() -> {
                if (yaExiste) {
                    vista.mostrarNotificacion("⚠️ El teléfono ya está registrado");
                } else {
                    persona nuevo = new persona(nombre, telefono, email, categoria, favorito);
                    dao.escribirArchivo(nuevo);
                    cargarContactos();
                    limpiarCampos();
                    vista.mostrarNotificacion("✅ Contacto agregado con éxito");
                }
            });
        });
        validador.start();
    }
    
    private void agregarContacto() {
        agregarContactoConcurrente();
    }
    
    private void modificarContacto() {
        int fila = vista.tablaContactos.getSelectedRow();
        if (fila == -1) {
            vista.mostrarNotificacion("❌ Selecciona un contacto");
            return;
        }
        
        int indiceReal = vista.tablaContactos.convertRowIndexToModel(fila);
        
        String nombre = vista.txt_nombres.getText();
        String telefono = vista.txt_telefono.getText();
        String email = vista.txt_email.getText();
        String categoria = (String) vista.cmb_categoria.getSelectedItem();
        boolean favorito = vista.chb_favorito.isSelected();
        
        if (nombre.isEmpty() || telefono.isEmpty() || email.isEmpty()) {
            vista.mostrarNotificacion("❌ Llena todos los campos");
            return;
        }
        
        synchronized (contactos) {
            contactos.get(indiceReal).setNombre(nombre);
            contactos.get(indiceReal).setTelefono(telefono);
            contactos.get(indiceReal).setEmail(email);
            contactos.get(indiceReal).setCategoria(categoria);
            contactos.get(indiceReal).setFavorito(favorito);
        }
        
        try {
            dao.actualizarContactos(contactos);
            cargarContactos();
            limpiarCampos();
            vista.mostrarNotificacion("✏️ Contacto modificado");
        } catch (IOException e) {
            vista.mostrarNotificacion("❌ Error al modificar");
        }
    }
    
    private void eliminarContacto() {
        int fila = vista.tablaContactos.getSelectedRow();
        if (fila == -1) {
            vista.mostrarNotificacion("❌ Selecciona un contacto");
            return;
        }
        
        int indiceReal = vista.tablaContactos.convertRowIndexToModel(fila);
        String nombre = contactos.get(indiceReal).getNombre();
        
        int confirm = JOptionPane.showConfirmDialog(vista, 
            "¿Eliminar a " + nombre + "?", "Confirmar", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            synchronized (contactos) {
                contactos.remove(indiceReal);
            }
            try {
                dao.actualizarContactos(contactos);
                cargarContactos();
                limpiarCampos();
                vista.mostrarNotificacion("🗑️ Contacto eliminado");
            } catch (IOException e) {
                vista.mostrarNotificacion("❌ Error al eliminar");
            }
        }
    }
    
    private void exportarCSVConcurrente() {
        vista.progressBar.setValue(0);
        vista.progressBar.setString("Exportando...");
        
        SwingWorker<Void, Integer> exportador = new SwingWorker<Void, Integer>() {
            @Override
            protected Void doInBackground() throws Exception {
                for (int i = 0; i <= 100; i += 20) {
                    Thread.sleep(80);
                    publish(i);
                }
                
                try (FileWriter writer = new FileWriter("contactos_exportados.csv")) {
                    writer.append("Nombre;Teléfono;Email;Categoría;Favorito\n");
                    synchronized (contactos) {
                        for (persona p : contactos) {
                            writer.append(p.getNombre()).append(";");
                            writer.append(p.getTelefono()).append(";");
                            writer.append(p.getEmail()).append(";");
                            writer.append(p.getCategoria()).append(";");
                            writer.append(p.isFavorito() ? "Sí" : "No").append("\n");
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return null;
            }
            
            @Override
            protected void process(java.util.List<Integer> chunks) {
                int ultimo = chunks.get(chunks.size() - 1);
                vista.progressBar.setValue(ultimo);
                vista.progressBar.setString("Exportando " + ultimo + "%");
            }
            
            @Override
            protected void done() {
                SwingUtilities.invokeLater(() -> {
                    vista.progressBar.setValue(100);
                    vista.progressBar.setString("Exportado!");
                    vista.mostrarNotificacion("📁 Exportado a contactos_exportados.csv");
                    new Thread(() -> {
                        try { Thread.sleep(1500); } catch (Exception e) {}
                        SwingUtilities.invokeLater(() -> {
                            vista.progressBar.setValue(0);
                            vista.progressBar.setString("");
                        });
                    }).start();
                });
            }
        };
        exportador.execute();
    }
    
    private void exportarCSV() {
        exportarCSVConcurrente();
    }
    
    private void mostrarMenuContextual(int x, int y, int fila) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem itemEditar = new JMenuItem("Editar contacto");
        JMenuItem itemEliminar = new JMenuItem("Eliminar contacto");
        
        int indiceReal = vista.tablaContactos.convertRowIndexToModel(fila);
        persona p = contactos.get(indiceReal);
        
        itemEditar.addActionListener(e -> {
            vista.txt_nombres.setText(p.getNombre());
            vista.txt_telefono.setText(p.getTelefono());
            vista.txt_email.setText(p.getEmail());
            vista.cmb_categoria.setSelectedItem(p.getCategoria());
            vista.chb_favorito.setSelected(p.isFavorito());
        });
        
        itemEliminar.addActionListener(e -> eliminarContacto());
        
        menu.add(itemEditar);
        menu.add(itemEliminar);
        menu.show(vista.tablaContactos, x, y);
    }
    
    private void actualizarEstadisticas() {
        int total, familia, amigos, trabajo, favoritos;
        synchronized (contactos) {
            total = contactos.size();
            familia = 0; amigos = 0; trabajo = 0; favoritos = 0;
            for (persona p : contactos) {
                switch (p.getCategoria()) {
                    case "Familia": familia++; break;
                    case "Amigos": amigos++; break;
                    case "Trabajo": trabajo++; break;
                }
                if (p.isFavorito()) favoritos++;
            }
        }
        
        String texto = "========== RESUMEN DE CONTACTOS ==========\n\n";
        texto += "📋 Total de contactos: " + total + "\n\n";
        texto += "📂 POR CATEGORÍA:\n";
        texto += "   • Familia: " + familia + "\n";
        texto += "   • Amigos: " + amigos + "\n";
        texto += "   • Trabajo: " + trabajo + "\n\n";
        texto += "⭐ Contactos favoritos: " + favoritos + "\n";
        texto += "📊 Porcentaje de favoritos: " + (total > 0 ? (favoritos * 100 / total) : 0) + "%\n";
        
        vista.txtEstadisticas.setText(texto);
    }
    
    private void limpiarCampos() {
        vista.txt_nombres.setText("");
        vista.txt_telefono.setText("");
        vista.txt_email.setText("");
        vista.chb_favorito.setSelected(false);
        vista.cmb_categoria.setSelectedIndex(0);
        vista.txt_filtro.setText("");
        vista.requestFocus();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btn_add) {
            agregarContacto();
        } else if (e.getSource() == vista.btn_modificar) {
            modificarContacto();
        } else if (e.getSource() == vista.btn_eliminar) {
            eliminarContacto();
        } else if (e.getSource() == vista.btn_exportar) {
            exportarCSV();
        }
    }
}