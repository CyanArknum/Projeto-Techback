    package br.uniesp.si.techback.service;

    import br.uniesp.si.techback.client.ViaCepClient;
    import br.uniesp.si.techback.dto.ViaCepResponseDTO;
    import br.uniesp.si.techback.exception.CustomBeanException;
    import br.uniesp.si.techback.model.Funcionario;
    import br.uniesp.si.techback.repository.FuncionarioRepository;
    import lombok.RequiredArgsConstructor;
    import lombok.extern.slf4j.Slf4j;
    import org.springframework.data.domain.Page;
    import org.springframework.data.domain.PageRequest;
    import org.springframework.stereotype.Service;

    import java.util.List;

    @Service
    @RequiredArgsConstructor
    @Slf4j
    public class FuncionarioService {

        private final FuncionarioRepository funcionarioRepository;
        private final ViaCepClient viaCepClient;

        public List<Funcionario> listar() {
            return funcionarioRepository.findAll();
        }

        public Page<Funcionario> buscarPorCep(String cep, int page, int size) {
            String cepLimpo = cep.replaceAll("\\D", "");
            log.info("Consultando CEP no ViaCEP: {}", cepLimpo);

            ViaCepResponseDTO endereco = viaCepClient.buscarPorCep(cepLimpo);
            if (Boolean.TRUE.equals(endereco.getErro())) {
                log.warn("CEP inválido informado ao ViaCEP: {}", cepLimpo);
                throw new CustomBeanException("CEP inválido para consulta no ViaCEP");
            }

            log.debug("ViaCEP retornou endereço: {}, {}, {}", endereco.getLogradouro(), endereco.getLocalidade(), endereco.getUf());
            return funcionarioRepository.buscarPorUfELocalidade(endereco.getUf(), endereco.getLocalidade(), PageRequest.of(page, size));
        }

        public Funcionario incluir(Funcionario funcionario) {
            if (funcionario.getCep() != null && !funcionario.getCep().isBlank()) {
                String cepLimpo = funcionario.getCep().replaceAll("\\D", "");
                ViaCepResponseDTO endereco = viaCepClient.buscarPorCep(cepLimpo);

                // Exemplo simples para a turma: quando a API retorna erro, lancamos a excecao customizada.
                if (Boolean.TRUE.equals(endereco.getErro())) {
                    throw new CustomBeanException("CEP invalido para consulta no ViaCEP");
                }

                funcionario.setCep(endereco.getCep());
                funcionario.setLogradouro(endereco.getLogradouro());
                funcionario.setBairro(endereco.getBairro());
                funcionario.setLocalidade(endereco.getLocalidade());
                funcionario.setUf(endereco.getUf());
            }

            return funcionarioRepository.save(funcionario);
        }
    }

