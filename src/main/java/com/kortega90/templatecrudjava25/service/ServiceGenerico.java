package com.kortega90.templatecrudjava25.service;

import com.kortega90.templatecrudjava25.model.EntidadeGenerica;
import com.kortega90.templatecrudjava25.predicate.criteria.SearchPredicate;
import com.kortega90.templatecrudjava25.repository.RepositoryGenerico;
import com.kortega90.templatecrudjava25.service.exceptions.DatabaseException;
import com.kortega90.templatecrudjava25.service.exceptions.ResourceNotFoundException;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.jpa.JPQLQuery;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.support.Querydsl;
import org.springframework.data.support.PageableExecutionUtils;

import java.io.Serializable;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public abstract class ServiceGenerico<T extends EntidadeGenerica, ID extends Serializable> {

    @PersistenceContext
    protected EntityManager entityManager;

    protected abstract RepositoryGenerico<T, ID> getRepositoryGenerico();

    protected abstract SearchPredicate<T> getSearchPredicate(String search);

    public T salvar(T objeto) {
        if (objeto == null) {
            throw new IllegalArgumentException("A entidade nao pode ser nula");
        }

        try {
            return getRepositoryGenerico().save(objeto);
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Falha ao salvar por violacao de integridade", e);
        }
    }

    public T atualizarPorId(ID id, T objeto) {
        if (!getRepositoryGenerico().existsById(id)) {
            throw new ResourceNotFoundException("Entidade com ID " + id + " nao encontrada");
        }

        try {
            objeto.setId(asLong(id));
            return getRepositoryGenerico().save(objeto);
        } catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Falha ao atualizar por violacao de integridade", e);
        }
    }

    public void deleteFisicamente(ID id) {
        if (!getRepositoryGenerico().existsById(id)) {
            throw new ResourceNotFoundException("Entidade com ID " + id + " nao encontrada");
        }
        getRepositoryGenerico().deleteById(id);
    }

    public T deletar(ID id) {
        return getRepositoryGenerico().findById(id)
                .map(entidade -> {
                    entidade.setDeletado(true);
                    return getRepositoryGenerico().save(entidade);
                })
                .orElseThrow(() -> new ResourceNotFoundException("Entidade com ID " + id + " nao encontrada"));
    }

    public Page<T> pesquisar(Pageable pageable, String search, Boolean isPageable) {
        boolean pageableEnabled = Boolean.TRUE.equals(isPageable);

        if (search != null && !search.isBlank()) {
            return pesquisarComFiltro(pageable, search, pageableEnabled);
        }

        if (pageableEnabled) {
            return getRepositoryGenerico().findAll(pageable);
        }

        List<T> result = getRepositoryGenerico().findAll();
        return pageFrom(result);
    }

    public T pesquisarPorId(ID id) {
        return getRepositoryGenerico().findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recurso nao encontrado"));
    }

    private Page<T> pesquisarComFiltro(Pageable pageable, String search, boolean pageableEnabled) {
        String decodedSearch = URLDecoder.decode(search, StandardCharsets.UTF_8);
        Map<String, Object> content = getSearchPredicate(decodedSearch).getExpression();

        @SuppressWarnings("unchecked")
        PathBuilder<T> rootPath = (PathBuilder<T>) content.get("PathBuilderRoot");
        BooleanExpression expression = (BooleanExpression) content.get("BooleanExpression");

        Querydsl querydsl = new Querydsl(entityManager, rootPath);
        JPQLQuery<T> query = querydsl.createQuery(rootPath).select(rootPath);
        if (expression != null) {
            query.where(expression);
        }

        if (pageableEnabled) {
            querydsl.applyPagination(pageable, query);
            return PageableExecutionUtils.getPage(query.fetch(), pageable, query::fetchCount);
        }

        return pageFrom(query.fetch());
    }

    private Page<T> pageFrom(List<T> result) {
        int total = result.size();
        int pageSize = Math.max(total, 1);
        return new PageImpl<>(result, PageRequest.of(0, pageSize), total);
    }

    private Long asLong(ID id) {
        if (id instanceof Number number) {
            return number.longValue();
        }
        throw new IllegalArgumentException("EntidadeGenerica suporta apenas identificadores numericos Long");
    }
}
