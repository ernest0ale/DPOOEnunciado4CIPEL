package interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Frame;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class ExportadorTxt {

    private ExportadorTxt() {
    }

    public static void exportarTabla(Component padre, String nombreSugerido, String titulo,
                                     String[] columnas, java.util.List<String[]> filas) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Exportar a TXT");
        FileNameExtensionFilter filtro = new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt");
        chooser.setFileFilter(filtro);
        chooser.setSelectedFile(new File(nombreSugerido + ".txt"));
        chooser.setBackground(Estilo.FONDO_PANEL);
        chooser.setForeground(Estilo.TEXTO);
        Estilo.oscurecer(chooser);

        int opcion = abrirChooserOscuro(padre, chooser, "Exportar a TXT");
        if (opcion == JFileChooser.APPROVE_OPTION) {
            File archivo = chooser.getSelectedFile();
            if (!archivo.getName().toLowerCase().endsWith(".txt")) {
                archivo = new File(archivo.getParentFile(), archivo.getName() + ".txt");
            }
            try {
                BufferedWriter bw = new BufferedWriter(new FileWriter(archivo));
                bw.write(titulo);
                bw.newLine();
                bw.write("============================================================");
                bw.newLine();
                StringBuilder cab = new StringBuilder();
                for (int i = 0; i < columnas.length; i++) {
                    if (i > 0) {
                        cab.append("\t");
                    }
                    cab.append(columnas[i]);
                }
                bw.write(cab.toString());
                bw.newLine();
                for (int f = 0; f < filas.size(); f++) {
                    String[] fila = filas.get(f);
                    StringBuilder sb = new StringBuilder();
                    for (int c = 0; c < fila.length; c++) {
                        if (c > 0) {
                            sb.append("\t");
                        }
                        sb.append(fila[c]);
                    }
                    bw.write(sb.toString());
                    bw.newLine();
                }
                bw.close();
                Estilo.mostrarMensaje(padre,
                        "Datos exportados a:<br><b>" + archivo.getAbsolutePath() + "</b>",
                        "Exportaci\u00F3n exitosa", false);
            } catch (IOException ex) {
                ManejadorErrores.mostrar(padre, ex);
            }
        }
    }

    public static void exportarArchivoDatos(Component padre) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Exportar archivo de datos");
        FileNameExtensionFilter filtro = new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt");
        chooser.setFileFilter(filtro);
        chooser.setSelectedFile(new File("cipel_exportado.txt"));
        chooser.setBackground(Estilo.FONDO_PANEL);
        chooser.setForeground(Estilo.TEXTO);
        Estilo.oscurecer(chooser);

        int opcion = abrirChooserOscuro(padre, chooser, "Exportar archivo de datos");
        if (opcion == JFileChooser.APPROVE_OPTION) {
            File destino = chooser.getSelectedFile();
            if (!destino.getName().toLowerCase().endsWith(".txt")) {
                destino = new File(destino.getParentFile(), destino.getName() + ".txt");
            }
            try {
                java.nio.file.Path origen = controladores.SistemaCipel.getInstancia().getRutaDatos();
                if (java.nio.file.Files.exists(origen)) {
                    java.nio.file.Files.copy(origen, destino.toPath(),
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    Estilo.mostrarMensaje(padre,
                            "Archivo de datos exportado a:<br><b>" + destino.getAbsolutePath() + "</b>",
                            "Exportaci\u00F3n exitosa", false);
                } else {
                    Estilo.mostrarMensaje(padre,
                            "Todav\u00EDa no existe el archivo de datos (guarde alg\u00FAn registro primero).",
                            "Sin datos", false);
                }
            } catch (IOException ex) {
                ManejadorErrores.mostrar(padre, ex);
            }
        }
    }

    private static int abrirChooserOscuro(final Component padre, final JFileChooser chooser, String titulo) {
        Window w = (padre instanceof Window)
                ? (Window) padre
                : SwingUtilities.getWindowAncestor(padre);
        final JDialog dialog;
        if (w instanceof Frame) {
            dialog = new JDialog((Frame) w, titulo);
        } else if (w instanceof Dialog) {
            dialog = new JDialog((Dialog) w, titulo);
        } else {
            dialog = new JDialog();
            dialog.setTitle(titulo);
        }
        dialog.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setBackground(Estilo.FONDO_PANEL);
        if (dialog.getContentPane() instanceof JComponent) {
            ((JComponent) dialog.getContentPane()).setBackground(Estilo.FONDO_PANEL);
        }
        dialog.getContentPane().setLayout(new BorderLayout());
        dialog.getContentPane().add(chooser, BorderLayout.CENTER);

        final int[] resultado = {JFileChooser.CANCEL_OPTION};
        chooser.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (JFileChooser.APPROVE_SELECTION.equals(e.getActionCommand())) {
                    resultado[0] = JFileChooser.APPROVE_OPTION;
                } else if (JFileChooser.CANCEL_SELECTION.equals(e.getActionCommand())) {
                    resultado[0] = JFileChooser.CANCEL_OPTION;
                }
                dialog.dispose();
            }
        });
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (resultado[0] != JFileChooser.APPROVE_OPTION) {
                    resultado[0] = JFileChooser.CANCEL_OPTION;
                }
            }
        });
        dialog.pack();
        dialog.setLocationRelativeTo(padre);
        dialog.setVisible(true);
        return resultado[0];
    }
}