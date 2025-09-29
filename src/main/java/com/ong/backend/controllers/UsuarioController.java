package com.ong.backend.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.ong.backend.dto.MensagemResponse;
import com.ong.backend.dto.UsuarioDTO;
import com.ong.backend.dto.UsuarioResponseDTO;
import com.ong.backend.entities.Usuario;
import com.ong.backend.services.UsuarioService;

@RestController
@RequestMapping(value = "/usuario")
// @Validated - Temporariamente removido para compatibilidade com Spring Boot 3
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @PostMapping(value = "/criar")
    public ResponseEntity<UsuarioResponseDTO> cadastrar(@Valid @RequestBody UsuarioDTO dto) {
       return usuarioService.cadastrarUsuario(dto);
    }

    @GetMapping(value = "/todos")
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {
        return usuarioService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarId(id);
    }

    @DeleteMapping(value = "/deletar/{id}")
    public ResponseEntity<MensagemResponse> deletar(@PathVariable Long id) {
        return usuarioService.deleteUsuario(id);
    }

    @PutMapping("/atualizar/{id}")
    public ResponseEntity<UsuarioResponseDTO> atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioDTO usuario) {
        return usuarioService.atualizarUsuario(id, usuario);
    }
}
