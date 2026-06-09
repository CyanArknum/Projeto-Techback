package br.uniesp.si.techback.controller;

import br.uniesp.si.techback.model.Cliente;
import br.uniesp.si.techback.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/clientes")
@Validated
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Clientes", description = "Operações de clientes e assinaturas")
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    @Operation(summary = "Listar clientes com assinatura ativa", description = "Retorna clientes com assinatura ativa paginados")
    public Page<Cliente> listar(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
        log.info("Listando clientes ativos página {} tamanho {}", page, size);
        return clienteService.listar(page, size);
    }

    @PostMapping
    @Operation(summary = "Cadastrar cliente", description = "Cadastra cliente com CPF válido e endereço preenchido pelo ViaCEP")
    public ResponseEntity<Cliente> criar(@Valid @RequestBody Cliente cliente) {
        log.info("Recebendo requisição para cadastrar cliente: {}", cliente.getNome());
        Cliente clienteSalvo = clienteService.salvar(cliente);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(clienteSalvo.getId())
                .toUri();
        log.debug("URI do cliente criado: {}", location);
        return ResponseEntity.created(location).body(clienteSalvo);
    }

    @GetMapping("/{id}/assinatura")
    @Operation(summary = "Consultar status da assinatura", description = "Retorna status da assinatura do cliente")
    public ResponseEntity<Map<String, Object>> buscarStatusAssinatura(@PathVariable Long id) {
        log.info("Consultando status da assinatura para cliente ID {}", id);
        boolean ativa = clienteService.verificarStatusAssinatura(id);
        return ResponseEntity.ok(Map.of(
                "clienteId", id,
                "assinaturaAtiva", ativa
        ));
    }

    @GetMapping("/assinatura/inativa")
    @Operation(summary = "Listar clientes com assinatura inativa", description = "Retorna clientes com assinatura inativa paginados")
    public Page<Cliente> listarAssinaturasInativas(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
        log.info("Listando clientes com assinatura inativa página {} tamanho {}", page, size);
        return clienteService.listarClientesComAssinaturaInativa(page, size);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar cliente", description = "Deleta um cliente pelo ID")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        log.info("Deletando cliente com ID {}", id);
        clienteService.deletarCliente(id);
        return ResponseEntity.noContent().build();
    }
}
