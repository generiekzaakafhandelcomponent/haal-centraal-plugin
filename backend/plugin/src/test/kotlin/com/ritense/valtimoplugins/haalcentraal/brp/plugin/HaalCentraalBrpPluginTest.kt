/*
 * Copyright 2015-2026 Ritense BV, the Netherlands.
 *
 * Licensed under EUPL, Version 1.2 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package com.ritense.valtimoplugins.haalcentraal.brp.plugin

import com.ritense.valtimoplugins.haalcentraal.brp.client.HcBrpClient
import com.ritense.valtimoplugins.haalcentraal.brp.service.HaalCentraalBrpService
import com.ritense.valtimoplugins.haalcentraal.shared.HaalCentraalWebClient
import com.ritense.valtimoplugins.haalcentraalauth.HaalCentraalAuthentication
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.operaton.bpm.engine.delegate.DelegateExecution
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.match.MockRestRequestMatchers.method
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import org.springframework.web.client.RestClient
import java.net.URI

class HaalCentraalBrpPluginTest {
    private val authentication: HaalCentraalAuthentication = mock()
    private val execution: DelegateExecution = mock()
    private val processInstance: DelegateExecution = mock()
    private val baseUrl = URI("http://localhost/haalcentraal/api/brp")

    private lateinit var server: MockRestServiceServer
    private lateinit var plugin: HaalCentraalBrpPlugin

    @BeforeEach
    fun setUp() {
        val restClientBuilder = RestClient.builder()
        server = MockRestServiceServer.bindTo(restClientBuilder).build()
        plugin = HaalCentraalBrpPlugin(HaalCentraalBrpService(HcBrpClient(HaalCentraalWebClient(restClientBuilder))))
        plugin.brpBaseUrl = baseUrl
        plugin.authenticationPluginConfiguration = authentication
        whenever(execution.processInstance).thenReturn(processInstance)
    }

    @Test
    fun `should pass all date of birth types through to the process variable`() {
        server
            .expect(requestTo("$baseUrl/bewoningen"))
            .andExpect(method(HttpMethod.POST))
            .andRespond(withSuccess(BEWONINGEN_RESPONSE, MediaType.APPLICATION_JSON))

        plugin.getBewoningen(
            adresseerbaarObjectIdentificatie = "0518010000583534",
            peildatum = "2024-01-01",
            resultProcessVariableName = "bewoningen",
            execution = execution,
        )

        server.verify()
        val captor = argumentCaptor<Any>()
        verify(processInstance).setVariable(eq("bewoningen"), captor.capture())

        @Suppress("UNCHECKED_CAST")
        val bewoning = (captor.firstValue as List<Map<String, Any?>>).single()
        val expected = listOf(
            mapOf("type" to "Datum", "datum" to "1975-04-06", "langFormat" to "6 april 1975"),
            mapOf("type" to "JaarMaandDatum", "jaar" to 1975, "maand" to 2, "langFormat" to "februari 1975"),
            mapOf("type" to "JaarDatum", "jaar" to 1978, "langFormat" to "1978"),
            mapOf("type" to "DatumOnbekend", "onbekend" to true, "langFormat" to "onbekend"),
        )
        assertEquals(expected, geboortedata(bewoning["bewoners"]))
        assertEquals(expected, geboortedata(bewoning["mogelijkeBewoners"]))
    }

    @Suppress("UNCHECKED_CAST")
    private fun geboortedata(bewoners: Any?): List<Map<String, Any?>> =
        (bewoners as List<Map<String, Any?>>).map { bewoner ->
            ((bewoner["geboorte"] as Map<String, Any?>)["datum"] as Map<String, Any?>)
                .filterValues { it != null }
        }

    companion object {
        private val BEWONERS =
            """
            [
              {"burgerservicenummer": "999993653", "geboorte": {"datum": {"type": "Datum", "datum": "1975-04-06", "langFormat": "6 april 1975"}}},
              {"burgerservicenummer": "999990019", "geboorte": {"datum": {"type": "JaarMaandDatum", "jaar": 1975, "maand": 2, "langFormat": "februari 1975"}}},
              {"burgerservicenummer": "999990020", "geboorte": {"datum": {"type": "JaarDatum", "jaar": 1978, "langFormat": "1978"}}},
              {"burgerservicenummer": "999990021", "geboorte": {"datum": {"type": "DatumOnbekend", "onbekend": true, "langFormat": "onbekend"}}}
            ]
            """.trimIndent()

        private val BEWONINGEN_RESPONSE =
            """
            {
              "bewoningen": [
                {
                  "adresseerbaarObjectIdentificatie": "0518010000583534",
                  "periode": {"datumVan": "2024-01-01", "datumTot": "2024-01-02"},
                  "bewoners": $BEWONERS,
                  "mogelijkeBewoners": $BEWONERS
                }
              ]
            }
            """.trimIndent()
    }
}
