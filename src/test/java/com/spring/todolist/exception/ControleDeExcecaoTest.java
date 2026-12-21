package com.spring.todolist.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ControleDeExcecaoTest {

    @Test
    void recursoInexistenteDeveRetornar404ECorrelationId() {
        ControleDeExcecao handler = new ControleDeExcecao();
        HttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute(CorrelationIdFilter.CORRELATION_ID_ATTRIBUTE, "req-404");

        ResponseEntity<Map<String, String>> response = handler.tratarRecursoNaoEncontrado(
                new NoResourceFoundException(HttpMethod.GET, "/rota-inexistente"), request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Recurso não encontrado", response.getBody().get("error"));
        assertEquals("req-404", response.getBody().get("correlationId"));
    }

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
