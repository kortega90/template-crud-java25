package com.kortega90.templatecrudjava25.repository;

import com.kortega90.templatecrudjava25.model.EntidadeGenerica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.NoRepositoryBean;

import java.io.Serializable;
import java.util.Date;
import java.util.Optional;
import java.util.Set;

@NoRepositoryBean
public interface RepositoryGenerico<T extends EntidadeGenerica, ID extends Serializable>
        extends JpaRepository<T, ID>, QuerydslPredicateExecutor<T> {

    Optional<Set<T>> findAllByIdIn(Long... id);

    Optional<Set<T>> findAllByDataCadastroAfter(Date data);

    Optional<Set<T>> findAllByDataAtualizacaoAfter(Date data);

    Optional<Set<T>> findAllByDataCadastroBefore(Date data);

    Optional<Set<T>> findAllByDataAtualizacaoBefore(Date data);

    Optional<Set<T>> findAllByDataCadastroBetween(Date dataInicio, Date dataFinal);

    Optional<Set<T>> findAllByDataAtualizacaoBetween(Date dataInicio, Date dataFinal);
}
