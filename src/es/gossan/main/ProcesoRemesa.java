package es.gossan.main;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map.Entry;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.SftpException;

import es.gossan.common.dto.app.co.cobros.RemesaInfoDTO;
import es.gossan.dto.Fichero;
import es.gossan.dto.Operador;
import es.gossan.util.Constants;
import es.gossan.util.Utils;


//TODO en general, constantes y catchs

public class ProcesoRemesa {
	
	public ProcesoRemesa() throws IOException, JSchException {
		preiniciarProceso();
	}


	boolean moverManual = false;
	boolean esTratado = false;
	static ProcesoRemesa proceso = null;
	private static Utils utilidades;
	static boolean modoTest = false;

	public static void main(String[] args) throws IOException, JSchException, SftpException  {

		proceso = new ProcesoRemesa();

		/**
		 * Parámetros de entrada:
		 * 
		 * -proceso: Posibles valores: "envio" o "devoluciones". Indica si debe hacerse el envio o las devoluciones de las remesas respectivamente
		 * 
		 * -t: Activar modo test (copia ficheros en la carpeta TEST de XRT)
		 */

		proceso.addLog(Constants.CARACTERES_IMPRESION_INICIO);
		proceso.addLog("Se inicia el proceso de envio/devoluciones de Remesas: "+utilidades.getFechaConHoras());
		proceso.addLog("############ Parámetros recibidos ############");

		if(args != null && args.length!=0) {

			if(args[1].equals("-t")) {
				modoTest = true;
				proceso.addLog("-t: Se activa el modo test");
			}

			if(args[0].contains("-proceso")){

				if(args[0].split("=")[1].equals("envio")) {

					proceso.addLog("-proceso=envio: Se inicia proceso de envío de remesas");

					iniciarProceso("envio");

				}else if(args[0].split("=")[1].equals("devoluciones")) {

					proceso.addLog("-proceso=devoluciones: Se inicia proceso de devolución de remesas");

					iniciarProceso("devoluciones");

				}else {
					proceso.addLog("Error: El valor del parámetro -envio no es válido");	
				}

			}else {
				proceso.addLog("Error: Falta el parámetro de entrada: \"-proceso\"");
			}


		}else {

			proceso.addLog("Error: No se reciben parámetros de entrada");	


		}


		proceso.addLog(Constants.CARACTERES_IMPRESION_INICIO);
		proceso.addLog("Finalizado el proceso de envio/devoluciones de Remesas");
		
		System.exit(0);

	}


	private static void iniciarProceso(String modo) {


		proceso.addLog("############ Configuración ############");

		proceso.addLog("\t- PATH_JSON_MAPEOS: "+Constants.PATH_JSON_MAPEOS);
		proceso.addLog("\t- PATH_LOGS_ENVIOS: "+Constants.PATH_LOGS_ENVIOS);
		proceso.addLog("\t- PATH_LOGS_APP: "+Constants.PATH_LOGS_APP);
		proceso.addLog("\t- PATH_TMP_FILES: "+Constants.PATH_TMP_FILES);
		proceso.addLog("\t- PATH_XRT_TEST: "+Constants.PATH_XRT_TEST);
		proceso.addLog("\t- PATH_XRT_SSD: "+Constants.PATH_XRT_SSD);

		proceso.addLog("\t- PATH_TREASURE_OUT: "+Constants.PATH_TREASURE_OUT);
		proceso.addLog("\t- PATH_XRT_BI_LOGS: "+Constants.PATH_BI_LOGS);
		//TODO añadir tas las constantes que use.


		proceso.addLog("############ Proceso envío remesas ############");

		//TODO programar 1 vez al día a las 8:00 AM

		if(modo.equals("envio")) {

			int indice = 1;

			for (Entry<String, Operador> servidores : utilidades.getMapeo().entrySet()) {

				Operador operador = servidores.getValue();
				
				proceso.addLog("###  Operador: "+indice+" ###"); 
				
				obtenerFicherosBBDD(operador);
				
				if(operador.isOperadorValido()) {
					
					inicializarFicheroBiLog(operador);
					 
					leerFicherosNuevos(operador);
					
					eliminarCaracteresEspeciales(operador);
					
					//subirFicherosSFTPXRT(operador); 

				    subirFicheroSFTPAvatel(operador);

					subirFicheroLogSFTPAvatel(operador);// testeareste

					/*actualizarRemesasTratadas(operador);

					enviarCorreo(operador);

					proceso.addLog("\n");*/
					
				}
				
				

				indice++;
			}


		}else {

			//TODO programar 2 veces al dia a las 9:00H y a las 15:00H

			/**
			 * Devoluciones 
			 * 1. Leer continuamente la carpeta SSDEV del XRT
			 * 2. el fichero lo parseamos y vemos el prefijo
			 * 	2.1 Si no tiene prefijo porque copiar en SFTP de avatel en la carpeta treasura man
			 * 	2.2 Si tiene prefijo, hay que invocar a la API de devoluciones (preguntar a Juanma)
			 * 	2.3 Si todo ha ido bien, guardar el fichero en Treasure in
			 *  2.4 Si ha ido mal, guardar el fichero en carpeta errores
			 *  2.5 Guardar fichero logs en bi_logs de avatel: // Dev_xxxxx
			 *  2.6 Enviar correo electrónico a tesorería y tmb hay un campo que hay que crear Gossan
			 *  que seguro que estará GS_PARAM o editable x el operador que será el correo donde se enviará
			 *  la información de las devoluciones.
			 */

		}

	}







	private static void actualizarRemesasTratadas(Operador operador) {
		proceso.addLog("\t\t F - Actualizar Estado Remesas enviadas");

		for(int i = 0; i < operador.getListadoFicheros().size(); i++) {

			if(!operador.getListadoFicheros().get(i).isContieneErrores()) {
				utilidades.marcaRemesaTratada(operador,operador.getListadoFicheros().get(i).getIdRemesa());
			}

		}


	}


	private static void inicializarFicheroBiLog(Operador operador) {
		String nombreFichero = "";
		try {
			String name = "Rem_"+operador.getNombreOperador().toUpperCase()+"_"+utilidades.fechaHorasFicheroLog()+".txt";
			nombreFichero = Constants.PATH_LOGS_ENVIOS+name;
			operador.setNameFile(name);
			operador.setNombreFicheroLog(nombreFichero);
			FileWriter myWriter = new FileWriter(nombreFichero);
			myWriter.write("Resultado | Ruta |  Nombre Fichero | ID de la remesa | Fecha de procesamiento | Importe total de la remesa | Num recibos");
			myWriter.write("\n");
			myWriter.close();
			proceso.addLog("\t\t\t Z - Creado fichero: "+nombreFichero);
		} catch (IOException e) {
			proceso.addLog("\t\t\t Z - Error al crear el fichero: "+nombreFichero+": "+e.getMessage());

		}

	}


	private static void agregarLineaLog(String fichero, String linea) {
		try {


			File logsOp = new File(fichero);
			FileWriter fw = new FileWriter(logsOp, true);
			BufferedWriter bw = new BufferedWriter(fw);
			bw.write(linea);
			bw.newLine();
			bw.close();			

		} catch (IOException e) {
			proceso.addLog("\t\t\t Z - Error al añadir log en el fichero: "+fichero+": "+e.getMessage());
		}

	}

	private static void subirFicheroLogSFTPAvatel(Operador operador) {
		proceso.addLog("\t\t E - Subir fichero de logs al SFTP Avatel");

		try {


			for (Fichero ficheroLog : operador.getListadoFicheros()) {
				String creacionLinea = " | ";
				if(ficheroLog.isContieneErrores()) {

					creacionLinea="KO | "+ficheroLog.getRutaFichero()+" ";

				}


				creacionLinea+="| "+ficheroLog.getNombre()+" ";
				creacionLinea+="| "+ficheroLog.getIdRemesa()+" ";
				creacionLinea+="| "+ficheroLog.getFechaProcesamiento()+" ";
				creacionLinea+="| "+ficheroLog.getImporteTotal()+" ";
				creacionLinea+="| "+ficheroLog.getNumeroRecibos()+" ";

				agregarLineaLog(operador.getNombreFicheroLog(), creacionLinea);
				
				utilidades.setupJsch(Constants.USER_SFTP_AVATEL,Constants.HOST_SFTP_AVATEL,Constants.PASSWORD_SFTP_AVATEL);
				utilidades.conectarSFTP();
				proceso.addLog("\t\t\t E - Conexión establecida:  "+Constants.HOST_SFTP_AVATEL+"@"+Constants.USER_SFTP_AVATEL);

				utilidades.getChannelSftp().cd(Constants.PATH_BI_LOGS);
				proceso.addLog("\t\t\t E - cd:  "+Constants.PATH_BI_LOGS);
				
				utilidades.subirSFTP(operador.getNombreFicheroLog(),operador.obtenerNombreFicheroLog());
				proceso.addLog("\t\t\t E - Subido fichero log :  "+ficheroLog.getNombre()+" en el directorio: bi_logs ");
			}

		} catch (JSchException | SftpException e) {
			proceso.addLog("\t\t\t E - Error:  "+e.getMessage());

		}


	}

	private static void enviarCorreo(Operador operador) {
		proceso.addLog("\t\t G - Envia correo de notificación");
		utilidades.enviarCorreo(operador);
		proceso.addLog("\t\t G - Correos enviados satifastoriamente");
	}


	private static void subirFicheroSFTPAvatel(Operador operador) {
		proceso.addLog("\t\t D - Subir ficheros nuevos al SFTP Avatel");
		String nombreFichero = "";
		try {

			utilidades.setupJsch(Constants.USER_SFTP_AVATEL,Constants.HOST_SFTP_AVATEL,Constants.PASSWORD_SFTP_AVATEL);
			utilidades.conectarSFTP();
			proceso.addLog("\t\t\t D - Conexión establecida:  "+Constants.HOST_SFTP_AVATEL+"@"+Constants.USER_SFTP_AVATEL);

			
			utilidades.getChannelSftp().cd(Constants.PATH_TREASURE_OUT);
			proceso.addLog("\t\t\t D - cd:  "+Constants.PATH_TREASURE_OUT);

			File ficheros = new File(Constants.PATH_TMP_FILES);

			for (final File fileEntry : ficheros.listFiles()) {
				nombreFichero = fileEntry.getName();
				utilidades.subirSFTP(fileEntry.getAbsolutePath(),fileEntry.getName());
				proceso.addLog("\t\t\t D - Subido fichero:  "+fileEntry.getName()+" en el directorio: treasure_out ");
			}

		} catch (JSchException | SftpException e) {
			Fichero fit = operador.getListadoFicheros().get(operador.obtenerIndiceFichero(nombreFichero));
			fit.setContieneErrores(true);
			proceso.addLog("\t\t\t D - Error:  "+e.getMessage());

		}

	}


	private static void subirFicherosSFTPXRT(Operador operador) {

		proceso.addLog("\t\t C - Subir ficheros nuevos al SFTP XRT");
		String nombreFichero = "";
		try {


			utilidades.setupJschXRT(Constants.USER_SFTP_XRT, Constants.HOST_SFTP_XRT, Constants.PASSWORD_SFTP_XRT);
			utilidades.conectarSFTPXRT();
			proceso.addLog("\t\t\t C - Conexión establecida:  "+Constants.HOST_SFTP_XRT+"@"+Constants.USER_SFTP_XRT);

			if(modoTest) {
				utilidades.getChannelSftpXRT().cd(Constants.PATH_XRT_TEST);
			}else {
				utilidades.getChannelSftpXRT().cd(Constants.PATH_XRT_SSD);
			}

			File ficheros = new File(Constants.PATH_TMP_FILES);

			for (final File fileEntry : ficheros.listFiles()) {
				nombreFichero = fileEntry.getName();
				utilidades.subirSFTPXRT(fileEntry.getAbsolutePath(),fileEntry.getName());
				proceso.addLog("\t\t\t C - Subido fichero:  fileEntry.getName() en el directorio: "+((modoTest)?Constants.PATH_XRT_TEST:Constants.PATH_XRT_SSD));
			}

		} catch (JSchException | SftpException e) {
			Fichero fit = operador.getListadoFicheros().get(operador.obtenerIndiceFichero(nombreFichero));
			fit.setContieneErrores(true);
			proceso.addLog("\t\t\t C - Error:  "+e.getMessage());
		}


	}


	private static void eliminarCaracteresEspeciales(Operador operador) {
		proceso.addLog("\t\t B - Eliminar carácteres especiales");

		File ficheros = new File(Constants.PATH_TMP_FILES);
		try {
			proceso.eliminarCaracteres(ficheros,operador);
		} catch (IOException e) {
			proceso.addLog("\t\t\t B - Error: "+e.getMessage());
		}

	}


	private static void leerFicherosNuevos(Operador operador) {

		proceso.addLog("\t\t A - Leer ficheros nuevos");

		if(operador.getListadoFicheros()!=null && !operador.getListadoFicheros().isEmpty()) {

			try {

				utilidades.setupJsch(Constants.USER_SFTP_AVATEL,Constants.HOST_SFTP_AVATEL,Constants.PASSWORD_SFTP_AVATEL);
				utilidades.conectarSFTP();
				proceso.addLog("\t\t\t A - Conexión establecida:  "+Constants.HOST_SFTP_AVATEL+"@"+Constants.USER_SFTP_AVATEL);
				utilidades.getChannelSftp().cd(operador.getPathRemesas());
				proceso.addLog("\t\t\t A - cd  "+operador.getPathRemesas());

				for(int i = 0; i < operador.getListadoFicheros().size(); i++) {

					Fichero fichero = operador.getListadoFicheros().get(i);

					InputStream io = utilidades.getChannelSftp().get(fichero.getNombre());

					File file = new File(Constants.PATH_TMP_FILES+fichero.getNombre());

					try {
						OutputStream outputStream = new FileOutputStream(file);
						IOUtils.copy(io, outputStream);
						proceso.addLog("\t\t\t A - obtenemos:  "+fichero.getNombre());
					}catch(IOException e) {
						fichero.setContieneErrores(true);
						int indice = operador.obtenerIndiceFichero(fichero.getNombre());
						operador.getListadoFicheros().remove(indice);
						operador.getListadoFicheros().add(indice, fichero);
						proceso.addLog("\t\t\t A - Error en el fichero : "+fichero.getNombre()+" : "+e.getMessage());
					}

				}


			} catch (JSchException | SftpException e) {
				proceso.addLog("\t\t\t A - Error:  "+e.getMessage());

			}

			utilidades.desconectarSFTP();

		}else {
			proceso.addLog("\t\t\t A - No hay ficheros nuevos que leer");
		}


	}


	private static void obtenerFicherosBBDD(Operador operador) {

		operador.setListadoFicheros(new ArrayList<Fichero>());
		
		// limpiamos carpeta tmp
		
		limpiarCarpetaTemporal(operador);
		
		proceso.addLog("\t\t Z - Obtener Ficheros de BBDD");

		try {

			ObjectMapper objectMapper = new ObjectMapper();
			String token = utilidades.loginToken(operador,true);
			proceso.addLog("\t\t\t Z - Token obtenido: "+token);
			RemesaInfoDTO informacion = objectMapper.readValue(utilidades.sendGET(token,"http://"+operador.getUrl()+"/be-gossan/api/app/xrt/remesas/info"), RemesaInfoDTO.class);

			if(informacion!=null) {	

				operador.setPathRemesas(informacion.getPathRemesasGeneradas());
					
				if(informacion.getNombreOperador()!=null) {
					operador.setNombreOperador(informacion.getNombreOperador());
				}else {
					operador.setNombreOperador("OPERADOR");
				}
					
				if(informacion.getFicherosPendientes()!=null && !informacion.getFicherosPendientes().isEmpty()) {
					
					for(int i = 0; i < informacion.getFicherosPendientes().size(); i++){

						proceso.addLog("\t\t\t Z - Obtenido fichero: "+informacion.getFicherosPendientes().get(i)+".xml");
						
						Fichero fichero = new Fichero(informacion.getFicherosPendientes().get(i)+".xml");
						
						operador.getListadoFicheros().add(fichero);

					}
				}

			}

		}catch(Exception e) {
			operador.setOperadorValido(false);
			proceso.addLog("\t\t\t Z - Error: "+e.getMessage());
		}

	}

	private static void limpiarCarpetaTemporal(Operador operador) {
		try {
			FileUtils.cleanDirectory(new File(Constants.PATH_TMP_FILES));
		} catch (IOException e) {
			operador.setOperadorValido(false);
			proceso.addLog("\t\t\t Z - Error al limpiar directorio tmp: "+e.getMessage());
		} 
	}


	private void preiniciarProceso() throws IOException, JSchException {
		utilidades = new Utils();
		if(!Files.exists(Path.of(Constants.PATH_LOGS_APP+utilidades.getFechaSubGuiones()+".log")))
			Files.createFile(Path.of(Constants.PATH_LOGS_APP+utilidades.getFechaSubGuiones()+".log"));
		cargarJsonMapeos();		 
	}


	private void addLog(String string) {
		string+="\n";

		try {
			Files.write(Paths.get(Constants.PATH_LOGS_APP+utilidades.getFechaSubGuiones()+".log"),string.getBytes(),StandardOpenOption.APPEND);
		}catch (IOException e) {
			System.out.println(e);
		}

	}





	public void eliminarCaracteres(File ficheros, Operador operador) throws FileNotFoundException, IOException {

		StringBuffer sb=new StringBuffer();  
		
		if(operador.getListadoFicheros()!=null && !operador.getListadoFicheros().isEmpty()) {
		
		for (final File fileEntry : ficheros.listFiles()) {
			
			if (fileEntry.isDirectory()) {
				eliminarCaracteres(fileEntry,operador);
			} else {

					proceso.addLog("\t\t\t B - Tratamos el fichero: "+fileEntry.getName());

					try (BufferedReader br = new BufferedReader(new FileReader(fileEntry))) {
						//TODO ver como hacemos el tema del reemplazo y eliminado de los anteriores
						String nombreFichero = Constants.PATH_TMP_FILES+"\\new_"+fileEntry.getName();

						FileWriter myWriter = new FileWriter(nombreFichero);

						String line;
						boolean caracteresEspeciales = false;

						int indiceFichero = operador.obtenerIndiceFichero(fileEntry.getName());

						while ((line = br.readLine()) != null) {

							line = new String(line.getBytes(), "UTF-8");

							if(line!=null && line.contains("<MsgId>")) {
								String codigoRemesa = line;
								codigoRemesa = codigoRemesa.replace("<MsgId>","");
								codigoRemesa = codigoRemesa.replace("</MsgId>", "");
								codigoRemesa = codigoRemesa.trim();
								operador.getListadoFicheros().get(indiceFichero).setIdRemesa(codigoRemesa);
							}

							operador.getListadoFicheros().get(indiceFichero).setFechaProcesamiento(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));

							if(ProcesoRemesa.modoTest) {
								operador.getListadoFicheros().get(indiceFichero).setRutaFichero(Constants.PATH_XRT_TEST+"/"+fileEntry.getName());	
							}else {
								operador.getListadoFicheros().get(indiceFichero).setRutaFichero(Constants.PATH_XRT_SSD+"/"+fileEntry.getName());	
							}


							if(line!=null && line.contains("<CtrlSum>")) {
								String cantidad = line;
								cantidad = cantidad.replace("<CtrlSum>","");
								cantidad = cantidad.replace("</CtrlSum>","");
								operador.getListadoFicheros().get(indiceFichero).setImporteTotal(cantidad.trim()+ " EUR");
							}


							if(line!=null && line.contains("<NbOfTxs>")) {
								String numRecibos = line;
								numRecibos = numRecibos.replace("<NbOfTxs>","");
								numRecibos = numRecibos.replace("</NbOfTxs>","");
								operador.getListadoFicheros().get(indiceFichero).setNumeroRecibos(numRecibos.trim());
							}

							if(contieneCaracteresEspeciales(line)) {
								caracteresEspeciales = true;
								proceso.addLog("\t\t\t\t B - SI contiene caracteres especiales: "+line);
								line = quitarCarecteresEspeciales(line);
								proceso.addLog("\t\t\t\t B - Línea reemplazada por: "+line);
							}

							sb.append(line);       
							sb.append("\n");     


						}

						if(!caracteresEspeciales) {
							proceso.addLog("\t\t\t\t B - NO contiene caracteres especiales: ");
						}

						myWriter.write(sb.toString());
						myWriter.close();
						//eliminarFichero(fileEntry);
						//renombrarFichero(fileEntry, ficheros.getName());



					}catch (Exception e) {
						int indice = operador.obtenerIndiceFichero(fileEntry.getName());
						Fichero fichero = operador.getListadoFicheros().get(indice);
						fichero.setContieneErrores(true);
						operador.getListadoFicheros().remove(indice);
						operador.getListadoFicheros().add(indice, fichero);
						proceso.addLog("\t\t\t B - Error fichero: "+fileEntry.getName()+", "+e.getMessage());
					}

				}



			}

		}

	}


	private void eliminarFichero(File fileEntry) {
		fileEntry.delete();
	}

	private void renombrarFichero(File fileEntry, String nuevoNombre) {
		fileEntry.renameTo(new File(fileEntry.getPath()+"\\"+nuevoNombre));
	}



	private boolean contieneCaracteresEspeciales(String line) {
		return line.contains("ñ") || line.contains("Ñ") || line.contains("ç") || line.contains("Ç");
	}


	private String quitarCarecteresEspeciales(String texto) {
		return texto.replace("ñ","n").replace("Ñ","N").replace("ç","c").replace("Ç","C");
	}

	private  void cargarJsonMapeos() throws FileNotFoundException, IOException {

		utilidades.setMapeo(new HashMap<String, Operador>());

		File fileJson = new File(Constants.PATH_JSON_MAPEOS);
		
		String s = "";

		try (BufferedReader br = new BufferedReader(new FileReader(fileJson))) {

			String line = "";

			while ((line = br.readLine()) != null) {
				s+=line;	
			}

			br.close();
		}
		

		Object obj = JSONValue.parse(s);
		
		JSONObject objeto = (JSONObject) obj;

		JSONArray array = (JSONArray) objeto.get("operadores");

		for(int i = 0 ; i < array.size(); i++) {

			JSONObject objTemp = (JSONObject) array.get(i);		

			Operador op = new Operador();
			op.setUrl(objTemp.get("url").toString());
			op.setUser(objTemp.get("username").toString());
			op.setPassword(objTemp.get("password").toString());

			utilidades.getMapeo().put(Integer.toString(i),op);


		}


	}


}
