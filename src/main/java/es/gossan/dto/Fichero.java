package es.gossan.dto;

import java.util.ArrayList;
import java.util.List;

public class Fichero {

	private String nombre;
	private boolean contieneErrores;
	private String idRemesa;
	private String fechaProcesamiento;
	private String importeTotal;
	private String numeroRecibos;
	private String rutaFichero;
	private String tipoError;
	private List<String> listadoErroresAPI;
	private Operador opFichero;
	private boolean esAntiguo;
	
	
	public Fichero(String nombre) {
		this.nombre= nombre;
		setContieneErrores(contieneErrores);
		setEsAntiguo(false);
		listadoErroresAPI = new ArrayList<String>();
	}
	
	public Fichero(String nombre, boolean antiguo) {
		this.nombre= nombre;
		setContieneErrores(contieneErrores);
		setEsAntiguo(antiguo);
		listadoErroresAPI = new ArrayList<String>();
	}
	
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public boolean isContieneErrores() {
		return contieneErrores;
	}
	public void setContieneErrores(boolean contieneErrores) {
		this.contieneErrores = contieneErrores;
	}
	public String getIdRemesa() {
		return idRemesa;
	}
	public void setIdRemesa(String idRemesa) {
		this.idRemesa = idRemesa;
	}
	public String getFechaProcesamiento() {
		return fechaProcesamiento;
	}
	public void setFechaProcesamiento(String fechaProcesamiento) {
		this.fechaProcesamiento = fechaProcesamiento;
	}
	public String getImporteTotal() {
		return importeTotal;
	}
	public void setImporteTotal(String importeTotal) {
		this.importeTotal = importeTotal;
	}
	public String getNumeroRecibos() {
		return numeroRecibos;
	}
	public void setNumeroRecibos(String numeroRecibos) {
		this.numeroRecibos = numeroRecibos;
	}

	public String getRutaFichero() {
		return rutaFichero;
	}

	public void setRutaFichero(String rutaFichero) {
		this.rutaFichero = rutaFichero;
	}

	
	
	public String getTipoError() {
		return tipoError;
	}

	public void setTipoError(String tipoError) {
		this.tipoError = tipoError;
	}

	@Override
	public String toString() {
		return "Fichero [nombre=" + nombre + ", contieneErrores=" + contieneErrores + ", idRemesa=" + idRemesa
				+ ", fechaProcesamiento=" + fechaProcesamiento + ", importeTotal=" + importeTotal + ", numeroRecibos="
				+ numeroRecibos + ", rutaFichero=" + rutaFichero + "]";
	}

	public List<String> getListadoErroresAPI() {
		return listadoErroresAPI;
	}

	public void setListadoErroresAPI(List<String> listadoErroresAPI) {
		this.listadoErroresAPI = listadoErroresAPI;
	}

	public Operador getOpFichero() {
		return opFichero;
	}

	public void setOpFichero(Operador opFichero) {
		this.opFichero = opFichero;
	}

	public boolean isEsAntiguo() {
		return esAntiguo;
	}

	public void setEsAntiguo(boolean esAntiguo) {
		this.esAntiguo = esAntiguo;
	}
	
	
	
	
}
