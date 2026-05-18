package vista;

import java.awt.Color;
import java.awt.Font;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import controlador.logica_ventana;

public class ventana extends JFrame {

    public JPanel contentPane;
    public JTextField txt_nombres, txt_telefono, txt_email, txt_filtro;
    public JCheckBox chb_favorito;
    public JComboBox<String> cmb_categoria;
    public JButton btn_add, btn_modificar, btn_eliminar, btn_exportar;
    public JTable tablaContactos;
    public DefaultTableModel modeloTabla;
    public JProgressBar progressBar;
    public JTabbedPane tabbedPane;
    public JTextArea txtEstadisticas;
    public JComboBox<String> cmbIdioma;
    
    private JLabel lblNombres, lblTelefono, lblEmail, lblFiltro, lblIdioma;
    
    public ResourceBundle mensajes;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                ventana frame = new ventana();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public ventana() {
        cargarIdioma("es");
        
        setTitle(mensajes.getString("titulo"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setBounds(100, 100, 1200, 750);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        contentPane.setBackground(new Color(236, 239, 241));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // Selector de idioma
        lblIdioma = new JLabel(mensajes.getString("idioma") + ":");
        lblIdioma.setBounds(950, 10, 70, 25);
        lblIdioma.setFont(new Font("Segoe UI", Font.BOLD, 12));
        contentPane.add(lblIdioma);
        
        cmbIdioma = new JComboBox<>(new String[]{"Español", "English", "Français"});
        cmbIdioma.setBounds(1020, 10, 120, 25);
        contentPane.add(cmbIdioma);
        
        cmbIdioma.addActionListener(e -> {
            String selected = (String) cmbIdioma.getSelectedItem();
            switch (selected) {
                case "Español": cargarIdioma("es"); break;
                case "English": cargarIdioma("en"); break;
                case "Français": cargarIdioma("fr"); break;
            }
            actualizarTextosUI();
        });

        // Pestañas
        tabbedPane = new JTabbedPane();
        tabbedPane.setBounds(10, 45, 1160, 655);
        contentPane.add(tabbedPane);

        crearPestanaContactos();
        crearPestanaEstadisticas();
        
        new logica_ventana(this);
    }
    
    private void cargarIdioma(String idioma) {
        try {
            Locale locale = new Locale(idioma);
            mensajes = ResourceBundle.getBundle("vista.Messages", locale);
        } catch (Exception e) {
            mensajes = ResourceBundle.getBundle("vista.Messages", new Locale("es"));
        }
    }
    
    private void actualizarTextosUI() {
        setTitle(mensajes.getString("titulo"));
        lblIdioma.setText(mensajes.getString("idioma") + ":");
        
        lblNombres.setText(mensajes.getString("label.nombres") + ":");
        lblTelefono.setText(mensajes.getString("label.telefono") + ":");
        lblEmail.setText(mensajes.getString("label.email") + ":");
        lblFiltro.setText(mensajes.getString("label.filtrar") + ":");
        chb_favorito.setText(mensajes.getString("label.favorito"));
        
        btn_add.setText(mensajes.getString("boton.agregar"));
        btn_modificar.setText(mensajes.getString("boton.modificar"));
        btn_eliminar.setText(mensajes.getString("boton.eliminar"));
        btn_exportar.setText(mensajes.getString("boton.exportar"));
        
        tabbedPane.setTitleAt(0, mensajes.getString("tab.contactos"));
        tabbedPane.setTitleAt(1, mensajes.getString("tab.estadisticas"));
        
        modeloTabla.setColumnIdentifiers(new Object[]{
            mensajes.getString("columna.nombre"),
            mensajes.getString("columna.telefono"),
            mensajes.getString("columna.email"),
            mensajes.getString("columna.categoria"),
            mensajes.getString("columna.favorito")
        });
    }
    
    private void crearPestanaContactos() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(236, 239, 241));
        
        lblNombres = new JLabel(mensajes.getString("label.nombres") + ":");
        lblNombres.setBounds(25, 20, 80, 25);
        lblNombres.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(lblNombres);
        
        txt_nombres = new JTextField();
        txt_nombres.setBounds(120, 20, 300, 30);
        panel.add(txt_nombres);
        
        lblTelefono = new JLabel(mensajes.getString("label.telefono") + ":");
        lblTelefono.setBounds(25, 60, 80, 25);
        lblTelefono.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(lblTelefono);
        
        txt_telefono = new JTextField();
        txt_telefono.setBounds(120, 60, 300, 30);
        panel.add(txt_telefono);
        
        lblEmail = new JLabel(mensajes.getString("label.email") + ":");
        lblEmail.setBounds(25, 100, 80, 25);
        lblEmail.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(lblEmail);
        
        txt_email = new JTextField();
        txt_email.setBounds(120, 100, 300, 30);
        panel.add(txt_email);
        
        cmb_categoria = new JComboBox<>(new String[]{"Familia", "Amigos", "Trabajo"});
        cmb_categoria.setBounds(120, 140, 150, 30);
        panel.add(cmb_categoria);
        
        chb_favorito = new JCheckBox(mensajes.getString("label.favorito"));
        chb_favorito.setBounds(300, 140, 180, 30);
        panel.add(chb_favorito);
        
        // Botones con colores formales
        btn_add = new JButton(mensajes.getString("boton.agregar"));
        btn_add.setBounds(500, 20, 120, 40);
        btn_add.setBackground(new Color(52, 73, 94));
        btn_add.setForeground(Color.WHITE);
        btn_add.setFocusPainted(false);
        panel.add(btn_add);
        
        btn_modificar = new JButton(mensajes.getString("boton.modificar"));
        btn_modificar.setBounds(630, 20, 120, 40);
        btn_modificar.setBackground(new Color(41, 128, 185));
        btn_modificar.setForeground(Color.WHITE);
        btn_modificar.setFocusPainted(false);
        panel.add(btn_modificar);
        
        btn_eliminar = new JButton(mensajes.getString("boton.eliminar"));
        btn_eliminar.setBounds(760, 20, 120, 40);
        btn_eliminar.setBackground(new Color(192, 57, 43));
        btn_eliminar.setForeground(Color.WHITE);
        btn_eliminar.setFocusPainted(false);
        panel.add(btn_eliminar);
        
        btn_exportar = new JButton(mensajes.getString("boton.exportar"));
        btn_exportar.setBounds(890, 20, 130, 40);
        btn_exportar.setBackground(new Color(39, 174, 96));
        btn_exportar.setForeground(Color.WHITE);
        btn_exportar.setFocusPainted(false);
        panel.add(btn_exportar);
        
        // Filtro
        lblFiltro = new JLabel(mensajes.getString("label.filtrar") + ":");
        lblFiltro.setBounds(25, 190, 70, 25);
        panel.add(lblFiltro);
        
        txt_filtro = new JTextField();
        txt_filtro.setBounds(95, 190, 300, 25);
        panel.add(txt_filtro);
        
        // Tabla
        String[] columnas = {
            mensajes.getString("columna.nombre"),
            mensajes.getString("columna.telefono"),
            mensajes.getString("columna.email"),
            mensajes.getString("columna.categoria"),
            mensajes.getString("columna.favorito")
        };
        modeloTabla = new DefaultTableModel(columnas, 0);
        tablaContactos = new JTable(modeloTabla);
        tablaContactos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaContactos.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(tablaContactos);
        scroll.setBounds(25, 230, 1100, 330);
        panel.add(scroll);
        
        // Barra de progreso
        progressBar = new JProgressBar();
        progressBar.setBounds(25, 580, 1100, 20);
        progressBar.setStringPainted(true);
        panel.add(progressBar);
        
        tabbedPane.addTab(mensajes.getString("tab.contactos"), panel);
    }
    
    private void crearPestanaEstadisticas() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(236, 239, 241));
        
        txtEstadisticas = new JTextArea();
        txtEstadisticas.setEditable(false);
        txtEstadisticas.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(txtEstadisticas);
        scroll.setBounds(25, 25, 1100, 560);
        panel.add(scroll);
        
        tabbedPane.addTab(mensajes.getString("tab.estadisticas"), panel);
    }
    
    // ========== MÉTODO PARA NOTIFICACIONES ==========
    public void mostrarNotificacion(String mensaje) {
        JLabel noti = new JLabel(mensaje);
        noti.setBounds(850, 680, 300, 30);
        noti.setOpaque(true);
        noti.setBackground(new Color(50, 50, 50, 220));
        noti.setForeground(Color.WHITE);
        noti.setFont(new Font("Segoe UI", Font.BOLD, 12));
        noti.setHorizontalAlignment(SwingConstants.CENTER);
        contentPane.add(noti);
        contentPane.setComponentZOrder(noti, 0);
        contentPane.repaint();
        
        new Thread(() -> {
            try { Thread.sleep(2500); } catch (Exception e) {}
            SwingUtilities.invokeLater(() -> {
                contentPane.remove(noti);
                contentPane.repaint();
            });
        }).start();
    }
}