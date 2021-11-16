package es.gossan.util;


import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.Charset;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Map;
import java.util.Map.Entry;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.HttpVersion;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.conn.PoolingClientConnectionManager;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;





public enum HTTPUtils {
    client;

    int TIMEOUT = 1000 * 60 * 1;

    public enum METHOD {
        GET, PUT, DELETE, POST
    }

    public static final String CONTENT_TYPE = "Content-Type";
	
    public enum AUTH_HEADER {
        tokenId, Authorization, token_id
    }

    public HttpResponse send(METHOD method, Map<String, String> header, String url, String data, ContentType applicationJson) throws Exception {
        return send(TIMEOUT, method, header, url, data, applicationJson);
    }

    @SuppressWarnings("deprecation")
	public HttpResponse send(int timeout, METHOD method, Map<String, String> header, String url, String data, ContentType applicationJson) throws Exception {

        HttpClient httpclient = null;
        if (StringUtils.startsWithIgnoreCase(url, "https")) {
            int p = new URL(url).getPort();
            httpclient = createHTTPSSLClient(p > 0 ? p : 443);
        } else {
            HttpParams httpClientParams = new BasicHttpParams();
            httpClientParams.setParameter("http.protocol.version", HttpVersion.HTTP_1_1);
            HttpConnectionParams.setConnectionTimeout(httpClientParams, timeout);
            HttpConnectionParams.setSoTimeout(httpClientParams, timeout);
            httpclient = new DefaultHttpClient(httpClientParams);
        }

        HttpRequestBase httpMethod = null;
        switch (method) {
            case POST:
                HttpPost post = new HttpPost(url);
                if (!StringUtils.isBlank(data)) {
                    if (applicationJson != null)
                        post.setEntity(new StringEntity(data, applicationJson));
                    else
                        post.setEntity(new StringEntity(data));
                }
                httpMethod = post;
                break;
            case PUT:
                HttpPut p = new HttpPut(url);
                if (!StringUtils.isBlank(data)) {
                    if (applicationJson != null)
                        p.setEntity(new StringEntity(data, applicationJson));
                    else
                        p.setEntity(new StringEntity(data));
                }
                httpMethod = p;
                break;
            case DELETE:
                httpMethod = new HttpDelete(url);
                break;

            default:
                httpMethod = new HttpGet(url);
                break;
        }
        // headers
        if (header != null) {
            for (Entry<String, String> h : header.entrySet()) {
                httpMethod.addHeader(h.getKey(), h.getValue());
            }
        }

        // Execute the request
        return httpclient.execute(httpMethod);
    }

    public String readResponse(HttpResponse response) throws IOException {
        return readResponse(response, "UTF-8");
    }

    public String readResponse(HttpResponse response, String charset) throws IOException {

        // Get hold of the response entity
        HttpEntity entity = response.getEntity();

        StringBuilder sbuild = new StringBuilder();
        try (InputStream is = entity.getContent()) {
            byte[] buffer = new byte[2048];
            int length;
            while ((length = is.read(buffer)) != -1) {
                sbuild.append(new String(buffer, 0, length, Charset.forName(charset)));
            }
        } catch (IOException e) {
            throw e;
        }
        return sbuild.toString();
    }

    public HttpClient createHTTPSSLClient(int port) throws Exception {
        return createHTTPSSLClient(TIMEOUT, port);
    }

    public HttpClient createHTTPSSLClient(int timeOut, int port) throws Exception {
        SSLContext sslContext;
        sslContext = SSLContext.getInstance("SSL");

        // set up a TrustManager that trusts everything
        sslContext.init(null, new TrustManager[] { new X509TrustManager() {

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] chain, String authType) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] chain, String authType) throws CertificateException {
            }

            @Override
            public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                return new X509Certificate[] {};
            }

        } }, new SecureRandom());

        SSLSocketFactory sf = new SSLSocketFactory(sslContext, SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);

        Scheme httpsScheme = new Scheme("https", port, sf);
        SchemeRegistry schemeRegistry = new SchemeRegistry();
        schemeRegistry.register(httpsScheme);
        final HttpParams httpClientParams = new BasicHttpParams();
        httpClientParams.setParameter("http.protocol.version", HttpVersion.HTTP_1_1);
        HttpConnectionParams.setConnectionTimeout(httpClientParams, timeOut);
        HttpConnectionParams.setSoTimeout(httpClientParams, timeOut);
        PoolingClientConnectionManager cm = new PoolingClientConnectionManager(schemeRegistry);
        return new DefaultHttpClient(cm, httpClientParams);

    }




}