/**
 * {
  "from":"juanito@gossan.es",
  "fromname":"Elo",
  "reply":"aquimecontestas@gossan.es",
  "replyName":"AContestar",
  "subject":"Fichero de Remesas WIKIKER",
  "template":"notificacion_tesoreria.vm",
  "paramsTemplate":
    {
      "operador":"TETE",
      "title": "Listado de ficheros",
      "values":{
        "hijo1_table-success":{
          "estado": "OK",
          "nombre":"Fichero1.xml",
          "recibos":"30",
          "importe":"12,23 EUR"
        },
        "hijo2_table-danger" :{
          "estado": "KO",
          "nombre":"Fichero2.xml",
          "recibos":"70",
          "importe":"782,23 EUR"
        },
         "hijo3_table-success" :{
          "estado": "OK",
          "nombre":"Fichero3.xml",
          "recibos":"15",
          "importe":"9.151,5 EUR"
        },
         "hijo4_table-success" :{
          "estado": "OK",
          "nombre":"Fichero4.xml",
          "recibos":"78",
          "importe":"5,5 EUR"
        }
      }
    }
  ,
  "mails": ["elohim@gossan.es"]
  }
 */



/**

		 * http://localhost:8080/be-gossan/api/system/comunicacion/mail/enviar
		 * POST
		 * {
  "from":"elohim@gossan.es",
  "fromname":"Elo",
  "reply":"elohim@gossan.es",
  "replyName":"AContestar",
  "subject":"Correo a tesoreria",
  "template":"notificacion_generico.vm",
  "mails": [{
    "0": "elohim@gossan.es"
  }]
  }
		 */



/**
 * http://localhost:8080/be-gossan/api/app/xrt/remesas/info get
 * 
 */


/**
 * http://localhost:8080/be-gossan/api/login POST
 * 
 * {
  "password": "gossan",
  "username": "gossan"
}





{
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



package es.gossan.main;

public class ClaseABorrar {

	/*
	public void listFilesForFolder(final File folder) throws IOException, JSchException, SftpException {

		File logs = new File(Constants.PATH_LOGS_ENVIOS);
		FileWriter fw = new FileWriter(logs, true);
		BufferedWriter bw = new BufferedWriter(fw);

		utilidades.conectarSFTP();

		for (final File fileEntry : folder.listFiles()) {

			moverManual = false;
			esTratado = false;

			if (fileEntry.isDirectory()) {
				listFilesForFolder(fileEntry);
			} else {
				/**
	 * crear log... mirar que no esté ya en manual o procesadas...
	 * Crear log con la info que nos digan
	 */

	/*
				try (BufferedReader br = new BufferedReader(new FileReader(fileEntry))) {

					String line;
					esTratado = esFicheroTratado(fileEntry);
					if(!esTratado) {

						bw.newLine();
						bw.write(fileEntry.getName() +" | ");

						while ((line = br.readLine()) != null) {


							if(line!=null && line.contains("<NbOfTxs>")) {
								line = line.replace("<NbOfTxs>","");
								line = line.replace("</NbOfTxs>","");
								bw.write(line.trim() + " | ");
							}

							if(line!=null && line.contains("<CtrlSum>")) {
								line = line.replace("<CtrlSum>","");
								line = line.replace("</CtrlSum>","");
								bw.write(line.trim()+" EUR");
								break;
							}

							if(line!=null && line.contains("<MsgId>")) {

								line = line.replace("<MsgId>","");
								line = line.replace("</MsgId>", "");
								line = line.trim();

								bw.write(line +" | " + new SimpleDateFormat("dd/MM/yyyy").format(new Date()) +" | ");

								String [] partes = line.split("_");

								if(partes.length==1) {
									// No tiene prefijo, lo movemos a la carpeta de gestión manual
									moverManual = true;
								}

								System.out.println("\n");


							}



						}

					}else {
						// El fichero: "+fileEntry.getName()+" ya ha sido tratado previamente !!!"
					}


				}
			}

			

		}

		bw.close();
		utilidades.desconectarSFTP();

	}*/
	 

	/*
	private void accion(File ultimoTratado, boolean moverGS, boolean tratado) throws IOException, SftpException, JSchException {

		if(ultimoTratado!=null && !tratado) {


			if(moverGS) {
				//	moverFichero(ultimoTratado, Constants.PATH_CARPETA__GESTION_MANUAL_LOCAL, Constants.PATH_REMOTE_MANUAL);
			}else {
				//	moverFichero(ultimoTratado, Constants.PATH_CARPETA__PROCESADOS_LOCAL, Constants.PATH_REMOTE_PROCESADAS);
			}


			eliminarFichero(ultimoTratado);

		}

	}*/

	/*private void eliminarFichero(File fileEntry) {
		fileEntry.delete();

	}*/

	/*private void moverFichero(File fileEntry, String path, String pathRemoto) throws IOException, SftpException, JSchException {
		utilidades.subirSFTP(fileEntry.getAbsolutePath(), pathRemoto  + fileEntry.getName());
		fileEntry.renameTo(new File(path+"\\"+fileEntry.getName()));
	}
	 */
}
