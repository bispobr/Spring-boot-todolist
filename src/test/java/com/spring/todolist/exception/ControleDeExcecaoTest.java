package com.spring.todolist.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ControleDeExcecaoTest {

    @Test
    void erroInternoNaoDeveExporMensagemDaExcecaoEDeveRetornarCorrelationId() {
        ControleDeExcecao handler = new ControleDeExcecao();
        HttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute(CorrelationIdFilter.CORRELATION_ID_ATTRIBUTE, "req-123");

        ResponseEntity<Map<String, String>> response =
                handler.tratarErroInterno(new IllegalStateException("senha=segredo"), request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Erro interno do servidor", response.getBody().get("error"));
        assertEquals("req-123", response.getBody().get("correlationId"));
        assertFalse(response.getBody().toString().contains("segredo"));
    }
}
