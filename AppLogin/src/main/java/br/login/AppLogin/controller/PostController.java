package br.login.AppLogin.controller;

import br.login.AppLogin.dto.request.PostRequestDTO;
import br.login.AppLogin.dto.response.PostResponseDTO;
import br.login.AppLogin.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "2. Posts (USER lê / ADMIN edita)", description = "CRUD protegido por papel de usuário")
public class PostController {

    private final PostService postService;

    @GetMapping
    @Operation(summary = "[USER e ADMIN] Listar todos os posts")
    public ResponseEntity<List<PostResponseDTO>> findAll() {
        return ResponseEntity.ok(postService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "[USER e ADMIN] Buscar um post por ID")
    public ResponseEntity<PostResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(postService.findById(id));
    }

    @PostMapping
    @Operation(summary = "[Apenas ADMIN] Criar novo post")
    public ResponseEntity<PostResponseDTO> create(@RequestBody @Valid PostRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "[Apenas ADMIN] Atualizar um post existente")
    public ResponseEntity<PostResponseDTO> update(
            @PathVariable UUID id,
            @RequestBody @Valid PostRequestDTO request) {
        return ResponseEntity.ok(postService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "[Apenas ADMIN] Excluir um post")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        postService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

