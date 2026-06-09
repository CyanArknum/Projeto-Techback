package br.uniesp.si.techback.model;

import br.uniesp.si.techback.validation.ValidCPF;
import br.uniesp.si.techback.validation.ValidCep;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome é obrigatório")
    @Column(nullable = false, length = 120)
    private String nome;

    @NotBlank(message = "O CPF é obrigatório")
    @ValidCPF
    @Column(nullable = false, unique = true, length = 14)
    private String cpf;

    @NotBlank(message = "O CEP é obrigatório")
    @ValidCep
    @Column(nullable = false, length = 20)
    private String cep;

    @Column(length = 100)
    private String logradouro;

    @Column(length = 80)
    private String bairro;

    @Column(length = 80)
    private String localidade;

    @Column(length = 2)
    private String uf;

    @Valid
    @NotNull(message = "A assinatura é obrigatória")
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "assinatura_id")
    private Assinatura assinatura;
}
