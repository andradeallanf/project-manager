package com.af.projectManager.external;

import com.af.projectManager.dto.MemberCreateRequestDTO;
import com.af.projectManager.dto.MemberDTO;
import com.af.projectManager.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PostConstruct;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST externa simulada para cadastro e consulta de membros.
 */
@RestController
@RequestMapping("/external/api/members")
@Tag(name = "API Externa de Membros (mock)")
public class MockExternalMembersController {

    private final Map<Long, MemberDTO> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @PostConstruct
    void seed() {
        register("Allan Andrade", "gerente");
        register("Thalita Andrade", "gerente");
        register("Ana Beatriz Andrade", "outro");
        register("Huguinho", "funcionario");
        register("Zezinho", "funcionario");
        register("Luizinho", "funcionario");
        register("Donald", "funcionario");
        register("Tio Patinhas", "funcionario");
        register("Gastão", "funcionario");
        register("Pardal", "funcionario");
        register("Gerente", "gerente");
    }

    private void register(String nome, String atribuicao) {
        long id = sequence.incrementAndGet();
        store.put(id, new MemberDTO(id, nome, atribuicao));
    }

    @Operation(summary = "Cria membro")
    @PostMapping
    public ResponseEntity<MemberDTO> create(@RequestBody @Valid MemberCreateRequestDTO request) {
        long id = sequence.incrementAndGet();
        MemberDTO created = new MemberDTO(id, request.nome(), request.atribuicao());
        store.put(id, created);
        return ResponseEntity.created(URI.create("/external/api/members/" + id)).body(created);
    }

    @Operation(summary = "Busca membro por id")
    @GetMapping("/{id}")
    public MemberDTO findById(@PathVariable Long id) {
        MemberDTO m = store.get(id);
        if (m == null) {
            throw new ResourceNotFoundException("Membro não encontrado: " + id);
        }
        return m;
    }

    @Operation(summary = "Lista todos os membros")
    @GetMapping
    public List<MemberDTO> findAll() {
        return List.copyOf(store.values());
    }
}
