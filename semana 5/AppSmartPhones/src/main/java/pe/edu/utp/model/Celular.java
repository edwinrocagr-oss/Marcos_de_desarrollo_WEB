package pe.edu.utp.model;

public class Celular {
    private String numeroSerie;
    private String marca;
    private String modelo;
    private int megapixeles;
    private int almacenamiento;
    private String imagenUrl;
    //Constructores
    public Celular(){

    }
    public Celular(String numeroSerie, String marca, String modelo, int megapixeles, int almacenamiento,
            String imagenUrl) {
        this.numeroSerie = numeroSerie;
        this.marca = marca;
        this.modelo = modelo;
        this.megapixeles = megapixeles;
        this.almacenamiento = almacenamiento;
        this.imagenUrl = imagenUrl;
    }
    //Métodos get y set
    public String getNumeroSerie() {
        return numeroSerie;
    }
    public void setNumeroSerie(String numeroSerie) {
        this.numeroSerie = numeroSerie;
    }
    public String getMarca() {
        return marca;
    }
    public void setMarca(String marca) {
        this.marca = marca;
    }
    public String getModelo() {
        return modelo;
    }
    public void setModelo(String modelo) {
        this.modelo = modelo;
    }
    public int getMegapixeles() {
        return megapixeles;
    }
    public void setMegapixeles(int megapixeles) {
        this.megapixeles = megapixeles;
    }
    public int getAlmacenamiento() {
        return almacenamiento;
    }
    public void setAlmacenamiento(int almacenamiento) {
        this.almacenamiento = almacenamiento;
    }
    public String getImagenUrl() {
        return imagenUrl;
    }
    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }
    @Override
    public String toString() {
        return "Celular [numeroSerie=" + numeroSerie + ", marca=" + marca + ", modelo=" + modelo + ", megapixeles="
                + megapixeles + ", almacenamiento=" + almacenamiento + ", imagenUrl=" + imagenUrl + "]";
    }
    
}
