package com.ong.backend.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ong.backend.dto.MensagemResponse;
import com.ong.backend.dto.UsuarioDTO;
import com.ong.backend.dto.UsuarioResponseDTO;
import com.ong.backend.entities.Usuario;
import com.ong.backend.repositories.UsuarioRepository;

@Service
public class UsuarioService{

	@Autowired
	UsuarioRepository usuarioRepository;
	
	@Autowired
	PasswordEncoder config;
	
	public ResponseEntity<UsuarioResponseDTO> cadastrarUsuario(UsuarioDTO dto) {
		Usuario usuario = new Usuario();

		usuario.setNome(dto.getNome());
		usuario.setEmail(dto.getEmail());
		usuario.setSenha(config.encode(dto.getSenha()));

		usuario = usuarioRepository.save(usuario);

		return ResponseEntity.ok(new UsuarioResponseDTO(usuario));
	}
	
	public ResponseEntity<List<UsuarioResponseDTO>> listar() {
		List<Usuario> usuarios = usuarioRepository.findAll();
		List<UsuarioResponseDTO> usuariosDTO = usuarios.stream()
			.map(usuario -> new UsuarioResponseDTO(usuario))
			.collect(Collectors.toList());
		return ResponseEntity.ok(usuariosDTO);
	}
	
	public ResponseEntity<UsuarioResponseDTO> buscarId(Long id) {
		Optional<Usuario> usuario = usuarioRepository.findById(id);
		if (usuario.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(new UsuarioResponseDTO(usuario.get()));
	}
	
	public ResponseEntity<MensagemResponse> deleteUsuario(Long id) {
		usuarioRepository.deleteById(id);
		return ResponseEntity.status(HttpStatus.OK)
	            .body(new MensagemResponse("Usuário excluido!"));
	}
	
	public ResponseEntity<UsuarioResponseDTO> atualizarUsuario(Long id, UsuarioDTO atualizado) {
		Usuario usuario = usuarioRepository.findById(id).orElseThrow(() -> 
			new RuntimeException("Usuário não encontrado com ID: " + id));
		
		usuario.setNome(atualizado.getNome());
		usuario.setEmail(atualizado.getEmail());
		
		// Verifica se a senha foi fornecida e a codifica antes de salvar
		if (atualizado.getSenha() != null && !atualizado.getSenha().isEmpty()) {
			usuario.setSenha(config.encode(atualizado.getSenha()));
		}
		
		usuario = usuarioRepository.save(usuario);
		return ResponseEntity.ok(new UsuarioResponseDTO(usuario));
	}
}
