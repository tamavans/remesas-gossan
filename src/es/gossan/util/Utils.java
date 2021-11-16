package es.gossan.util;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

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

import es.gossan.common.dto.mail.MailDTO;
import es.gossan.dto.Operador;
import es.gossan.util.HTTPUtils.METHOD;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

//TODO en general, constantes y catchs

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
	
	public void setupJsch(String username, String remoteHost, String password) throws JSchException {
		JSch jsch = new JSch();
		Session jschSession = jsch.getSession(username, remoteHost);
		jschSession.setPassword(password);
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
			
			HttpResponse response = HTTPUtils.client.send(METHOD.POST, header, "http://"+op.getUrl()+"/be-gossan/api/login", "{\"username\":\"" + op.getUser() + "\", \"password\":\"" + op.getPassword() + "\"}", ContentType.APPLICATION_JSON);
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

	public void marcaRemesaTratada(Operador op, String idTramesa) {
		String token = null;
		try {
			token = loginToken(op,false);
		} catch (Exception e) {
			
		}
		actualizarEstadoTramesa(token,idTramesa);
	}

	private void actualizarEstadoTramesa(String token, String idRemesa) {
		
		//TODO http://localhost:8080/be-gossan/api/app/xrt/remesas/updateRemesaTratata/10019
		
	}

	public void enviarCorreo(Operador operador) {
		
		MailDTO mailDto = new MailDTO();
		mailDto.setFrom("elohim@gossan.es");
		mailDto.setMails(Arrays.asList(StringUtils.split(StringUtils.replace("elohim@gossan.es",TOKEN_COMA,TOKEN_PTOCOMA),TOKEN_PTOCOMA)));
		mailDto.setFromName("Elo");
		mailDto.setReply("xxxx@aquimecontestas.com");
		mailDto.setReplyName("aaaa");
		mailDto.setSubject("Operador: "+operador.getNombreOperador());
		mailDto.setTemplate("notificacion_generico.vm");
	    Map<String, Object> data = new HashMap<>();
        Map<String, String> values = new HashMap<>();
        data.put("title","xxxxxxxx");
        data.put("values", values);
        values.put("Nº recibos","etc");
        
        String token;
		try {
			token = loginToken(operador,false);
			ObjectMapper json = new ObjectMapper();
	        doPost(token,"http://"+operador.getUrl()+"/be-gossan/api/system/comunicacion/mail/enviar",json.writeValueAsString(mailDto));
		} catch (Exception e) {
			//CATCHS
		}
        
		/*
					 * {
			  "from":"elohim@gossan.es",
			  "fromname":"Elo",
			  "reply":"elohim@gossan.es",
			  "replyName":"AContestar",
			  "subject":"Fichero de Remesas WIKIKER",
			  "template":"notificacion_generico.vm",
			  "paramsTemplate":
			    {
			      "title": "Hola, <br> <br> el fichero  de remesas <b>BANCO_2222_ww_1_20211007163800.xml</b> del operador <b>AVATEL SUR</b>, ha sido cargado de manera satisfactoria en XRT con el siguiente contenido:",
			      "values":{
			        "Nº recibos":"130",
			        "Importe total" :"58.23 EUR"
			      }
			    }
			  ,
			  "mails": ["elohim@gossan.es"],
			  "ccmails": ["jcaba@avatel.es"]
			  }
		 */
		
		//TODO hacer aqui la gestion de envio de correo. Llamar a beGossan
		
		
	}

	private String doPost(String credential, String path, String bodyRequest)  {

		OkHttpClient client = new OkHttpClient.Builder().connectTimeout(10000,TimeUnit.MILLISECONDS).build();
		RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), bodyRequest);

		Request request = new Request.Builder().addHeader("Content-Type","application/json")
				.addHeader("Authorization", credential).url(new StringBuffer(path).toString()).post(body).build();

		try {
			Response response = client.newCall(request).execute();

			if (response.isSuccessful()) {
				return response.body().string();
			}

		}catch(SocketTimeoutException e) {
			//logger.info("Obtenemos timeOut pero lo damos como correcto");
		}catch (IOException e) {
			//logger.error("Error al doPost() en el path: "+path+"y para el bodyRequest: "+bodyRequest+": "+e.getMessage()+":"+e.getCause());
		}


		return bodyRequest;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}
	
	
	
}
