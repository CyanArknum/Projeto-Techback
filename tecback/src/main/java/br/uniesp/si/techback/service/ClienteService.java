package br.uniesp.si.techback.service;

import br.uniesp.si.techback.client.ViaCepClient;
import br.uniesp.si.techback.dto.ViaCepResponseDTO;
import br.uniesp.si.techback.exception.CustomBeanException;
import br.uniesp.si.techback.model.Cliente;
import br.uniesp.si.techback.repository.ClienteRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ViaCepClient viaCepClient;

    public Page<Cliente> listar(int page, int size) {
        log.info("Buscando clientes com assinatura ativa, página {} tamanho {}", page, size);
        return clienteRepository.listarClientesAtivos(PageRequest.of(page, size));
    }

    public boolean verificarStatusAssinatura(Long clienteId) {
        log.info("Verificando status de assinatura para cliente ID {}", clienteId);
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new CustomBeanException("Cliente não encontrado com o ID: " + clienteId));

        if (cliente.getAssinatura() == null) {
            throw new CustomBeanException("Cliente não possui assinatura cadastrada");
        }

        boolean ativa = Boolean.TRUE.equals(cliente.getAssinatura().getAtiva());
        if (!ativa) {
            log.warn("Assinatura inativa para cliente ID {}", clienteId);
            throw new CustomBeanException("Assinatura inativa. Acesso negado.");
        }

        return true;
    }

    @Transactional
    public Cliente salvar(Cliente cliente) {
        log.info("Criando cliente: {}", cliente.getNome());

        if (cliente.getAssinatura() == null) {
            throw new CustomBeanException("Cliente deve possuir assinatura");
        }

        preencherEnderecoPeloCep(cliente);
        Cliente clienteSalvo = clienteRepository.save(cliente);
        log.info("Cliente criado com sucesso. ID: {}", clienteSalvo.getId());
        return clienteSalvo;
    }

    public Page<Cliente> listarClientesComAssinaturaInativa(int page, int size) {
        log.info("Buscando clientes com assinatura inativa, página {} tamanho {}", page, size);
        return clienteRepository.listarClientesComAssinaturaInativa(PageRequest.of(page, size));
    }

    @Transactional
    public void deletarCliente(Long clienteId) {
        log.info("Deletando cliente com ID: {}", clienteId);
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new CustomBeanException("Cliente não encontrado com o ID: " + clienteId));
        clienteRepository.delete(cliente);
        log.info("Cliente deletado com sucesso. ID: {}", clienteId);
    }

    private void preencherEnderecoPeloCep(Cliente cliente) {
        if (cliente.getCep() == null || cliente.getCep().isBlank()) {
            throw new CustomBeanException("CEP é obrigatório para cadastro do cliente");
        }

        String cepLimpo = cliente.getCep().replaceAll("\\D", "");
        ViaCepResponseDTO endereco = viaCepClient.buscarPorCep(cepLimpo);
        if (Boolean.TRUE.equals(endereco.getErro())) {
            log.warn("CEP inválido informado ao ViaCEP: {}", cepLimpo);
            throw new CustomBeanException("CEP inválido para consulta no ViaCEP");
        }

        cliente.setCep(endereco.getCep());
        cliente.setLogradouro(endereco.getLogradouro());
        cliente.setBairro(endereco.getBairro());
        cliente.setLocalidade(endereco.getLocalidade());
        cliente.setUf(endereco.getUf());
        log.debug("Endereço preenchido via ViaCEP: {}, {}, {}, {}", endereco.getLogradouro(), endereco.getBairro(), endereco.getLocalidade(), endereco.getUf());
    }
}
