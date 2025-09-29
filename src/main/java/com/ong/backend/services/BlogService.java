package com.ong.backend.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.ong.backend.dto.BlogDTO;
import com.ong.backend.dto.BlogResponseDTO;
import com.ong.backend.dto.MensagemResponse;
import com.ong.backend.entities.Blog;
import com.ong.backend.entities.StatusPublicacao;
import com.ong.backend.entities.Usuario;
import com.ong.backend.exceptions.DuplicadoException;
import com.ong.backend.exceptions.NaoEncontradoException;
import com.ong.backend.repositories.BlogRepository;
import com.ong.backend.repositories.UsuarioRepository;

@Service
public class BlogService {

	@Autowired
	BlogRepository blogRepository;

	@Autowired
	UsuarioRepository usuarioRepository;

	public ResponseEntity<BlogResponseDTO> cadastrarBlog(BlogDTO dto) {
		if (blogRepository.findByTitulo(dto.getTitulo()).isPresent()) {
			throw new DuplicadoException("Já existe um blog com esse título.");
		}

		Usuario usuario = usuarioRepository.findById(dto.getIdUsuario())
				.orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado"));

		Blog blog = new Blog();
		blog.setTitulo(dto.getTitulo());
		blog.setBairro(dto.getBairro());
		blog.setDescricao(dto.getDescricao());
		blog.setImgUrl(dto.getImgUrl());
		blog.setAnonima(dto.isAnonima());
		blog.setDataPostagem(LocalDateTime.now());
		blog.setIdUsuario(usuario);
		blog.setStatus(StatusPublicacao.PENDENTE);

		blog = blogRepository.save(blog);
		return ResponseEntity.ok(new BlogResponseDTO(blog));
	}

	public List<BlogResponseDTO> listar() {
		return blogRepository.findAll().stream()
			.map(BlogResponseDTO::new)
			.collect(Collectors.toList());
	}

	public ResponseEntity<BlogResponseDTO> buscarPorTitulo(String titulo) {
		Optional<Blog> blog = blogRepository.findByTitulo(titulo);
		return blog.map(b -> ResponseEntity.ok(new BlogResponseDTO(b)))
				.orElseThrow(() -> new NaoEncontradoException("Blog não encontrado com o título: " + titulo));
	}

	public ResponseEntity<MensagemResponse> deletarBlog(Long id, Usuario usuarioLogado) {
		Blog blog = blogRepository.findById(id).orElseThrow(() -> new NaoEncontradoException("Blog não encontrado"));

		if (!blog.getIdUsuario().getId().equals(usuarioLogado.getId())) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN)
					.body(new MensagemResponse("Você não tem permissão para deletar este blog"));
		}

		blogRepository.delete(blog);
		return ResponseEntity.ok(new MensagemResponse("Blog deletado com sucesso"));
	}

	public ResponseEntity<BlogResponseDTO> atualizarBlog(Long id, BlogDTO dto, Usuario usuarioLogado) {
		Blog blog = blogRepository.findById(id).orElseThrow(() -> new NaoEncontradoException("Blog não encontrado"));

		if (!blog.getIdUsuario().getId().equals(usuarioLogado.getId())) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		}

		blog.setTitulo(dto.getTitulo());
		blog.setDescricao(dto.getDescricao());
		blog.setImgUrl(dto.getImgUrl());
		blog.setBairro(dto.getBairro());
		blog.setAnonima(dto.isAnonima());
		blog.setDataPostagem(LocalDateTime.now());

		blogRepository.save(blog);
		return ResponseEntity.ok(new BlogResponseDTO(blog));
	}
	
	// Parte de validação
	public ResponseEntity<BlogResponseDTO> aprovarBlog(Long id) {
	    Blog blog = blogRepository.findById(id)
	            .orElseThrow(() -> new NaoEncontradoException("Blog não encontrado"));

	    blog.setStatus(StatusPublicacao.APROVADO);
	    blogRepository.save(blog);

	    return ResponseEntity.ok(new BlogResponseDTO(blog));
	}
	
	public List<BlogResponseDTO> listarAprovados() {
	    return blogRepository.findByStatus(StatusPublicacao.APROVADO).stream()
	    	.map(BlogResponseDTO::new)
	    	.collect(Collectors.toList());
	}
	
	public ResponseEntity<MensagemResponse> negarBlog(Long id) {
	    Blog blog = blogRepository.findById(id)
	            .orElseThrow(() -> new NaoEncontradoException("Blog não encontrado"));

	    blogRepository.delete(blog);
	    return ResponseEntity.ok(new MensagemResponse("Blog negado e excluído com sucesso"));
	}
}
