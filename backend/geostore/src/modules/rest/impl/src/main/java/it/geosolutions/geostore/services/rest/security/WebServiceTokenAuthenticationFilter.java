/* ====================================================================
 *
 * Copyright (C) 2015 GeoSolutions S.A.S.
 * http://www.geo-solutions.it
 *
 * GPLv3 + Classpath exception
 *
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 2 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.
 *
 * ====================================================================
 *
 * This software consists of voluntary contributions made by developers
 * of GeoSolutions.  For more information on GeoSolutions, please see
 * <http://www.geo-solutions.it/>.
 *
 */
package it.geosolutions.geostore.services.rest.security;

import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.http.HttpResponse;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.util.Timeout;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.core.Authentication;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Token based authentication filter that looks for the token calling an external webservice.
 *
 * <p>The url of the service needs to be configured. A placeholder in the url will be replaced by
 * the actual token.
 *
 * <p>The result of the web service call will be parsed using given regular expression to: - check
 * if the token is valid - extract the user name from the result
 *
 * @author Mauro Bartolomeoli
 */
public class WebServiceTokenAuthenticationFilter extends TokenAuthenticationFilter {

    private static final Logger LOGGER =
            LogManager.getLogger(WebServiceTokenAuthenticationFilter.class);
    private final String url;
    // compiled user search regex
    Pattern searchUserRegex = null;
    // connection timeout to the mapper web service (in seconds)
    int connectTimeout = 5;
    // read timeout to the mapper web service (in seconds)
    int readTimeout = 10;
    HttpClientBuilder clientBuilder = HttpClientBuilder.create();
    // optional external httpClient for web service connection (used mainly for tests)
    private HttpClient httpClient = null;

    public WebServiceTokenAuthenticationFilter(String url) {
        super();
        this.url = url;
    }

    /**
     * Regular expression to extract the username from the webservice response.
     *
     * <p>The first group in the expression will be used for extraction.
     *
     * @param searchUser
     */
    public void setSearchUser(String searchUser) {
        searchUserRegex = Pattern.compile(searchUser);
    }

    public void setConnectTimeout(int connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public void setReadTimeout(int readTimeout) {
        this.readTimeout = readTimeout;
    }

    private HttpClient getHttpClient() {
        if (httpClient == null) {
            // connect and read timeouts apply to the connections of the pool
            ConnectionConfig connectionConfig =
                    ConnectionConfig.custom()
                            .setConnectTimeout(Timeout.ofSeconds(connectTimeout))
                            .setSocketTimeout(Timeout.ofSeconds(readTimeout))
                            .build();
            httpClient =
                    clientBuilder
                            .useSystemProperties()
                            .setConnectionManager(
                                    PoolingHttpClientConnectionManagerBuilder.create()
                                            .useSystemProperties()
                                            .setDefaultConnectionConfig(connectionConfig)
                                            .build())
                            .build();
        }
        return httpClient;
    }

    /**
     * Configures the HTTPClient implementation to be used to connect to the web service.
     *
     * @param httpClient
     */
    public void setHttpClient(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    @Override
    protected Authentication checkToken(String token) {
        String webServiceUrl = url.replace("{token}", token);
        HttpClient client = getHttpClient();
        RequestConfig requestConfig =
                RequestConfig.custom()
                        .setConnectionRequestTimeout(Timeout.ofSeconds(connectTimeout))
                        .setResponseTimeout(Timeout.ofSeconds(readTimeout))
                        .build();
        HttpGet method = new HttpGet(webServiceUrl);
        method.setConfig(requestConfig);
        try {
            LOGGER.debug("Issuing request to webservice: " + url);
            // the response handler reads the whole content and releases the connection
            String response =
                    client.execute(
                            method,
                            httpResponse ->
                                    getStatusCode(httpResponse) == HttpStatus.SC_OK
                                                    && httpResponse.getEntity() != null
                                            ? EntityUtils.toString(
                                                    httpResponse.getEntity(),
                                                    StandardCharsets.UTF_8)
                                            : null);
            if (response != null) {
                // get response content as a single string, without new lines
                // so that is simpler to apply an extraction regular expression
                response = response.replace("\r", "").replace("\n", "");
                if (searchUserRegex == null) {
                    return createAuthenticationForUser(response, null, "");
                } else {
                    Matcher matcher = searchUserRegex.matcher(response);
                    if (matcher.find()) {
                        return createAuthenticationForUser(matcher.group(1), null, response);
                    } else {
                        LOGGER.warn(
                                "Error in getting username from webservice response cannot find userName in response");
                    }
                }
            } else {
                // the service did not answer 200 with a content: the token is not valid
                LOGGER.debug("Token not accepted by webservice: " + url);
            }
        } catch (IOException e) {
            LOGGER.error("Error reading data from webservice: " + url, e);
        }
        return null;
    }

    public int getStatusCode(HttpResponse response) {
        if (response != null) {
            return response.getCode();
        } else {
            return -1;
        }
    }
}
