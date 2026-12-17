package com.reto.clientes.service;

import com.reto.clientes.dto.ClienteRequest;
import com.reto.clientes.dto.ClienteResponse;
import com.reto.clientes.entity.Cliente;
import com.reto.clientes.event.ClienteEvent;
import com.reto.clientes.event.ClienteEventPublisher;
import com.reto.clientes.exception.ConflictoNegocioException;
import com.reto.clientes.exception.RecursoNoEncontradoException;
import com.reto.clientes.mapper.ClienteMapper;
import com.reto.clientes.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final ClienteEventPublisher eventPublisher;

    public ClienteService(ClienteRepository clienteRepository,
                          ClienteMapper clienteMapper,
                          ClienteEventPublisher eventPublisher) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll().stream()
                .map(clienteMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtenerPorId(Long id) {
        return clienteMapper.toResponse(buscarCliente(id));
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest request) {
        if (clienteRepository.existsByIdentificacion(request.identificacion())) {
            throw new ConflictoNegocioException(
                    "Ya existe un cliente con la identificacion " + request.identificacion());
        }
        Cliente cliente = clienteRepository.save(clienteMapper.toEntity(request));
        eventPublisher.publicar(ClienteEvent.creado(cliente.getPersonaId(), cliente.getNombre(),
                cliente.getIdentificacion(), cliente.getEstado()));
        return clienteMapper.toResponse(cliente);
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscarCliente(id);
        clienteRepository.findByIdentificacion(request.identificacion())
                .filter(otro -> !otro.getPersonaId().equals(id))
                .ifPresent(otro -> {
                    throw new ConflictoNegocioException(
                            "Ya existe un cliente con la identificacion " + request.identificacion());
                });
        clienteMapper.updateEntity(request, cliente);
        Cliente guardado = clienteRepository.save(cliente);
        eventPublisher.publicar(ClienteEvent.actualizado(guardado.getPersonaId(), guardado.getNombre(),
                guardado.getIdentificacion(), guardado.getEstado()));
        return clienteMapper.toResponse(guardado);
    }

    @Transactional
    public ClienteResponse actualizarParcial(Long id, ClienteRequest request) {
        return actualizar(id, request);
    }

    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = buscarCliente(id);
        cliente.setEstado(Boolean.FALSE);
        clienteRepository.save(cliente);
        eventPublisher.publicar(ClienteEvent.eliminado(id));
    }

    private Cliente buscarCliente(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente " + id + " no existe"));
    }
}
