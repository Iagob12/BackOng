package com.ong.backend.controllers;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import com.ong.backend.dto.NotificacaoUsuarioDTO;
import com.ong.backend.entities.NotificacaoUsuario;
import com.ong.backend.services.NotificacaoUsuarioService;

@RestController
@RequestMapping(value = "notificarUsuario/")
// @Validated - Temporariamente removido para compatibilidade com Spring Boot 3
public class NotificacaoUsuarioController {

	@Autowired
	NotificacaoUsuarioService notificacaoUsuarioService;
	
	@PostMapping(value = "notificar")
	public ResponseEntity<NotificacaoUsuario> notificarUsuario(@Valid @RequestBody NotificacaoUsuarioDTO dto){
		return notificacaoUsuarioService.notificar(dto);
	}
	
	@GetMapping(value = "/listar/usuario/{id}")
	public List<NotificacaoUsuario> listarPorUsuario(@PathVariable Long id){
		return notificacaoUsuarioService.listarPorUsuario(id);
	}
}
