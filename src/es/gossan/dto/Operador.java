
package es.gossan.dto;

import java.util.ArrayList;
import java.util.List;

public class Operador {
	

	private String nombreOperador; //x
	private String url; // x
	private String user; // x
	private String password; // x
	private String pathRemesas; // x
	private String nombreFicheroLog; // ruta en disco del fichero log
	private List<Fichero> listadoFicheros; // x
	private boolean operadorValido;
	
	public Operador() {
		super();
		this.listadoFicheros = new ArrayList<Fichero>();
		this.operadorValido = true;
	}
	
	
	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getNombreOperador() {
		return nombreOperador;
	}

	public void setNombreOperador(String nombreOperador) {
		this.nombreOperador = nombreOperador;
	}

	public String getUser() {
		return user;
	}

	public void setUser(String user) {
		this.user = user;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getPathRemesas() {
		return pathRemesas;
	}

	public void setPathRemesas(String pathRemesas) {
		this.pathRemesas = pathRemesas;
	}
	
	

	public String getNombreFicheroLog() {
		return nombreFicheroLog;
	}

	public void setNombreFicheroLog(String nombreFicheroLog) {
		this.nombreFicheroLog = nombreFicheroLog;
	}
	
	

	public List<Fichero> getListadoFicheros() {
		return listadoFicheros;
	}

	public void setListadoFicheros(List<Fichero> listadoFicheros) {
		this.listadoFicheros = listadoFicheros;
	}

	
	

	public boolean isOperadorValido() {
		return operadorValido;
	}


	public void setOperadorValido(boolean operadorValido) {
		this.operadorValido = operadorValido;
	}


	@Override
	public String toString() {
		return "Operador [nombreOperador=" + nombreOperador + ", url=" + url + ", user=" + user + ", password="
				+ password + ", pathRemesas=" + pathRemesas + ", nombreFicheroLog=" + nombreFicheroLog
				+ ", listadoFicheros=" + listadoFicheros + "]";
	}


	public int obtenerIndiceFichero(String nombreFichero) {
		int indice = 0;
		if(this.listadoFicheros!=null && !this.listadoFicheros.isEmpty()) {
			
			for(int i = 0; i< this.listadoFicheros.size(); i++) {
				
				
				if(this.listadoFicheros.get(i).getNombre().equals(nombreFichero)) {
					indice = i;
					break;
				}
				
			}			
		}
		
		return indice;
	}


	



	
}
