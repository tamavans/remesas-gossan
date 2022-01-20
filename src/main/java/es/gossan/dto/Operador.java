
package es.gossan.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Operador {
	

	private String nombreOperador; 
	private String url; 
	private String user;
	private String password; 
	private String pathRemesas; 
	private String nameFile;
	private String nombreFicheroLog; // ruta en disco del fichero log
	private List<Fichero> listadoFicheros; 
	private boolean operadorValido;
	private String ipSSH;
	private String userSSH;
	private String puertoSSH;
	private String passwordSSH;
	private Map<String,String> gsParams;
	private String nombreSufijoFicheroDev;
	
	public Operador() {
		super();
		this.listadoFicheros = new ArrayList<Fichero>();
		this.operadorValido = true;
		this.gsParams = new HashMap<String, String>();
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




	public String obtenerNombreFicheroLog() {
		return this.nameFile;
	}


	public void setNameFile(String name) {
		this.nameFile= name;
	}


	public String getIpSSH() {
		return ipSSH;
	}


	public void setIpSSH(String ipSSH) {
		this.ipSSH = ipSSH;
	}


	public String getUserSSH() {
		return userSSH;
	}


	public void setUserSSH(String userSSH) {
		this.userSSH = userSSH;
	}


	public String getPuertoSSH() {
		return puertoSSH;
	}


	public void setPuertoSSH(String puertoSSH) {
		this.puertoSSH = puertoSSH;
	}


	public String getPasswordSSH() {
		return passwordSSH;
	}


	public void setPasswordSSH(String passwordSSH) {
		this.passwordSSH = passwordSSH;
	}


	public Map<String, String> getGsParams() {
		return gsParams;
	}


	public void setGsParams(Map<String, String> gsParams) {
		this.gsParams = gsParams;
	}


	public String getNombreSufijoFicheroDev() {
		return nombreSufijoFicheroDev;
	}


	public void setNombreSufijoFicheroDev(String nombreSufijoFicheroDev) {
		this.nombreSufijoFicheroDev = nombreSufijoFicheroDev;
	}
	



	
}
