package com.kortega90.templatecrudjava25.controller;

import com.kortega90.templatecrudjava25.model.EntidadeGenerica;
import com.kortega90.templatecrudjava25.service.ServiceGenerico;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.Serializable;

public abstract class ControllerGenerico<T extends EntidadeGenerica, ID extends Serializable> {

    protected abstract ServiceGenerico<T, ID> getServiceGenerico();

    @Operation(summary = "Salvar objeto", responses = {
            @ApiResponse(responseCode = "201", description = "Objeto criado com sucesso",
                    content = @Content(schema = @Schema(implementation = Object.class)))
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<T> salvar(@RequestBody T objeto) {
        return new ResponseEntity<>(getServiceGenerico().salvar(objeto), HttpStatus.CREATED);
    }

    @Operation(summary = "Atualizar objeto por ID")
    @PutMapping(value = "/{id}")
    public ResponseEntity<T> atualizarPorId(@PathVariable ID id, @RequestBody T objeto) {
        return ResponseEntity.ok(getServiceGenerico().atualizarPorId(id, objeto));
    }

    @Operation(summary = "Deletar fisicamente por ID")
    @DeleteMapping(value = "/nao-logico/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteFisicamente(@PathVariable ID id) {
        getServiceGenerico().deleteFisicamente(id);
    }

    @Operation(summary = "Deletar logicamente por ID")
    @DeleteMapping(value = "/{id}")
    public ResponseEntity<T> deletar(@PathVariable ID id) {
        return ResponseEntity.ok(getServiceGenerico().deletar(id));
    }

    @Operation(summary = "Pesquisar lista de objetos")
    @GetMapping
    public ResponseEntity<Page<T>> pesquisar(
            Pageable pageable,
            @Parameter(description = "Filtro de busca. Exemplo: START nome?valor")
            @RequestParam(required = false, value = "search") String search,
            @RequestParam(value = "isPageable", defaultValue = "false") Boolean isPageable) {
        return ResponseEntity.ok(getServiceGenerico().pesquisar(pageable, search, isPageable));
    }

    @Operation(summary = "Pesquisar por ID")
    @GetMapping(value = "/{id}")
    public ResponseEntity<T> pesquisarPorId(@PathVariable ID id) {
        return ResponseEntity.ok(getServiceGenerico().pesquisarPorId(id));
    }
}
