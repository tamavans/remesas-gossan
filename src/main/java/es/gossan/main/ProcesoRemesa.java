package es.gossan.main;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Vector;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import com.fasterxml.jackson.core.JsonParser.Feature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcraft.jsch.ChannelSftp.LsEntry;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.SftpException;

import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.co.cobros.RemesaInfoDTO;
import es.gossan.dto.Fichero;
import es.gossan.dto.Operador;
import es.gossan.util.Constants;
import es.gossan.util.Utils;

public class ProcesoRemesa {

    public ProcesoRemesa() throws IOException, JSchException {
        preiniciarProceso();
    }

    boolean moverManual = false;
    boolean esTratado = false;
    static ProcesoRemesa proceso = null;
    private static Utils utilidades;
    static boolean modoTest = false;

    public static void main(String[] args) throws IOException, JSchException, SftpException {

        proceso = new ProcesoRemesa();

        /**
         * Parámetros de entrada:
         * 
         * -proceso: Posibles valores: "envio" o "devoluciones". Indica si debe hacerse el envio o las devoluciones de las remesas respectivamente
         * 
         * -t: Activar modo test (copia ficheros en la carpeta TEST de XRT)
         */

        proceso.addLog(Constants.CARACTERES_IMPRESION_INICIO);
        proceso.addLog("Se inicia el proceso de envio/devoluciones de Remesas: " + utilidades.getFechaConHoras());
        proceso.addLog("############ Parámetros recibidos ############");

        if (args != null && args.length != 0) {

            modoTest = false;

            if (args[1] != null && args[1].equals("-t")) {

                modoTest = true;
                proceso.addLog("-t: Se activa el modo test");

            }

            if (args[0] != null && args[0].contains("-proceso")) {

                if (args[0].split("=")[1].equals("envio")) {

                    proceso.addLog("-proceso=envio: Se inicia proceso de envío de remesas");

                    iniciarProceso("envio");

                } else if (args[0].split("=")[1].equals("devoluciones")) {

                    proceso.addLog("-proceso=devoluciones: Se inicia proceso de devolución de remesas");

                    iniciarProceso("devoluciones");

                } else {
                    proceso.addLog("Error: El valor del parámetro -proceso no es válido");
                }

            } else {
                proceso.addLog("Error: Falta el parámetro de entrada: \"-proceso\"");
            }

        } else {

            proceso.addLog("Error: No se reciben parámetros de entrada");

        }

        proceso.addLog(Constants.CARACTERES_IMPRESION_INICIO);
        proceso.addLog("Finalizado el proceso de envio/devoluciones de Remesas");

        System.exit(0);

    }

    private static void iniciarProceso(String modo) {

        proceso.addLog("############ Configuración ############");

        proceso.addLog("\t- PATH_JSON_MAPEOS: " + Constants.PATH_JSON_MAPEOS);
        proceso.addLog("\t- PATH_LOGS_ENVIOS: " + Constants.PATH_LOGS_ENVIOS);
        proceso.addLog("\t- PATH_LOGS_APP: " + Constants.PATH_LOGS_APP);
        proceso.addLog("\t- PATH_TMP_FILES: " + Constants.PATH_TMP_FILES);
        proceso.addLog("\t- PATH_XRT_TEST: " + Constants.PATH_XRT_TEST);
        proceso.addLog("\t- PATH_XRT_SSD: " + Constants.PATH_XRT_SSD);
        proceso.addLog("\t- USER_SFTP_XRT: " + Constants.USER_SFTP_XRT);
        proceso.addLog("\t- HOST_SFTP_XRT: " + Constants.HOST_SFTP_XRT);
        proceso.addLog("\t- PUERTO_XRT: " + Constants.PUERTO_XRT);
        proceso.addLog("\t- PATH_TREASURE_OUT: " + Constants.PATH_TREASURE_OUT);
        proceso.addLog("\t- PATH_XRT_BI_LOGS: " + Constants.PATH_BI_LOGS);
        proceso.addLog("\t- USER_SFTP_AVATEL: " + Constants.USER_SFTP_AVATEL);
        proceso.addLog("\t- HOST_SFTP_AVATEL: " + Constants.HOST_SFTP_AVATEL);
        proceso.addLog("\t- PORT_SFTP_AVATEL: " + Constants.PORT_SFTP_AVATEL);
        proceso.addLog("\t - Configuración Mail:");
        proceso.addLog("\t\t- FROM: Valor establecido por GS_PARAM: app.cliente.email.usr");
        proceso.addLog("\t\t- FROM_NAME: " + Constants.FROM_NAME);
        proceso.addLog("\t\t- REPLY: " + Constants.REPLY);
        proceso.addLog("\t\t- REPLY_NAME: " + Constants.REPLY_NAME);
        proceso.addLog("\t\t- SUBJECT: " + Constants.SUBJECT);
        proceso.addLog("\t\t- TEMPLATE: " + Constants.TEMPLATE);
        proceso.addLog("\t\t- SEND_TO: " + Constants.SEND_TO);
        proceso.addLog("\t\t- TITLE: " + Constants.TITLE);

        if (modo.equals("envio")) {

            proceso.addLog("############ Proceso envío remesas ############");

            int indice = 1;

            for (Entry<String, Operador> servidores : utilidades.getMapeo().entrySet()) {

                Operador operador = servidores.getValue();

                proceso.addLog("###  Operador: " + indice + " ###");

                limpiarCarpetaTemporal(operador);

                obtenerFicherosBBDD(operador);

                if (operador.isOperadorValido() && !operador.getListadoFicheros().isEmpty()) {

                    inicializarFicheroBiLog(operador);

                    leerFicherosNuevos(operador);

                    obtenerInformacionFichero(operador);

                    subirFicherosSFTPXRT(operador);

                    subirFicheroSFTPAvatel(operador);

                    subirFicheroLogSFTPAvatel(operador);

                    actualizarRemesasTratadas(operador);

                    enviarCorreo(operador);

                    proceso.addLog("\n");

                }

                indice++;
            }

        } else {
        	
            proceso.addLog("############ Proceso devoluciones remesas ############");

            limpiarCarpetaTemporal(new Operador());

            List<Fichero> listadoFicheros = new ArrayList<Fichero>();

            listadoFicheros = leerSSDEVXRT();

            parsearFicherosSSDEV(listadoFicheros);

          for (Entry<String, Operador> servidores : utilidades.getMapeo().entrySet()) {
                Operador operador = servidores.getValue();
                obtenerFicherosBBDD(operador);
            }
           
            boolean todoCorrecto = procesarFicherosSSDEV(listadoFicheros);
            
             
            if (todoCorrecto) {
                subirFicheroDevBiLogsAvatel(listadoFicheros);
                enviarCorreoDevoluciones(listadoFicheros);
              }
        }

    }



	private static void enviarCorreoDevoluciones(List<Fichero> listadoFicheros) {

        proceso.addLog("\t\t F - Envia correo de notificación de devoluciones");

        try {
			utilidades.enviarCorreoDevoluciones(listadoFicheros);
			proceso.addLog("\t\t F - Correo enviado satifastoriamente");
		} catch (Exception e) {
			proceso.addLog("\t\t F - Error a enviar correo:  ",e);
		}

        

    }

    private static void subirFicheroDevBiLogsAvatel(List<Fichero> listadoFicheros) {

        proceso.addLog("\t\t  E. Subimos Bi_logs en SFTP AVATEL");

        List<Operador> listadoFicherosOperadores = new ArrayList<>();

        try {
            int indice = 1;
            int counterLog = 1;
            for (Fichero ficheroLog : listadoFicheros) {

                Operador op = buscarOperadorByPrefijo(ficheroLog.getIdRemesa());
                
                
                // es un fichero que no tiene prefijo y no lo hemos identificado. Por defecto le establecemos el nombre de "SIN_OP"
                if (op == null) {
                    op = new Operador();
                    op.setNombreOperador("SIN_OP_" + indice);
                }

                inicializarFicheroDevBiLog(op,counterLog);
                counterLog++;
                op.setNombreSufijoFicheroDev(ficheroLog.getNombre());
                listadoFicherosOperadores.add(op);

                // Resultado | Tipo Error | Ruta| Nombre Fichero | ID de la remesa | Fecha de procesamiento | Importe total de la remesa | Num recibos

                String creacionLinea = "OK | | ";
                if (ficheroLog.isContieneErrores()) {
                	
                    creacionLinea = "KO | ";  
                    
                    if(ficheroLog.getTipoError().equals("Error carga Api")) {
                    	
                    	if(ficheroLog.getListadoErroresAPI()!=null && !ficheroLog.getListadoErroresAPI().isEmpty()) {
                    		
                    		for(int i = 0 ; i < ficheroLog.getListadoErroresAPI().size(); i++) {
                    			creacionLinea = "KO | ";  
                    			creacionLinea+=" "+ficheroLog.getListadoErroresAPI().get(i)+" | ";
                    			creacionLinea += "/return_errors ";
                                ficheroLog.setRutaFichero("/return_errors");
                                creacionLinea += "| " + ficheroLog.getNombre() + " ";
                                creacionLinea += "| " + ficheroLog.getIdRemesa() + " ";
                                creacionLinea += "| " + ficheroLog.getFechaProcesamiento() + " ";
                                creacionLinea += "| " + ficheroLog.getImporteTotal() + " ";
                                creacionLinea += "| " + ficheroLog.getNumeroRecibos() + " ";
                                agregarLineaLog(op.getNombreFicheroLog(), creacionLinea);
                    			
                    			
                    		}
                    		
                    	}
                    	
                    }else {
                    	
                    	creacionLinea+=ficheroLog.getTipoError() + " | ";
                    	ficheroLog.setRutaFichero("/treasure_man");
                        creacionLinea += "/treasure_man ";
                        creacionLinea += "| " + ficheroLog.getNombre() + " ";
                        creacionLinea += "| " + ficheroLog.getIdRemesa() + " ";
                        creacionLinea += "| " + ficheroLog.getFechaProcesamiento() + " ";
                        creacionLinea += "| " + ficheroLog.getImporteTotal() + " ";
                        creacionLinea += "| " + ficheroLog.getNumeroRecibos() + " ";

                        agregarLineaLog(op.getNombreFicheroLog(), creacionLinea);
                    	
                    	
                    	
                    }

                   
                }else {
                	
                	creacionLinea += "| " + ficheroLog.getNombre() + " ";
                    creacionLinea += "| " + ficheroLog.getIdRemesa() + " ";
                    creacionLinea += "| " + ficheroLog.getFechaProcesamiento() + " ";
                    creacionLinea += "| " + ficheroLog.getImporteTotal() + " ";
                    creacionLinea += "| " + ficheroLog.getNumeroRecibos() + " ";
                    
                    agregarLineaLog(op.getNombreFicheroLog(), creacionLinea);
                }

               

                indice++;
            }

            utilidades.setupJsch(Constants.USER_SFTP_AVATEL, Constants.HOST_SFTP_AVATEL, Constants.PASSWORD_SFTP_AVATEL, 22);
            utilidades.conectarSFTP();
            proceso.addLog("\t\t\t D - Conexión establecida:  " + Constants.HOST_SFTP_AVATEL + "@" + Constants.USER_SFTP_AVATEL);

            utilidades.getChannelSftp().cd(Constants.PATH_BI_LOGS);
            proceso.addLog("\t\t\t D - cd:  " + Constants.PATH_BI_LOGS);

            for (int i = 0; i < listadoFicherosOperadores.size(); i++) {
            	
            	String nombreSubida = replaceLastCharacters(9,listadoFicherosOperadores.get(i).obtenerNombreFicheroLog(),listadoFicherosOperadores.get(i).getNombreSufijoFicheroDev().replace(".xml","")+".txt");
            	
                utilidades.subirSFTP(listadoFicherosOperadores.get(i).getNombreFicheroLog(),nombreSubida);
                proceso.addLog("\t\t\t D - Subido fichero log :  " + nombreSubida
                        + " en el directorio: bi_logs ");

            }

        } catch (Exception e) {
            proceso.addLog("\t\t\t D - Error:  " , e);
        }

    }
    
    public static String replaceLastCharacters(int numCaracters, String s, String reemplazo) {
        int length = s.length();
        return s.substring(0, length - numCaracters) + reemplazo;
    }

    private static boolean procesarFicherosSSDEV(List<Fichero> listadoFicheros) {

        boolean todoCorrecto = true;

        proceso.addLog("\t\t  C. Procesar ficheros SSDEV XRT");

        if (listadoFicheros != null && !listadoFicheros.isEmpty()) {

            try {
            	
                utilidades.setupJsch(Constants.USER_SFTP_AVATEL, Constants.HOST_SFTP_AVATEL, Constants.PASSWORD_SFTP_AVATEL, 22);
                utilidades.conectarSFTP();
                proceso.addLog("\t\t\t C - Conexión establecida:  " + Constants.HOST_SFTP_AVATEL + "@" + Constants.USER_SFTP_AVATEL);

                for (int i = 0; i < listadoFicheros.size(); i++) {

                    if (!listadoFicheros.get(i).isContieneErrores()) {

                        proceso.addLog("\t\t\t  C. Tratamos el fichero: " + listadoFicheros.get(i).getNombre() + " con mgsId: "
                                + listadoFicheros.get(i).getIdRemesa());
                        proceso.addLog("\t\t\t\t  C. Comprobamos si contiene prefijo: " + listadoFicheros.get(i).getNombre());

                        try {

                            if (!tienePrefijo(listadoFicheros.get(i).getIdRemesa())) {

                                proceso.addLog("\t\t\t\t  C. NO contiene prefijo. Movemos fichero a treasure_man");

                                // PRO
                                utilidades.getChannelSftp().cd(Constants.PATH_TREASURE_MAN);
                                proceso.addLog("\t\t\t\t  C. cd " + Constants.PATH_TREASURE_MAN);

                                  // TESTER
                                 //utilidades.getChannelSftp().cd("/home/gossan/testAvatelRemesado/treasure_man");
                                 //proceso.addLog("\t\t\t\t C. cd /home/gossan/testAvatelRemesado/treasure_man");
                                
                                File fileEntry = new File(Constants.PATH_TMP_FILES + listadoFicheros.get(i).getNombre());
                                utilidades.subirSFTP(fileEntry.getAbsolutePath(), fileEntry.getName());
                                listadoFicheros.get(i).setContieneErrores(true);
                                listadoFicheros.get(i).setTipoError("Revisión Manual");
                                proceso.addLog("\t\t\t\t  C. Subido el fichero " + fileEntry.getName());

                            } else {

                                // si tiene prefijo, invocar API de devoluciones que pertoque (segun prefijo)
                                proceso.addLog("\t\t\t\t  C. SI contiene prefijo. Llamamos a la API devoluciones");

                                try {

                                    File fileEntry = new File(Constants.PATH_TMP_FILES + listadoFicheros.get(i).getNombre());

                                    Operador op = null;
                                    op=	buscarOperadorByPrefijo(listadoFicheros.get(i).getIdRemesa());
                                    
                                    List<ErroresRecepcionCSBDTO> listadoErrores = utilidades.devolverRemesa(op, fileEntry);

                                    if (listadoErrores != null && !listadoErrores.isEmpty()) {

                                        proceso.addLog("\t\t\t\t  C. Recibimos errores de la API: ");
                                        
                                        for (ErroresRecepcionCSBDTO erroresRecepcionCSBDTO : listadoErrores) {
                                            proceso.addLog("\t\t\t\t\t  C. Error: " + erroresRecepcionCSBDTO.getCodigo() + " -> "
                                                    + erroresRecepcionCSBDTO.getDetalleError());
                                            
                                            listadoFicheros.get(i).getListadoErroresAPI().add(erroresRecepcionCSBDTO.getCodigo()+" -> "+erroresRecepcionCSBDTO.getDetalleError());
                                        }

                                        throw new Exception("API devoluciones contiene errores");
                                    }

                                    // PRO
                                    utilidades.getChannelSftp().cd(Constants.PATH_TREASURE_IN);
                                    proceso.addLog("\t\t\t\t  C. cd " + Constants.PATH_TREASURE_IN);

                                    // TESTER
                                    // utilidades.getChannelSftp().cd("/home/gossan/testAvatelRemesado/treasure_in");
                                    //proceso.addLog("\t\t\t\t C. cd /home/gossan/testAvatelRemesado/treasure_in");

                                    utilidades.subirSFTP(fileEntry.getAbsolutePath(), fileEntry.getName());
                                    proceso.addLog("\t\t\t\t  C. Subido el fichero " + listadoFicheros.get(i).getNombre() + " en treasure_in");

                                } catch (Exception e) {

                                    // si va mal, movemos fichero a la carpeta errores
                                    listadoFicheros.get(i).setContieneErrores(true);
                                    proceso.addLog("\t\t\t\t  C. Error: ",e);

                                    listadoFicheros.get(i).setTipoError("Error carga Api");
                                    proceso.addLog("\t\t\t\t  C. Movemos fichero a treasure_error");

                                    // PRO
                                    utilidades.getChannelSftp().cd(Constants.PATH_TREASURE_ERROR);
                                    proceso.addLog("\t\t\t\t  C. cd " + Constants.PATH_TREASURE_ERROR);

                                    // TESTER
                                    // utilidades.getChannelSftp().cd("/home/gossan/testAvatelRemesado/treasure_error");
                                    // proceso.addLog("\t\t\t\t C. cd /home/gossan/testAvatelRemesado/treasure_error");

                                    File fileEntry = new File(Constants.PATH_TMP_FILES + listadoFicheros.get(i).getNombre());
                                    utilidades.subirSFTP(fileEntry.getAbsolutePath(), fileEntry.getName());
                                    proceso.addLog("\t\t\t\t  C. Subido el fichero " + listadoFicheros.get(i).getNombre() + "  en treasure_error");
                                }

                            }

                        } catch (Exception e) {
                            //todoCorrecto = false;
                            proceso.addLog(
                                    "\t\t\t\t  C. Error al gestionar el fichero " + listadoFicheros.get(i).getNombre() + " :" ,e);
                            listadoFicheros.get(i).setContieneErrores(true);
                        }

                    }else {
                    	
                    	// mover a return_error porque los borra XRT
                    	try {
                    	 utilidades.getChannelSftp().cd(Constants.PATH_TREASURE_ERROR);
                    	 proceso.addLog("\t\t\t\t  C. El fichero " + listadoFicheros.get(i).getNombre() + " contiene errores");
                    	 File fileEntry = new File(Constants.PATH_TMP_FILES + listadoFicheros.get(i).getNombre());
                         utilidades.subirSFTP(fileEntry.getAbsolutePath(), fileEntry.getName());
                         proceso.addLog("\t\t\t\t  C. Subido el fichero " + listadoFicheros.get(i).getNombre() + "  en treasure_error");
                    	}catch(Exception e) {
                    		 proceso.addLog("\t\t\t\t  C. Error al mover a treasure_error " , e);
                    	}
                    	
                    }

                }

            } catch (JSchException e) {
                todoCorrecto = false;
                proceso.addLog("\t\t\t C - Error de conexión: " , e);
                for (int i = 0; i < listadoFicheros.size(); i++) {
                    listadoFicheros.get(i).setContieneErrores(true);
                }

            }
        }
        return todoCorrecto;
    }

    private static Operador buscarOperadorByPrefijo(String idRemesa) throws Exception {
        Operador op = null;
       
   	 for (Entry<String, Operador> servidores : utilidades.getMapeo().entrySet()) {

         Operador operador = servidores.getValue();
         
         if(!operador.isOperadorValido()) throw new Exception("El operador "+operador.getNombreOperador()+" no es valido");
        
         if (idRemesa!=null && idRemesa.contains(operador.getGsParams().get("PREFIJO_REMESA_SEPA"))) {
             return operador;
         }

     }

        return op;
    }

    private static boolean tienePrefijo(String idRemesa) throws Exception {
    	boolean tienePrefijo = false;
    		
    	 for (Entry<String, Operador> servidores : utilidades.getMapeo().entrySet()) {

             Operador operador = servidores.getValue();
             
             if(!operador.isOperadorValido()) {
            	 proceso.addLog("\t\t  B. El operador: "+operador.getUser()+" no es valido. Pero movemos fichero a gestionManual");
            	 return false;
             }
             
             if (idRemesa!=null && idRemesa.contains(operador.getGsParams().get("PREFIJO_REMESA_SEPA"))) {
                 return true;
             }

         }
    	
        return tienePrefijo;
    }

    private static void parsearFicherosSSDEV(List<Fichero> listadoFicheros) {

        proceso.addLog("\t\t  B. Parsear ficheros SSDEV XRT");

        if (listadoFicheros != null && !listadoFicheros.isEmpty()) {
            try {
            	
            	
            	//usar para apuntar nuestro SFTP
            	/*utilidades.setupJschXRT(Constants.USER_SFTP_AVATEL, Constants.HOST_SFTP_AVATEL, Constants.PASSWORD_SFTP_AVATEL);
            	utilidades.conectarSFTPXRT();
                utilidades.getChannelSftpXRT().cd("/treasure_out/temporal");
                proceso.addLog("\t\t  B. Nos dirigimoos a: cd " + Constants.PATH_XRT_SSDEV);*/
            	
                // PRO
                utilidades.setupJschXRT(Constants.USER_SFTP_XRT, Constants.HOST_SFTP_XRT, Constants.PASSWORD_SFTP_XRT);
                utilidades.conectarSFTPXRT();
                utilidades.getChannelSftpXRT().cd(Constants.PATH_XRT_SSDEV);
                proceso.addLog("\t\t  B. Nos dirigimoos a: cd " + Constants.PATH_XRT_SSDEV);

                // TESTER
                //utilidades.setupJsch("gossan","10.48.12.19","pascuaL",22);
                //utilidades.conectarSFTP();
                //utilidades.getChannelSftp().cd("/home/gossan/testAvatelRemesado/SSDEV");
                //proceso.addLog("\t\t B. Nos dirigimoos a: cd /home/gossan/testAvatelRemesado/SSDEV");
                //utilidades.setChannelSftpXRT(utilidades.getChannelSftp());
                
                for (int i = 0; i < listadoFicheros.size(); i++) {

                    try {

                        InputStream io = utilidades.getChannelSftpXRT().get(listadoFicheros.get(i).getNombre());
                        File file = new File(Constants.PATH_TMP_FILES + listadoFicheros.get(i).getNombre());
                        OutputStream outputStream = new FileOutputStream(file);
                        IOUtils.copy(io, outputStream);
                        String content = FileUtils.readFileToString(file, "ISO8859_1");
                        FileUtils.write(file, content, "UTF-8");
                        proceso.addLog("\t\t\t B - obtenemos:  " + listadoFicheros.get(i).getNombre());

                    } catch (IOException e) {

                        listadoFicheros.get(i).setContieneErrores(true);
                        proceso.addLog("\t\t\t B - Error en el fichero : " + listadoFicheros.get(i).getNombre(), e);

                    }

                    try {

                        File fileEntry = new File(Constants.PATH_TMP_FILES + listadoFicheros.get(i).getNombre());
                        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                        DocumentBuilder db = dbf.newDocumentBuilder();
                        Document doc = db.parse(new FileInputStream(fileEntry));
                        doc.normalize();
                        XPath xPath = XPathFactory.newInstance().newXPath();
                        String msgId = xPath.compile("//Document/CstmrPmtStsRpt/OrgnlGrpInfAndSts/OrgnlMsgId").evaluate(doc);
                        listadoFicheros.get(i).setIdRemesa(msgId);
                        proceso.addLog("\t\t\t\t B - Obtenido MsgId: " + msgId);

                        listadoFicheros.get(i).setFechaProcesamiento(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
                        listadoFicheros.get(i).setRutaFichero("/SSDEV/" + listadoFicheros.get(i).getNombre());
                        
                        String importeTotal = "";
                        
                        if(ProcesoRemesa.checkIfNodeExists(doc,"//Document/CstmrPmtStsRpt/OrgnlGrpInfAndSts/OrgnlCtrlSum")) {
                        	
                        	importeTotal = xPath.compile("//Document/CstmrPmtStsRpt/OrgnlGrpInfAndSts/OrgnlCtrlSum").evaluate(doc);
                        	
                        }else {
                        	importeTotal = "N/A";
                        }
                        
                        listadoFicheros.get(i).setImporteTotal(importeTotal);
                        
                        String numRecibos = "";
                        
                        if(ProcesoRemesa.checkIfNodeExists(doc,"//Document/CstmrPmtStsRpt/OrgnlGrpInfAndSts/OrgnlNbOfTxs")) {
                        	numRecibos = xPath.compile("//Document/CstmrPmtStsRpt/OrgnlGrpInfAndSts/OrgnlNbOfTxs").evaluate(doc);
                        	listadoFicheros.get(i).setNumeroRecibos(Integer.toString(Integer.parseInt(numRecibos)));
                        	
                        }else {
                        	numRecibos = "N/A";
                        	listadoFicheros.get(i).setNumeroRecibos("N/A");
                        }
            
                        
                        
                        proceso.addLog("\t\t\t\t B - Obtenido CtrlSum: " + importeTotal);
                        proceso.addLog("\t\t\t\t B - Obtenido NbOfTxs: " + numRecibos);

                    } catch (Exception e) {

                        listadoFicheros.get(i).setContieneErrores(true);
                        proceso.addLog(
                                "\t\t\t B - Error al obtener el MsgId del fichero : " + listadoFicheros.get(i).getNombre() + " : " ,e);

                    }
                }

            } catch (JSchException | SftpException e) {

                proceso.addLog("\t  B. Error al conectarse al SFTP de XRT: " ,e);

                for (int i = 0; i < listadoFicheros.size(); i++) {

                    listadoFicheros.get(i).setContieneErrores(true);

                }
            }
        }

    }
    
    
    private static boolean checkIfNodeExists(Document document, String xpathExpression) throws Exception 
    {
        boolean matches = false;
         
        // Create XPathFactory object
        XPathFactory xpathFactory = XPathFactory.newInstance();
 
        // Create XPath object
        XPath xpath = xpathFactory.newXPath();
 
        try {
            // Create XPathExpression object
            XPathExpression expr = xpath.compile(xpathExpression);
 
            // Evaluate expression result on XML document
            NodeList nodes = (NodeList) expr.evaluate(document, XPathConstants.NODESET);
             
            if(nodes != null  && nodes.getLength() > 0) {
                matches = true;
            }
 
        } catch (XPathExpressionException e) {
        	
        	
        	proceso.addLog(
                    "\t\t\t B - Al evualuar si existe el xPath : " + xpathExpression + " : " ,e);
        	
            e.printStackTrace();
        }
        return matches;
    }

    @SuppressWarnings("unchecked")
	private static List<Fichero> leerSSDEVXRT() {

        proceso.addLog("\t  A. Leer ficheros de la carpeta SSDEV de XRT");
        List<Fichero> listadoFicheros = new ArrayList<Fichero>();
        try {
        	
        	// UTILIZAR PARA APUNTAR A NUESTRO SFTP
        	
        	/*utilidades.setupJschXRT(Constants.USER_SFTP_AVATEL, Constants.HOST_SFTP_AVATEL, Constants.PASSWORD_SFTP_AVATEL);
            utilidades.conectarSFTPXRT();
            Vector<LsEntry> vectorFicheros = utilidades.getChannelSftpXRT().ls("/treasure_out/temporal");
            proceso.addLog("\t\t  A. Listamos ficheros: ls " + Constants.PATH_XRT_SSDEV);*/

            // PRO
              utilidades.setupJschXRT(Constants.USER_SFTP_XRT, Constants.HOST_SFTP_XRT, Constants.PASSWORD_SFTP_XRT);
              utilidades.conectarSFTPXRT();
              Vector<LsEntry> vectorFicheros = utilidades.getChannelSftpXRT().ls(Constants.PATH_XRT_SSDEV);
              proceso.addLog("\t\t  A. Listamos ficheros: ls " + Constants.PATH_XRT_SSDEV);

            // TESTER
             //utilidades.setupJsch("gossan","10.48.12.19","pascuaL",22);
             //utilidades.conectarSFTP();
             //Vector<LsEntry> vectorFicheros = utilidades.getChannelSftp().ls("/home/gossan/testAvatelRemesado/SSDEV");
             //proceso.addLog("\t\t A. Listamos ficheros: ls /home/gossan/testAvatelRemesado/SSDEV");

            if (vectorFicheros != null && !vectorFicheros.isEmpty()) {

                for (LsEntry entradaLS : vectorFicheros) {

                    if (entradaLS != null && entradaLS.getFilename().endsWith(".xml")) {
                        proceso.addLog("\t\t\t -A. Obtenemos fichero: " + entradaLS.getFilename());
                        listadoFicheros.add(new Fichero(entradaLS.getFilename()));
                    }

                }
            }

        } catch (JSchException | SftpException e) {
            proceso.addLog("\t  A. Error al conectarse al SFTP de XRT: ",e);
        }

        return listadoFicheros;
    }

    private static void actualizarRemesasTratadas(Operador operador) {
        proceso.addLog("\t\t F - Actualizar Estado Remesas enviadas");
       
		        for (int i = 0; i < operador.getListadoFicheros().size(); i++) {
		        	
		        	 try {
				            if (!operador.getListadoFicheros().get(i).isContieneErrores()) {
				                proceso.addLog("\t\t\t F - Actualizar Estado Remesa: " + operador.getListadoFicheros().get(i).getIdRemesa());
				
				                String idRemesa = operador.getListadoFicheros().get(i).getIdRemesa();
				                
				                
				                if (idRemesa!=null && idRemesa.contains("_")) {
				                    idRemesa = idRemesa.split("_")[1];
				                }
				                
				                if(idRemesa!=null) {
				                	idRemesa = idRemesa.replace(operador.getGsParams().get("PREFIJO_REMESA_SEPA").trim(),"").trim();
				                }
				
				                
									utilidades.marcaRemesaTratada(operador, idRemesa);
									
				           
								
				            }
		            
		        	 } catch (Exception e) {
			    			proceso.addLog("\t\t\t F - Error al actualizar la tramesa :",e);
			    	 }
		
		        }
        

    }

    private static void inicializarFicheroBiLog(Operador operador) {
        String nombreFichero = "";
        try {
            String name = operador.getNombreOperador().toUpperCase() + "_" + utilidades.fechaHorasFicheroLog() + ".txt";
            nombreFichero = Constants.PATH_LOGS_ENVIOS + name;
            operador.setNameFile("Rem_" + name);
            operador.setNombreFicheroLog(nombreFichero);
            FileWriter myWriter = new FileWriter(nombreFichero);
            myWriter.write(
                    "Resultado | Ruta |  Nombre Fichero | ID de la remesa | Fecha de procesamiento | Importe total de la remesa | Num recibos");
            myWriter.write("\n");
            myWriter.close();
            proceso.addLog("\t\t\t Z - Creado fichero: " + nombreFichero);
        } catch (IOException e) {
            proceso.addLog("\t\t\t Z - Error al crear el fichero: " + nombreFichero + ": " ,e);

        }

    }

    private static void inicializarFicheroDevBiLog(Operador operador, int counterLog) {
        String nombreFichero = "";
        try {
            String name = operador.getNombreOperador().toUpperCase() + "_" + utilidades.fechaHorasFicheroLog() + "_"+String.format("%05d" , counterLog)+".txt";
            nombreFichero = Constants.PATH_LOGS_ENVIOS_DEV + name;
            operador.setNameFile("Dev_" + name);
            operador.setNombreFicheroLog(nombreFichero);
            FileWriter myWriter = new FileWriter(nombreFichero);
            myWriter.write(
                    "Resultado | Tipo Error | Ruta| Nombre Fichero | ID de la remesa | Fecha de procesamiento | Importe total de la remesa | Num recibos");
            // myWriter.write("Resultado | Ruta | Nombre Fichero | ID de la remesa | Fecha de procesamiento | Importe total de la remesa | Num
            // recibos");
            myWriter.write("\n");
            myWriter.close();
            proceso.addLog("\t\t\t Z - Creado fichero: " + nombreFichero);
        } catch (IOException e) {
            proceso.addLog("\t\t\t Z - Error al crear el fichero: " + nombreFichero + ": " ,e);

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
            proceso.addLog("\t\t\t Z - Error al añadir log en el fichero: " + fichero + ": ", e);
        }

    }

    private static void subirFicheroLogSFTPAvatel(Operador operador) {
        proceso.addLog("\t\t E - Subir fichero de logs al SFTP Avatel");

        try {

            for (Fichero ficheroLog : operador.getListadoFicheros()) {
                String creacionLinea = "OK | ";
                if (ficheroLog.isContieneErrores()) {

                    creacionLinea = "KO | " + ficheroLog.getRutaFichero() + " ";

                }

                creacionLinea += "| " + ficheroLog.getNombre() + " ";
                creacionLinea += "| " + ficheroLog.getIdRemesa() + " ";
                creacionLinea += "| " + ficheroLog.getFechaProcesamiento() + " ";
                creacionLinea += "| " + ficheroLog.getImporteTotal() + " ";
                creacionLinea += "| " + ficheroLog.getNumeroRecibos() + " ";

                agregarLineaLog(operador.getNombreFicheroLog(), creacionLinea);

            }

            utilidades.setupJsch(Constants.USER_SFTP_AVATEL, Constants.HOST_SFTP_AVATEL, Constants.PASSWORD_SFTP_AVATEL, Constants.PORT_SFTP_AVATEL);
            utilidades.conectarSFTP();
            proceso.addLog("\t\t\t E - Conexión establecida:  " + Constants.HOST_SFTP_AVATEL + "@" + Constants.USER_SFTP_AVATEL);

            utilidades.getChannelSftp().cd(Constants.PATH_BI_LOGS);
            proceso.addLog("\t\t\t E - cd:  " + Constants.PATH_BI_LOGS);

            utilidades.subirSFTP(operador.getNombreFicheroLog(), operador.obtenerNombreFicheroLog());
            proceso.addLog("\t\t\t E - Subido fichero log :  " + operador.obtenerNombreFicheroLog() + " en el directorio: bi_logs ");

        } catch (JSchException | SftpException e) {
            proceso.addLog("\t\t\t E - Error:  " ,e);
        }

    }

    private static void enviarCorreo(Operador operador) {
        proceso.addLog("\t\t G - Envia correo de notificación del operador: " + operador.getNombreOperador());
        try {
			utilidades.enviarCorreo(operador);
			proceso.addLog("\t\t G - Correo enviado satifastoriamente");
		} catch (Exception e) {
			 proceso.addLog("\t\t G - Error al enviar el correo :",e);
		}
        
        
    }

    private static void subirFicheroSFTPAvatel(Operador operador) {
        proceso.addLog("\t\t D - Subir ficheros nuevos al SFTP Avatel");
        String nombreFichero = "";
        try {

            utilidades.setupJsch(Constants.USER_SFTP_AVATEL, Constants.HOST_SFTP_AVATEL, Constants.PASSWORD_SFTP_AVATEL, Constants.PORT_SFTP_AVATEL);
            utilidades.conectarSFTP();
            proceso.addLog("\t\t\t D - Conexión establecida:  " + Constants.HOST_SFTP_AVATEL + "@" + Constants.USER_SFTP_AVATEL);

            utilidades.getChannelSftp().cd(Constants.PATH_TREASURE_OUT);
            proceso.addLog("\t\t\t D - cd:  " + Constants.PATH_TREASURE_OUT);

            File ficheros = new File(Constants.PATH_TMP_FILES);

            for (final File fileEntry : ficheros.listFiles()) {
                nombreFichero = fileEntry.getName();

                try {
                    if (!operador.getListadoFicheros().get(operador.obtenerIndiceFichero(nombreFichero)).isContieneErrores()) {
                        utilidades.subirSFTP(fileEntry.getAbsolutePath(), fileEntry.getName());
                        proceso.addLog("\t\t\t D - Subido fichero:  " + fileEntry.getName() + " en el directorio: treasure_out ");
                    }
                } catch (Exception e) {
                    Fichero fit = operador.getListadoFicheros().get(operador.obtenerIndiceFichero(nombreFichero));
                    fit.setContieneErrores(true);
                    proceso.addLog("\t\t\t D - Error:  " ,e);
                }

            }

        } catch (JSchException | SftpException e) {
            proceso.addLog("\t\t\t D - Error al conectar con SFTP AVATEL:  " ,e);
            for (int i = 0; i < operador.getListadoFicheros().size(); i++) {
                operador.getListadoFicheros().get(i).setContieneErrores(true);
            }
        }

    }

    private static void subirFicherosSFTPXRT(Operador operador) {

        proceso.addLog("\t\t C - Subir ficheros nuevos al SFTP XRT");
        String nombreFichero = "";
        try {

            utilidades.setupJschXRT(Constants.USER_SFTP_XRT, Constants.HOST_SFTP_XRT, Constants.PASSWORD_SFTP_XRT);
            utilidades.conectarSFTPXRT();
            proceso.addLog("\t\t\t C - Conexión establecida:  " + Constants.HOST_SFTP_XRT + "@" + Constants.USER_SFTP_XRT);

            if (modoTest) {
                utilidades.getChannelSftpXRT().cd(Constants.PATH_XRT_TEST);
            } else {
                utilidades.getChannelSftpXRT().cd(Constants.PATH_XRT_SSD);
            }

            File ficheros = new File(Constants.PATH_TMP_FILES);

            for (final File fileEntry : ficheros.listFiles()) {
                nombreFichero = fileEntry.getName();
                try {

                    if (!operador.getListadoFicheros().get(operador.obtenerIndiceFichero(nombreFichero)).isContieneErrores()) {
                        utilidades.subirSFTPXRT(fileEntry.getAbsolutePath(), fileEntry.getName());
                        proceso.addLog("\t\t\t C - Subido fichero: " + fileEntry.getName() + " en el directorio: "
                                + ((modoTest) ? Constants.PATH_XRT_TEST : Constants.PATH_XRT_SSD));
                    }

                } catch (Exception e) {

                    Fichero fit = operador.getListadoFicheros().get(operador.obtenerIndiceFichero(nombreFichero));
                    fit.setContieneErrores(true);
                    proceso.addLog("\t\t\t C - Error:  " ,e);
                }

            }

        } catch (JSchException | SftpException e) {
            proceso.addLog("\t\t\t C - Error al conectar con SFTP XRT:  " ,e);
            for (int i = 0; i < operador.getListadoFicheros().size(); i++) {
                operador.getListadoFicheros().get(i).setContieneErrores(true);
            }

        }

    }

    private static void obtenerInformacionFichero(Operador operador) {
        proceso.addLog("\t\t B - Obtener información fichero");

        File ficheros = new File(Constants.PATH_TMP_FILES);
        try {
            proceso.obtenerInformacionFichero(ficheros, operador);
        } catch (IOException e) {
            proceso.addLog("\t\t\t B - Error: " ,e);
        }

    }

    private static void leerFicherosNuevos(Operador operador) {

        proceso.addLog("\t\t A - Leer ficheros nuevos");

        if (operador.getListadoFicheros() != null && !operador.getListadoFicheros().isEmpty()) {

            try {
            	proceso.addLog("\\t\\t\\t Operador: "+operador.getUrl()+" / "+operador.getUser()+" / "+operador.getPassword());
            	proceso.addLog("\t\t\t Intentamos conectarnos a: sftp -P "+operador.getPuertoSSH()+" -o StrictHostKeyChecking=no "+operador.getUserSSH()+"@"+operador.getIpSSH()+" --> Pass: "+operador.getPasswordSSH());
                utilidades.setupJsch(operador.getUserSSH(), operador.getIpSSH(), operador.getPasswordSSH(),
                        Integer.parseInt(operador.getPuertoSSH()));
                
                utilidades.conectarSFTP();
                proceso.addLog("\t\t\t A - Conexión establecida:  " + operador.getIpSSH() + "@" + operador.getUserSSH());
                utilidades.getChannelSftp().cd(operador.getPathRemesas());
                proceso.addLog("\t\t\t A - cd  " + operador.getPathRemesas());

                for (int i = 0; i < operador.getListadoFicheros().size(); i++) {

                    Fichero fichero = operador.getListadoFicheros().get(i);

                    InputStream io = utilidades.getChannelSftp().get(fichero.getNombre());

                    File file = new File(Constants.PATH_TMP_FILES + fichero.getNombre());

                    try {
                        OutputStream outputStream = new FileOutputStream(file);
                        IOUtils.copy(io, outputStream);
                        proceso.addLog("\t\t\t A - obtenemos:  " + fichero.getNombre());
                    } catch (IOException e) {
                        fichero.setContieneErrores(true);
                        int indice = operador.obtenerIndiceFichero(fichero.getNombre());
                        operador.getListadoFicheros().remove(indice);
                        operador.getListadoFicheros().add(indice, fichero);
                        proceso.addLog("\t\t\t A - Error en el fichero : " + fichero.getNombre() + " : " ,e);
                    }

                }

            } catch (JSchException | SftpException e) {
                proceso.addLog("\t\t\t A - Error:  " ,e);
            }
            
            try {
            utilidades.desconectarSFTP();
            }catch(Exception e) {
            	 proceso.addLog("\t\t\t A - Error al desconectarse del SFTP:  " ,e);
            }

        } else {
            proceso.addLog("\t\t\t A - No hay ficheros nuevos que leer");
        }

    }

    private static void obtenerFicherosBBDD(Operador operador) {

        operador.setListadoFicheros(new ArrayList<Fichero>());

        proceso.addLog("\t\t Z - Obtener Ficheros de BBDD");

        try {
        	SSLFix.execute();
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(Feature.AUTO_CLOSE_SOURCE, true);
            String token = utilidades.loginToken(operador, true);
            // PARA LOCAL
           //String res = utilidades.sendGET(token, "http://" + operador.getUrl() + "/be-gossan/api/app/xrt/remesas/info");
            // PARA PRO
           String res = utilidades.sendGET(token, "https://" + operador.getUrl() + "/be-gossan/api/app/xrt/remesas/info");
            RemesaInfoDTO informacion = objectMapper
                    .readValue(res,RemesaInfoDTO.class);
            

            if (informacion != null) {

                if (informacion.getListadoParams() != null && !informacion.getListadoParams().isEmpty()) {

                    operador.setGsParams(informacion.getListadoParams());

                    operador.setPathRemesas(operador.getGsParams().get("CO_DIR_GENDEBITO"));
                    operador.setIpSSH(operador.getGsParams().get("SFTP_REMESAS"));
                    operador.setPasswordSSH(operador.getGsParams().get("REM_PASSWD"));
                    operador.setUserSSH(operador.getGsParams().get("REM_USUARIO"));
                    operador.setPuertoSSH(operador.getGsParams().get("SFTP_PORT_REMESAS"));

                    if (operador.getGsParams().get("NOMBRE_PERFIL") != null) {
                        operador.setNombreOperador(operador.getGsParams().get("NOMBRE_PERFIL").toUpperCase().replace(" ", "_"));
                    } else {
                        operador.setNombreOperador("OPERADOR");
                    }

                    if (informacion.getFicherosPendientes() != null && !informacion.getFicherosPendientes().isEmpty()) {

                        for (int i = 0; i < informacion.getFicherosPendientes().size(); i++) {

                            proceso.addLog("\t\t\t Z - Obtenido fichero: " + informacion.getFicherosPendientes().get(i) + ".xml");

                            Fichero fichero = new Fichero(informacion.getFicherosPendientes().get(i) + ".xml");

                            operador.getListadoFicheros().add(fichero);

                        }
                    }

                } else {
                	proceso.addLog("\t\t\t Z - Setamos operador como no valido porque no tenemos información de GSPARAM" );
                    operador.setOperadorValido(false);
                }

            } else {
            	proceso.addLog("\t\t\t Z - Setamos operador como no valido porque no tenemos información" );
                operador.setOperadorValido(false);
            }

        } catch (Exception e) {
            operador.setOperadorValido(false);
            proceso.addLog("\t\t\t Z - Error: " ,e);
        }

    }

    private static void limpiarCarpetaTemporal(Operador operador) {
        try {
            FileUtils.cleanDirectory(new File(Constants.PATH_TMP_FILES));
        } catch (IOException e) {
            operador.setOperadorValido(false);
            proceso.addLog("\t\t\t Z - Error al limpiar directorio tmp: " ,e);
        }
    }

    private void preiniciarProceso() throws IOException, JSchException {
        utilidades = new Utils();
        if (!Files.exists(Path.of(Constants.PATH_LOGS_APP + utilidades.getFechaSubGuiones() + ".log")))
            Files.createFile(Path.of(Constants.PATH_LOGS_APP + utilidades.getFechaSubGuiones() + ".log"));
        cargarJsonMapeos();
    }

    private void addLog(String string, Exception ... exceptions) {
    	
    	if(exceptions !=null && exceptions.length != 0) {
    		for(int i = 0; i < exceptions.length; i++) {
    			StringWriter errors = new StringWriter();
    			exceptions[i].printStackTrace(new PrintWriter(errors));
        		string += errors.toString();
    		}    		
    	}
    	
        string += "\n";

        try {
            Files.write(Paths.get(Constants.PATH_LOGS_APP + utilidades.getFechaSubGuiones() + ".log"), string.getBytes(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.out.println(e);
        }

    }

    public void obtenerInformacionFichero(File ficheros, Operador operador) throws FileNotFoundException, IOException {

        if (operador.getListadoFicheros() != null && !operador.getListadoFicheros().isEmpty()) {

            for (final File fileEntry : ficheros.listFiles()) {

                if (fileEntry.isDirectory()) {
                    obtenerInformacionFichero(fileEntry, operador);
                } else {

                    int indice = operador.obtenerIndiceFichero(fileEntry.getName());
                    Fichero fichero = operador.getListadoFicheros().get(indice);

                    if (!fichero.isContieneErrores()) {

                        proceso.addLog("\t\t\t B - Tratamos el fichero: " + fileEntry.getName());

                        try {

                            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                            DocumentBuilder db = dbf.newDocumentBuilder();
                            Document doc = db.parse(new FileInputStream(fileEntry));
                            doc.normalize();
                            XPath xPath = XPathFactory.newInstance().newXPath();
                            int indiceFichero = operador.obtenerIndiceFichero(fileEntry.getName());

                            String msgId = xPath.compile("//Document/CstmrDrctDbtInitn/GrpHdr/MsgId").evaluate(doc);
                            operador.getListadoFicheros().get(indiceFichero).setIdRemesa(msgId);
                            proceso.addLog("\t\t\t\t B - Obtenido MsgId: " + msgId);

                            operador.getListadoFicheros().get(indiceFichero)
                                    .setFechaProcesamiento(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));

                            if (ProcesoRemesa.modoTest) {
                                operador.getListadoFicheros().get(indiceFichero).setRutaFichero(Constants.PATH_XRT_TEST + "/" + fileEntry.getName());
                            } else {
                                operador.getListadoFicheros().get(indiceFichero).setRutaFichero(Constants.PATH_XRT_SSD + "/" + fileEntry.getName());
                            }

                            String cantidad = xPath.compile("//Document/CstmrDrctDbtInitn/GrpHdr/CtrlSum").evaluate(doc);
                            operador.getListadoFicheros().get(indiceFichero).setImporteTotal(cantidad.trim() + " EUR");
                            proceso.addLog("\t\t\t\t B - Obtenido CtrlSum: " + cantidad + " EUR");

                            String nbOfTxs = xPath.compile("//Document/CstmrDrctDbtInitn/GrpHdr/NbOfTxs").evaluate(doc);
                            operador.getListadoFicheros().get(indiceFichero).setNumeroRecibos(nbOfTxs);
                            proceso.addLog("\t\t\t\t B - Obtenido NbOfTxs: " + nbOfTxs);

                        } catch (Exception e) {
                            int index = operador.obtenerIndiceFichero(fileEntry.getName());
                            Fichero fit = operador.getListadoFicheros().get(index);
                            fit.setContieneErrores(true);
                            operador.getListadoFicheros().remove(index);
                            operador.getListadoFicheros().add(index, fit);
                            proceso.addLog("\t\t\t B - Error fichero: " + fileEntry.getName() + ", " ,e);
                        }

                    }

                }

            }

        }

    }

    private void cargarJsonMapeos() throws FileNotFoundException, IOException {

        utilidades.setMapeo(new HashMap<String, Operador>());

        File fileJson = new File(Constants.PATH_JSON_MAPEOS);

        String s = "";

        try (BufferedReader br = new BufferedReader(new FileReader(fileJson))) {

            String line = "";

            while ((line = br.readLine()) != null) {
                s += line;
            }

            br.close();
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonOperadores = mapper.readTree(s);
        
        if(jsonOperadores!=null && jsonOperadores.size()>0) {
        	
        	for(int i = 0; i < jsonOperadores.get("operadores").size(); i++) {
        
        		Operador op = new Operador();
                op.setUrl(jsonOperadores.get("operadores").get(i).get("url").toString().replace("\"", ""));
                op.setUser(jsonOperadores.get("operadores").get(i).get("username").toString().replace("\"", ""));
                op.setPassword(jsonOperadores.get("operadores").get(i).get("password").toString().replace("\"", ""));

                utilidades.getMapeo().put(Integer.toString(i), op);
        		
        	}
        	
        }
        
        

            


    }

}
