package es.etg.daw.dawes.store.componente.infraestructure.web.rest.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import es.etg.daw.dawes.store.componente.application.command.CreateComponenteCommand;
import es.etg.daw.dawes.store.componente.application.command.EditComponenteCommand;
import es.etg.daw.dawes.store.componente.application.service.CreateComponenteService;
import es.etg.daw.dawes.store.componente.application.service.DeleteComponenteService;
import es.etg.daw.dawes.store.componente.application.service.EditComponenteService;
import es.etg.daw.dawes.store.componente.application.service.ListComponenteService;
import es.etg.daw.dawes.store.componente.domain.model.Componente;
import es.etg.daw.dawes.store.componente.infraestructure.mapper.ComponenteMapper;
import es.etg.daw.dawes.store.componente.infraestructure.web.rest.dto.ComponenteRequest;
import es.etg.daw.dawes.store.componente.infraestructure.web.rest.dto.ComponenteResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/componentes")
@RequiredArgsConstructor
public class ComponenteController {

    private final CreateComponenteService createComponenteService;
    private final ListComponenteService listComponenteService;
    private final DeleteComponenteService deleteComponenteService;
    private final EditComponenteService editComponenteService;
    private final ComponenteMapper componenteMapper;

    @GetMapping
    public ResponseEntity<List<ComponenteResponse>> allComponente() {
        List<ComponenteResponse> componentes = listComponenteService.listarComponentes()
            .stream()
            .map(componenteMapper::toResponse)
            .toList();

        return ResponseEntity.ok(componentes);
    }

    @PostMapping
    public ResponseEntity<ComponenteResponse> createComponente(
            @Valid @RequestBody ComponenteRequest request) {

        CreateComponenteCommand comando = componenteMapper.toCommand(request);
        Componente componente = createComponenteService.createComponente(comando);
        ComponenteResponse response = componenteMapper.toResponse(componente);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(componente.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ComponenteResponse> editComponente(
            @PathVariable int id,
            @Valid @RequestBody ComponenteRequest componenteRequest) {

        EditComponenteCommand comando = componenteMapper.toCommand(id, componenteRequest);
        Componente componente = editComponenteService.update(comando);
        return ResponseEntity.ok(componenteMapper.toResponse(componente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComponente(@PathVariable int id) {
        deleteComponenteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}