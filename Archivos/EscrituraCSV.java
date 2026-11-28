package Archivos;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public abstract class EscrituraCSV<Dato> {

    protected abstract String[] encabezado();
    protected abstract String[] guardarCampos(Dato elemento);
    protected abstract Dato cargarCampos(String[] campo);
    protected abstract String clave(Dato elemento);

    //logica compartida
    public void guardar(Map<String, Dato> tabla, String ruta) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(ruta))) {
            escribirLinea(bw, encabezado());
            for (Dato elemento : tabla.values()) {
                escribirLinea(bw, guardarCampos(elemento));
            }
        }
    }

    public HashMap<String, Dato> cargar(String ruta) throws IOException {
        HashMap<String, Dato> tabla = new HashMap<>();
        List<String> lineas = Files.readAllLines(Paths.get(ruta));
        int columnas = encabezado().length;

        for (int i = 1; i < lineas.size(); i++) {
            if (lineas.get(i).isBlank()) continue;
            String[] campos = separar(lineas.get(i));
            if (campos.length < columnas) continue;

            Dato elemento = cargarCampos(campos);
            tabla.put(clave(elemento), elemento);
        }
        return tabla;
    }

    private void escribirLinea(BufferedWriter bw, String[] campos) throws IOException {
        String[] escapados = new String[campos.length];
        for (int i = 0; i < campos.length; i++) {
            escapados[i] = escapar(campos[i]);
        }
        bw.write(String.join(",", escapados));
        bw.newLine();
    }

    protected static String escapar(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    protected static String[] separar(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean enComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char ch = linea.charAt(i);
            if (ch == '"') {
                if (enComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    sb.append('"');
                    i++;
                } else {
                    enComillas = !enComillas;
                }
            } else if (ch == ',' && !enComillas) {
                campos.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(ch);
            }
        }
        campos.add(sb.toString());
        return campos.toArray(new String[0]);
    }
}
