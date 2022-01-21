package es.gossan.util;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.entity.ContentType;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpException;

import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.GenCSBSEPADTO;
import es.gossan.common.dto.app.bi.facturacion.TipoFicheroDevolucion;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.dto.Fichero;
import es.gossan.dto.Operador;
import es.gossan.main.SSLFix;
import es.gossan.util.HTTPUtils.METHOD;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;


public class Utils {

	public static final String TOKEN_COMA = ",";
	public static final String TOKEN_PTOCOMA = ";";
	private ChannelSftp channelSftp;
	private ChannelSftp channelSftpXRT;
	private Date fechaActual;
	private SimpleDateFormat sdf;
	private SimpleDateFormat sdfConHoras;
	private Map<String,Operador> mapeo;
	private String token;


	public Utils() {
		fechaActual = new Date();
		sdf = new SimpleDateFormat("dd/MM/yyyy");
		sdfConHoras = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
		mapeo = new HashMap<String, Operador>();
	}

	public String getFecha() {
		return sdf.format(fechaActual);
	}

	public String getFechaConHoras() {
		return sdfConHoras.format(fechaActual);
	}

	public String getFechaSubGuiones() {
		return getFecha().replace("/","_");
	}

	public Date getFechaActual() {
		return fechaActual;
	}

	public void setFechaActual(Date fechaActual) {
		this.fechaActual = fechaActual;
	}

	public Map<String, Operador> getMapeo() {
		return mapeo;
	}

	public void setMapeo(Map<String, Operador> mapeo) {
		this.mapeo = mapeo;
	}

	public Operador getInfoByPrefijo(String prefijo) {
		return this.mapeo.get(prefijo);
	}

	public void setupJsch(String username, String remoteHost, String password, int puerto) throws JSchException {
		JSch jsch = new JSch();
		Session jschSession = jsch.getSession(username, remoteHost);
		jschSession.setPassword(password);
		jschSession.setPort(puerto);
		jschSession.setConfig("StrictHostKeyChecking", "no");
		jschSession.connect();
		this.channelSftp = (ChannelSftp) jschSession.openChannel("sftp");
	}

	public void setupJschXRT(String username, String remoteHost, String password) throws JSchException {
		JSch jsch = new JSch();
		Session jschSession = jsch.getSession(username, remoteHost);
		jschSession.setPassword(password);
		jschSession.setPort(Constants.PUERTO_XRT);
		jschSession.setConfig("StrictHostKeyChecking", "no");
		jschSession.connect();
		this.channelSftpXRT = (ChannelSftp) jschSession.openChannel("sftp");
		
		/*// test para apuntar a nuestro SFTP
		 * JSch jsch = new JSch();
		Session jschSession = jsch.getSession(username, remoteHost);
		jschSession.setPassword(password);
		jschSession.setPort(22);
		jschSession.setConfig("StrictHostKeyChecking", "no");
		jschSession.connect();
		this.channelSftpXRT = (ChannelSftp) jschSession.openChannel("sftp");*/
	}

	public void conectarSFTP() throws JSchException {
		if(channelSftp!=null)
			this.channelSftp.connect();

	}

	public void conectarSFTPXRT() throws JSchException {
		if(channelSftpXRT!=null)
			this.channelSftpXRT.connect();

	}

	public void desconectarSFTP() {
		if(channelSftp!=null)
			this.channelSftp.exit();

	}

	public void desconectarSFTPXRT() {
		if(channelSftpXRT!=null)
			this.channelSftpXRT.exit();

	}

	public void subirSFTP(String absolutePath, String string) throws SftpException {
		if(channelSftp!=null)
			channelSftp.put(absolutePath, string);

	}

	public void subirSFTPXRT(String absolutePath, String string) throws SftpException {
		if(channelSftpXRT!=null)
			channelSftpXRT.put(absolutePath, string);

	}

	public ChannelSftp getChannelSftp() {
		return channelSftp;
	}

	public void setChannelSftp(ChannelSftp channelSftp) {
		this.channelSftp = channelSftp;
	}



	public ChannelSftp getChannelSftpXRT() {
		return channelSftpXRT;
	}

	public void setChannelSftpXRT(ChannelSftp channelSftpXRT) {
		this.channelSftpXRT = channelSftpXRT;
	}

	public String loginToken(Operador op, boolean resfrescarToken) throws Exception {

		if(!resfrescarToken) return this.getToken();

		String token = null;
		Map<String, String> header = new HashMap<>();
		header.put("Content-Type", ContentType.APPLICATION_JSON.toString());
		try {
			SSLFix.execute();
			// PARA LOCAL
			//HttpResponse response = HTTPUtils.client.send(METHOD.POST, header, "http://"+op.getUrl()+"/be-gossan/api/login", "{\"username\":\"" + op.getUser() + "\", \"password\":\"" + op.getPassword() + "\"}", ContentType.APPLICATION_JSON);
			// PARA PRO
			HttpResponse response = HTTPUtils.client.send(METHOD.POST, header, "https://"+op.getUrl()+"/be-gossan/api/login", "{\"username\":\"" + op.getUser() + "\", \"password\":\"" + op.getPassword() + "\"}", ContentType.APPLICATION_JSON);
			if (response != null && response.getStatusLine().getStatusCode() == 200) {
				Map<String, String> map = (new ObjectMapper()).readValue(response.getEntity().getContent(),
						new TypeReference<HashMap<String, String>>() {
				});
				if (map != null && map.containsKey("token")) {
					token = map.get("token");
					this.setToken(token);
				}
			}
		} catch (Exception ex) {
			throw ex;
		}
		return token;

	}

	public String sendGET(String credential, String path) throws IOException {
		URL obj = new URL(path);
		HttpURLConnection con = (HttpURLConnection) obj.openConnection();
		con.setRequestMethod("GET");
		con.setRequestProperty("Authorization", credential);
		con.setRequestProperty("Content-Type","application/json");
		
		int responseCode = con.getResponseCode();
		if (responseCode == HttpURLConnection.HTTP_OK) { // success
			BufferedReader in = new BufferedReader(new InputStreamReader(
					con.getInputStream()));
			String inputLine;
			StringBuffer response = new StringBuffer();

			while ((inputLine = in.readLine()) != null) {
				response.append(inputLine);
			}
			in.close();

			return response.toString();
		}

		return "";

	}	



	public String sendPUT(String credential, String path) throws IOException {
		URL obj = new URL(path);
		HttpURLConnection con = (HttpURLConnection) obj.openConnection();
		con.setRequestMethod("PUT");
		con.setRequestProperty("Authorization", credential);
		int responseCode = con.getResponseCode();
		if (responseCode == HttpURLConnection.HTTP_OK) { // success
			BufferedReader in = new BufferedReader(new InputStreamReader(
					con.getInputStream()));
			String inputLine;
			StringBuffer response = new StringBuffer();

			while ((inputLine = in.readLine()) != null) {
				response.append(inputLine);
			}
			in.close();

			return response.toString();
		}

		return "";

	}	


	public String fechaHorasFicheroLog() {
		return new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
	}

	public void marcaRemesaTratada(Operador op, String idTramesa) throws Exception {
		String token = null;
		try {
			token = loginToken(op,true);
			actualizarEstadoTramesa(op,token,idTramesa);
		} catch (Exception e) {
			throw e;
		}
		
	}

	private void actualizarEstadoTramesa(Operador operador, String token, String idRemesa) throws IOException {


		try {
			SSLFix.execute();
			sendPUT(token,"https://"+operador.getUrl()+"/be-gossan/api/app/xrt/remesas/updateRemesaTratata/"+idRemesa);
		} catch (IOException e) {
			throw e;
		}

	}

	public void enviarCorreo(Operador operador) throws Exception {

		if(operador == null)  {
			operador = new Operador();
			operador.setNombreOperador("OPERADOR NO IDENTIFICADO");
		}
		
		operador.setGsParams(new HashMap<String, String>());
		operador.getGsParams().put("app.cliente.email.usr",Constants.EMAIL_OPERADOR_POR_DEFECTO); // email avatel
		operador.setUrl(Constants.URL_OPERADOR_POR_DEFECTO); 
		operador.setUser(Constants.USER_OPERADOR_POR_DEFECTO);
		operador.setPassword(Constants.PASSWORD_OPERADOR_POR_DEFECTO);
		
		MailDTO mailDto = new MailDTO();
		mailDto.setFrom(operador.getGsParams().get("app.cliente.email.usr"));
		mailDto.setMails(Arrays.asList(StringUtils.split(StringUtils.replace(Constants.SEND_TO,TOKEN_COMA,TOKEN_PTOCOMA),TOKEN_PTOCOMA)));
		mailDto.setFromName(Constants.FROM_NAME);
		mailDto.setReply(Constants.REPLY);
		mailDto.setReplyName(Constants.REPLY_NAME);
		mailDto.setSubject(Constants.SUBJECT+" "+operador.getNombreOperador());
		mailDto.setTemplate(Constants.TEMPLATE);
		Map<String, Object> data = new HashMap<>();
		Map<String, Object> values = new HashMap<>();
		data.put("operador",operador.getNombreOperador());
		data.put("title",Constants.TITLE);
		data.put("values", values);
		data.put("th","<th></th>");
		for(int i = 0; i < operador.getListadoFicheros().size(); i++) {


			if(operador.getListadoFicheros().get(i).isContieneErrores()) {
				data.put("th","<th>Ruta Error</th>");
			}

			Map<String,Object> hijo = new HashMap<String, Object>();
			int indiceMapa = 1;
			hijo.put(Integer.toString(indiceMapa),operador.getListadoFicheros().get(i).isContieneErrores()?Constants.ESTADO_KO:Constants.ESTADO_OK);
			indiceMapa++;

			if(operador.getListadoFicheros().get(i).isContieneErrores()) {
				hijo.put(Integer.toString(indiceMapa),operador.getListadoFicheros().get(i).getRutaFichero());
				indiceMapa++;
			}else if(hayFicherosConErrores(operador)) {
				hijo.put(Integer.toString(indiceMapa),"");
				indiceMapa++;
			}

			hijo.put(Integer.toString(indiceMapa),operador.getListadoFicheros().get(i).getNombre());
			indiceMapa++;
			hijo.put(Integer.toString(indiceMapa),operador.getListadoFicheros().get(i).getNumeroRecibos());
			indiceMapa++;
			hijo.put(Integer.toString(indiceMapa),operador.getListadoFicheros().get(i).getImporteTotal());

			if(!operador.getListadoFicheros().get(i).isContieneErrores()) {
				values.put("hijo"+i+"_table-success",hijo);
			}else {
				values.put("hijo"+i+"_table-danger",hijo);
			}

		}

		mailDto.setParamsTemplate(data);


		String token;
		try {
			token = loginToken(operador,true);
			ObjectMapper json = new ObjectMapper();
			SSLFix.execute();
			doPost(token,"https://"+operador.getUrl()+"/be-gossan/api/system/comunicacion/mail/enviar",json.writeValueAsString(mailDto));
		} catch (Exception e) {
			throw e;
		}




	}

	private boolean hayFicherosConErrores(Operador operador) {
		for(int i = 0; i < operador.getListadoFicheros().size(); i++) {
			if(operador.getListadoFicheros().get(i).isContieneErrores()) return true;
		}
		return false;
	}

	private boolean hayFicherosConErrores(List<Fichero> listadoFicheros) {
		for(int i = 0; i < listadoFicheros.size(); i++) {
			if(listadoFicheros.get(i).isContieneErrores()) return true;
		}
		return false;
	}

	@SuppressWarnings("deprecation")
	private String doPost(String credential, String path, String bodyRequest) throws Exception  {

		//OkHttpClient client = new OkHttpClient.Builder().connectTimeout(10000,TimeUnit.MILLISECONDS).build();
			
		OkHttpClient client = OkHttpClientTool.getUnsafeOkHttpClient();
		
		RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), bodyRequest);

		Request request = new Request.Builder().addHeader("Content-Type","application/json")
				.addHeader("Authorization", credential).url(new StringBuffer(path).toString()).post(body).build();

		try {
			Response response = client.newCall(request).execute();

			if (response.isSuccessful()) {
				return response.body().string();
			}
			
			if(response.code()!=200) {
				String mensajeExcepcion = "Error: el código generado es: "+response.code();
				mensajeExcepcion+=" la llamada se ha realizado hacia el path "+path;
				mensajeExcepcion+=" el json de la llamada es: "+bodyRequest;
				
				if(response.body()!=null)
				mensajeExcepcion+=" y el body del error es: "+response.body().string();
				
				throw new Exception(mensajeExcepcion);
			}

		}catch(SocketTimeoutException e) {
			throw e;
		}catch (IOException e) {
			throw e;
		}


		return bodyRequest;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public void enviarCorreoDevoluciones(List<Fichero> listadoFicheros) throws Exception {

		MailDTO mailDto = null;
		
		for(int i = 0; i < listadoFicheros.size(); i++) {

			mailDto = new MailDTO();

			Operador operador = this.buscarOperadorByPrefijo(listadoFicheros.get(i).getIdRemesa());
			if(operador == null)  {
				operador = new Operador();
				operador.setNombreOperador("OPERADOR NO IDENTIFICADO");
			}
			
			if(operador.getGsParams()==null)
			operador.setGsParams(new HashMap<String, String>());
			
			operador.getGsParams().put("app.cliente.email.usr",Constants.EMAIL_OPERADOR_POR_DEFECTO); // email avatel
			operador.setUrl(Constants.URL_OPERADOR_POR_DEFECTO); 
			operador.setUser(Constants.USER_OPERADOR_POR_DEFECTO);
			operador.setPassword(Constants.PASSWORD_OPERADOR_POR_DEFECTO);



			mailDto.setFrom(operador.getGsParams().get("app.cliente.email.usr"));
			
			
			if(operador.getGsParams().get("MAIL_DEVOLUCIONES")!=null && !operador.getGsParams().get("MAIL_DEVOLUCIONES").isEmpty()) {
				
				mailDto.setMails(Arrays.asList(StringUtils.split(StringUtils.replace(operador.getGsParams().get("MAIL_DEVOLUCIONES"),TOKEN_COMA,TOKEN_PTOCOMA),TOKEN_PTOCOMA)));
				mailDto.setBccmails(Arrays.asList(StringUtils.split(StringUtils.replace(Constants.SEND_TO_DEVOLUCIONES,TOKEN_COMA,TOKEN_PTOCOMA),TOKEN_PTOCOMA)));
				
			}else {
				
				mailDto.setMails(Arrays.asList(StringUtils.split(StringUtils.replace(Constants.SEND_TO_DEVOLUCIONES,TOKEN_COMA,TOKEN_PTOCOMA),TOKEN_PTOCOMA)));
				
			}
			
			
			mailDto.setFromName(Constants.FROM_NAME);
			mailDto.setReply(Constants.REPLY);
			mailDto.setReplyName(Constants.REPLY_NAME);
			mailDto.setSubject(Constants.SUBJECT_DEVOLUCION+" "+operador.getNombreOperador());
			mailDto.setTemplate(Constants.TEMPLATE_DEV);
			Map<String, Object> data = new HashMap<>();
			Map<String, Object> values = new HashMap<>();
			data.put("title",Constants.TITLE_DEVOLUCIONES);
			data.put("operador",operador.getNombreOperador());
			data.put("values", values);
			data.put("th","<th></th><th></th>");


			if(listadoFicheros.get(i).isContieneErrores()) {
				data.put("th","<th>Tipo Error </th> <th>Ruta</th>");
			}
			
			int indiceHijosTabla = 1;
			
			// Si hay errores de API ...
			if(listadoFicheros.get(i).getListadoErroresAPI()!=null && !listadoFicheros.get(i).getListadoErroresAPI().isEmpty()) {
				
				
				
				for(int indiceErrores = 0; indiceErrores < listadoFicheros.get(i).getListadoErroresAPI().size(); indiceErrores++) {
					
					Map<String,Object> hijo = new HashMap<String, Object>();
					int indiceMapa = 1;
					hijo.put(Integer.toString(indiceMapa),listadoFicheros.get(i).isContieneErrores()?Constants.ESTADO_KO:Constants.ESTADO_OK);
					indiceMapa++;

					if(listadoFicheros.get(i).isContieneErrores()) {
						
						hijo.put(Integer.toString(indiceMapa),listadoFicheros.get(i).getListadoErroresAPI().get(indiceErrores));
						indiceMapa++;
						hijo.put(Integer.toString(indiceMapa),listadoFicheros.get(i).getRutaFichero());
						indiceMapa++;
						
					}else if(hayFicherosConErrores(listadoFicheros)) {
						hijo.put(Integer.toString(indiceMapa),"");
						indiceMapa++;
						hijo.put(Integer.toString(indiceMapa),"");
						indiceMapa++;
					}else {
						hijo.put(Integer.toString(indiceMapa),"");
						indiceMapa++;
						hijo.put(Integer.toString(indiceMapa),"");
						indiceMapa++;
					}
					
					hijo.put(Integer.toString(indiceMapa),listadoFicheros.get(i).getNombre());
					indiceMapa++;
					hijo.put(Integer.toString(indiceMapa),listadoFicheros.get(i).getIdRemesa());
					indiceMapa++;
					hijo.put(Integer.toString(indiceMapa),listadoFicheros.get(i).getNumeroRecibos());
					indiceMapa++;
					hijo.put(Integer.toString(indiceMapa),listadoFicheros.get(i).getImporteTotal());

					if(!listadoFicheros.get(i).isContieneErrores()) {
						values.put("hijo"+indiceHijosTabla+"_table-success",hijo);
					}else {
						values.put("hijo"+indiceHijosTabla+"_table-danger",hijo);
					}
					
					indiceHijosTabla++;
				}
				
				
			}else {
				
				// puede ser OK o errores de gestión manual
				
				Map<String,Object> hijo = new HashMap<String, Object>();
				int indiceMapa = 1;
				hijo.put(Integer.toString(indiceMapa),listadoFicheros.get(i).isContieneErrores()?Constants.ESTADO_KO:Constants.ESTADO_OK);
				indiceMapa++;

				if(listadoFicheros.get(i).isContieneErrores()) {
					
					hijo.put(Integer.toString(indiceMapa),listadoFicheros.get(i).getTipoError());
					indiceMapa++;
					hijo.put(Integer.toString(indiceMapa),listadoFicheros.get(i).getRutaFichero());
					indiceMapa++;
					
				}else if(hayFicherosConErrores(listadoFicheros)) {
					hijo.put(Integer.toString(indiceMapa),"");
					indiceMapa++;
					hijo.put(Integer.toString(indiceMapa),"");
					indiceMapa++;
				}else {
					hijo.put(Integer.toString(indiceMapa),"");
					indiceMapa++;
					hijo.put(Integer.toString(indiceMapa),"");
					indiceMapa++;
				}
				
				hijo.put(Integer.toString(indiceMapa),listadoFicheros.get(i).getNombre());
				indiceMapa++;
				hijo.put(Integer.toString(indiceMapa),listadoFicheros.get(i).getIdRemesa());
				indiceMapa++;
				hijo.put(Integer.toString(indiceMapa),listadoFicheros.get(i).getNumeroRecibos());
				indiceMapa++;
				hijo.put(Integer.toString(indiceMapa),listadoFicheros.get(i).getImporteTotal());

				if(!listadoFicheros.get(i).isContieneErrores()) {
					values.put("hijo"+indiceHijosTabla+"_table-success",hijo);
				}else {
					values.put("hijo"+indiceHijosTabla+"_table-danger",hijo);
				}
				
				indiceHijosTabla++;
				
			}
			
			
			

			mailDto.setParamsTemplate(data);


			String token;
			try {
				token = loginToken(operador,true);
				ObjectMapper json = new ObjectMapper();
				SSLFix.execute();
				// para local
				//doPost(token,"http://"+operador.getUrl()+"/be-gossan/api/system/comunicacion/mail/enviar",json.writeValueAsString(mailDto));
				// para PRO
				doPost(token,"https://"+operador.getUrl()+"/be-gossan/api/system/comunicacion/mail/enviar",json.writeValueAsString(mailDto));
			} catch (Exception e) {
				throw e;
			}

		}
	}

	public List<ErroresRecepcionCSBDTO> devolverRemesa(Operador operador, File fichero) throws Exception {

		if(operador==null) throw new Exception("Operador no encontrado");
		
		GenCSBSEPADTO dto = new GenCSBSEPADTO();
		dto.setFechaDevolucion(null);
		dto.setFileName(fichero.getName());
		dto.setTipoFichero(TipoFicheroDevolucion.SEPA_XML.ordinal());
		dto.setIs(IOUtils.toByteArray(new FileInputStream(fichero)));
		dto.setValidarCodigoRemesa(true);
		dto.setValidarReferenciaSEPA(true);
		List<ErroresRecepcionCSBDTO> listadoErrores = null;
		
		try {
		String token = loginToken(operador,true);
		ObjectMapper json = new ObjectMapper();
		SSLFix.execute();
		// para local
		//String respuesta = doPost(token,"http://"+operador.getUrl()+"/be-gossan/api/app/co/devoluciones/devolver",json.writeValueAsString(Collections.singletonList(dto)));
		
		// para PRO
		String respuesta = doPost(token,"https://"+operador.getUrl()+"/be-gossan/api/app/co/devoluciones/devolver",json.writeValueAsString(Collections.singletonList(dto)));

			listadoErrores = json.readValue(respuesta,new TypeReference<List<ErroresRecepcionCSBDTO>>() {
			});
		}catch(Exception e) {
			throw e;
		}

		return listadoErrores;
	}	

    private Operador buscarOperadorByPrefijo(String idRemesa) throws Exception {
        Operador op = null;
       
   	 for (Entry<String, Operador> servidores : this.getMapeo().entrySet()) {

         Operador operador = servidores.getValue();
         
         if(!operador.isOperadorValido()) throw new Exception("El operador "+operador.getNombreOperador()+" no es valido");
        
         if (idRemesa!=null && idRemesa.contains(operador.getGsParams().get("PREFIJO_REMESA_SEPA"))) {
             return operador;
         }

     }

        return op;
    }

}
