package Clientela;

public enum Tipo{
    ANTIBIOTICO("Antibiotico"),
    CONTROLADO("Medicamento controlado");

    private final String etiqueta;

    Tipo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}