package es.gossan.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;

public class Constants {
	
	/**
	 * Constantes generales
	 */
	
	public static final String CARACTERES_IMPRESION_INICIO = "#################################################################";
	public static final String RUTA_FICHERO_CONFIG = "/home/gossan/app/proceso_remesado/config.xml";
	
	
	public static String PATH_JSON_MAPEOS;
	public static String PATH_LOGS_ENVIOS;
	public static String PATH_LOGS_ENVIOS_DEV;
	public static String PATH_LOGS_APP;
	public static String PATH_TMP_FILES;
	public static String CARPETA_PARSEO_OK;
	public static String CARPETA_PARSEO_KO;
	public static String CARPETA_BACKUP;
	public static String PATH_XRT_TEST;
	public static String PATH_XRT_SSD;
	public static String PATH_XRT_SSDEV;
	public static String USER_SFTP_XRT;
	public static String PASSWORD_SFTP_XRT;
	public static String HOST_SFTP_XRT;
	public static int PUERTO_XRT;
	public static String PATH_TREASURE_OUT;
	public static String PATH_BI_LOGS;
	public static String PATH_TREASURE_MAN;
	public static String PATH_TREASURE_IN;
	public static String PATH_TREASURE_ERROR;
	public static String SPPLITTER = "/";
	public static String SEND_TO;
	public static String FROM_NAME;
	public static String REPLY;
	public static String REPLY_NAME;
	public static String SUBJECT;
	public static String TEMPLATE;
	public static String TEMPLATE_DEV;
	public static String TITLE;
	public static String SEND_TO_DEVOLUCIONES;
	public static String SUBJECT_DEVOLUCION;
	public static String TITLE_DEVOLUCIONES;
	public static String ESTADO_OK;
	public static String ESTADO_KO;
	public static String USER_SFTP_AVATEL;
	public static String HOST_SFTP_AVATEL;
	public static int PORT_SFTP_AVATEL;
	public static String PASSWORD_SFTP_AVATEL;
	public static String EMAIL_OPERADOR_POR_DEFECTO;
	public static String URL_OPERADOR_POR_DEFECTO;
	public static String USER_OPERADOR_POR_DEFECTO;
	public static String PASSWORD_OPERADOR_POR_DEFECTO;
	
	

	public static void inicializarValores() throws ParserConfigurationException, FileNotFoundException, SAXException, IOException {
		
		File file = new File(Constants.RUTA_FICHERO_CONFIG);
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.parse(new FileInputStream(file));
        doc.normalize();
        XPath xPath = XPathFactory.newInstance().newXPath();
        
        try {
        	
			PATH_JSON_MAPEOS = xPath.compile("//configuracion/ruta.path.json.mapeo").evaluate(doc);
			PATH_LOGS_ENVIOS = xPath.compile("//configuracion/ruta.logs.remesas").evaluate(doc);
			PATH_LOGS_ENVIOS_DEV = xPath.compile("//configuracion/ruta.logs.devoluciones").evaluate(doc);
			PATH_LOGS_APP = xPath.compile("//configuracion/ruta.logs.aplicacion").evaluate(doc);
			PATH_TMP_FILES = xPath.compile("//configuracion/ruta.directorio.tmp").evaluate(doc);
			CARPETA_PARSEO_OK = xPath.compile("//configuracion/ruta.directorio.parseOK").evaluate(doc);
			CARPETA_PARSEO_KO = xPath.compile("//configuracion/ruta.directorio.parseERROR").evaluate(doc);
			CARPETA_BACKUP = xPath.compile("//configuracion/ruta.directorio.backup").evaluate(doc);
			PATH_XRT_TEST = xPath.compile("//configuracion/ruta.directorio.XRT.test").evaluate(doc);
			PATH_XRT_SSD = xPath.compile("//configuracion/ruta.directorio.XRT.SSD").evaluate(doc);
			PATH_XRT_SSDEV = xPath.compile("//configuracion/ruta.directorio.XRT.SDDDEV").evaluate(doc);
			USER_SFTP_XRT = xPath.compile("//configuracion/sftp.xrt.user").evaluate(doc);
			PASSWORD_SFTP_XRT = xPath.compile("//configuracion/sftp.xrt.password").evaluate(doc);
			HOST_SFTP_XRT = xPath.compile("//configuracion/sftp.xrt.host").evaluate(doc);
			PUERTO_XRT = Integer.parseInt(xPath.compile("//configuracion/sftp.xrt.puerto").evaluate(doc));
			PATH_TREASURE_OUT = xPath.compile("//configuracion/sftp.avatel.treasure.out").evaluate(doc);
			PATH_BI_LOGS = xPath.compile("//configuracion/sftp.avatel.bi.logs").evaluate(doc);
			PATH_TREASURE_MAN = xPath.compile("//configuracion/sftp.avatel.treasure.man").evaluate(doc);
			PATH_TREASURE_IN = xPath.compile("//configuracion/sftp.avatel.treasure.in").evaluate(doc);
			PATH_TREASURE_ERROR = xPath.compile("//configuracion/sftp.avatel.return.errors").evaluate(doc);
			SEND_TO = xPath.compile("//configuracion/mail.remesado.send.to").evaluate(doc);
			FROM_NAME = xPath.compile("//configuracion/mail.remesado.from.name").evaluate(doc);
			REPLY = xPath.compile("//configuracion/mail.remesado.reply").evaluate(doc);
			REPLY_NAME = xPath.compile("//configuracion/mail.remesado.reply.name").evaluate(doc);
			SUBJECT = xPath.compile("//configuracion/mail.remesado.subject").evaluate(doc);
			TEMPLATE = xPath.compile("//configuracion/mail.remesado.template").evaluate(doc);
			TEMPLATE_DEV = xPath.compile("//configuracion/mail.devoluciones.template").evaluate(doc);
			TITLE = xPath.compile("//configuracion/mail.remesado.title").evaluate(doc);
			SEND_TO_DEVOLUCIONES = xPath.compile("//configuracion/mail.devoluciones.send.to").evaluate(doc);
			SUBJECT_DEVOLUCION = xPath.compile("//configuracion/mail.devoluciones.subject").evaluate(doc);
			TITLE_DEVOLUCIONES = xPath.compile("//configuracion/mail.devoluciones.title").evaluate(doc);
			ESTADO_OK = xPath.compile("//configuracion/aplicaciones.estadoOK").evaluate(doc);
			ESTADO_KO = xPath.compile("//configuracion/aplicaciones.estadoKO").evaluate(doc);
			USER_SFTP_AVATEL = xPath.compile("//configuracion/sftp.avatel.user").evaluate(doc);
			HOST_SFTP_AVATEL = xPath.compile("//configuracion/sftp.avatel.host").evaluate(doc);
			PORT_SFTP_AVATEL = Integer.parseInt(xPath.compile("//configuracion/sftp.avatel.puerto").evaluate(doc));
			PASSWORD_SFTP_AVATEL = xPath.compile("//configuracion/sftp.avatel.password").evaluate(doc);
			EMAIL_OPERADOR_POR_DEFECTO = xPath.compile("//configuracion/mail.operador.por.defecto").evaluate(doc);
			URL_OPERADOR_POR_DEFECTO = xPath.compile("//configuracion/mail.operador.ip").evaluate(doc);
			USER_OPERADOR_POR_DEFECTO = xPath.compile("//configuracion/mail.operador.user").evaluate(doc);
			PASSWORD_OPERADOR_POR_DEFECTO = xPath.compile("//configuracion/mail.operador.password").evaluate(doc);
			SPPLITTER = "/" ;
			
		} catch (XPathExpressionException e) {
			// exeption
		}
	}
	
	
	
	public static void imprimir() {
		System.out.println(PATH_JSON_MAPEOS);
		System.out.println(PATH_LOGS_ENVIOS);
		System.out.println(PATH_LOGS_ENVIOS_DEV);
		System.out.println(PATH_LOGS_APP);
		System.out.println(PATH_TMP_FILES);
		System.out.println(CARPETA_PARSEO_OK);
		System.out.println(CARPETA_PARSEO_KO);
		System.out.println(CARPETA_BACKUP);
		System.out.println(PATH_XRT_TEST);
		System.out.println(PATH_XRT_SSD);
		System.out.println(PATH_XRT_SSDEV);
		System.out.println(USER_SFTP_XRT);
		System.out.println(PASSWORD_SFTP_XRT);
		System.out.println(HOST_SFTP_XRT);
		System.out.println(PUERTO_XRT);
		System.out.println(PATH_TREASURE_OUT);
		System.out.println(PATH_BI_LOGS);
		System.out.println(PATH_TREASURE_MAN);
		System.out.println(PATH_TREASURE_IN);
		System.out.println(PATH_TREASURE_ERROR);
		System.out.println(SPPLITTER = "/");
		System.out.println(SEND_TO);
		System.out.println(FROM_NAME);
		System.out.println(REPLY);
		System.out.println(REPLY_NAME);
		System.out.println(SUBJECT);
		System.out.println(TEMPLATE);
		System.out.println(TEMPLATE_DEV);
		System.out.println(TITLE);
		System.out.println(SEND_TO_DEVOLUCIONES);
		System.out.println(SUBJECT_DEVOLUCION);
		System.out.println(TITLE_DEVOLUCIONES);
		System.out.println(ESTADO_OK);
		System.out.println(ESTADO_KO);
		System.out.println(USER_SFTP_AVATEL);
		System.out.println(HOST_SFTP_AVATEL);
		System.out.println(PORT_SFTP_AVATEL);
		System.out.println(PASSWORD_SFTP_AVATEL);
		System.out.println(EMAIL_OPERADOR_POR_DEFECTO);
		System.out.println(URL_OPERADOR_POR_DEFECTO);
		System.out.println(USER_OPERADOR_POR_DEFECTO);
		System.out.println(PASSWORD_OPERADOR_POR_DEFECTO);
	}
	
	
	
}
