package Exceptions;
public class StockInsuficienteException extends Exception {
    public StockInsuficienteException(String medicamento, int disponible, int solicitado) {
        super("Stock insuficiente de " + medicamento + ": disponible " + disponible+ ", solicitado " + solicitado);
    }
}