package com.ong.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import com.ong.backend.dto.NotificacaoDTO;
import com.ong.backend.entities.Notificacao;
import com.ong.backend.services.NotificacaoService;

@RestController
@RequestMapping(value = "notificacao")
// @Validated - Temporariamente removido para compatibilidade com Spring Boot 3
public class NotificacaoController {

	@Autowired
	NotificacaoService notificacaoService;
	
	@PostMapping(value = "/criar")
	public ResponseEntity<Notificacao> notificar(@Valid @RequestBody NotificacaoDTO dto){
		return notificacaoService.enviarNotificacao(dto);
	}
}
