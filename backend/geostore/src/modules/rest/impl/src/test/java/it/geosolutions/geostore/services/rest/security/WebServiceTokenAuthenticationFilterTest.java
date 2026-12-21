/* ====================================================================
 *
 * Copyright (C) 2026 GeoSolutions S.A.S.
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

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.github.tomakehurst.wiremock.WireMockServer;

import it.geosolutions.geostore.core.model.User;
import it.geosolutions.geostore.core.model.enums.Role;
import it.geosolutions.geostore.services.rest.utils.MockedUserService;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.springframework.security.core.Authentication;

/** Calls a WireMock web service, as the filter calls the external token service. */
public class WebServiceTokenAuthenticationFilterTest {

    private static final String USER_NAME = "alice";

    private WireMockServer service;
    private WebServiceTokenAuthenticationFilter filter;

    @Before
    public void setUp() throws Exception {
        service = new WireMockServer(wireMockConfig().dynamicPort());
        service.start();

        MockedUserService userService = new MockedUserService();
        User user = new User();
        user.setName(USER_NAME);
        user.setRole(Role.USER);
        userService.insert(user);

        filter =
                new WebServiceTokenAuthenticationFilter(
                        "http://localhost:" + service.port() + "/session/{token}");
        filter.setUserService(userService);
    }

    @After
    public void tearDown() {
        service.stop();
    }

    @Test
    public void wholeResponseIsTheUserName() {
        service.stubFor(
                get(urlEqualTo("/session/good")).willReturn(aResponse().withBody(USER_NAME)));

        assertUser(filter.checkToken("good"));
    }

    @Test
    public void userNameExtractedWithRegex() {
        service.stubFor(
                get(urlEqualTo("/session/good"))
                        .willReturn(
                                aResponse()
                                        .withHeader("Content-Type", "application/json")
                                        .withBody("{\n  \"user\": \"" + USER_NAME + "\"\n}")));
        filter.setSearchUser("^.*?\"user\"\\s*:\\s*\"([^\"]+)\".*$");

        assertUser(filter.checkToken("good"));
    }

    @Test
    public void regexNotMatching() {
        service.stubFor(get(urlEqualTo("/session/good")).willReturn(aResponse().withBody("{}")));
        filter.setSearchUser("^.*?\"user\"\\s*:\\s*\"([^\"]+)\".*$");

        assertNull(filter.checkToken("good"));
    }

    @Test
    public void tokenRejected() {
        service.stubFor(
                get(urlEqualTo("/session/bad"))
                        .willReturn(aResponse().withStatus(401).withBody(USER_NAME)));

        assertNull(filter.checkToken("bad"));
    }

    @Test
    public void unknownUser() {
        service.stubFor(get(urlEqualTo("/session/other")).willReturn(aResponse().withBody("bob")));

        assertNull(filter.checkToken("other"));
    }

    @Test
    public void readTimeout() {
        service.stubFor(
                get(urlEqualTo("/session/slow"))
                        .willReturn(aResponse().withBody(USER_NAME).withFixedDelay(3000)));
        filter.setReadTimeout(1);

        assertNull(filter.checkToken("slow"));
    }

    @Test
    public void serviceDown() {
        service.stop();

        assertNull(filter.checkToken("good"));
    }

    private static void assertUser(Authentication authentication) {
        assertNotNull(authentication);
        assertEquals(USER_NAME, ((User) authentication.getPrincipal()).getName());
    }
}
