package com.devsu.clientes;

import com.devsu.clientes.domain.Cliente;
import com.devsu.clientes.dto.ClienteRequestDto;
import com.devsu.clientes.dto.ClienteResponseDto;
import com.devsu.clientes.exception.ClienteAlreadyExistsException;
import com.devsu.clientes.exception.ResourceNotFoundException;
import com.devsu.clientes.mapper.ClienteMapper;
import com.devsu.clientes.messaging.CustomerEventPublisher;
import com.devsu.clientes.repository.ClienteRepository;
import com.devsu.clientes.service.impl.ClienteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock private ClienteRepository clienteRepository;
    @Mock private ClienteMapper clienteMapper;
    @Mock private CustomerEventPublisher eventPublisher;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    private Cliente cliente;
    private ClienteRequestDto requestDto;
    private ClienteResponseDto responseDto;

    @BeforeEach
    void setUp() {
        cliente = new Cliente();
        cliente.setIdentificacion("1234567890");
        cliente.setClienteId("jose-lema");
        cliente.setNombre("José Lema");
        cliente.setEstado(Boolean.TRUE);

        requestDto = ClienteRequestDto.builder()
                .identificacion("1234567890")
                .clienteId("jose-lema")
                .nombre("José Lema")
                .contrasena("1234")
                .estado(Boolean.TRUE)
                .build();

        responseDto = ClienteResponseDto.builder()
                .identificacion("1234567890")
                .clienteId("jose-lema")
                .nombre("José Lema")
                .estado(Boolean.TRUE)
                .build();
    }

    @Test
    void findAll_returnsListOfCustomers() {
        when(clienteRepository.findAll()).thenReturn(List.of(cliente));
        when(clienteMapper.toResponseDto(cliente)).thenReturn(responseDto);

        List<ClienteResponseDto> result = clienteService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getClienteId()).isEqualTo("jose-lema");
    }

    @Test
    void findByClienteId_whenExists_returnsDto() {
        when(clienteRepository.findByClienteId("jose-lema")).thenReturn(Optional.of(cliente));
        when(clienteMapper.toResponseDto(cliente)).thenReturn(responseDto);

        ClienteResponseDto result = clienteService.findByClienteId("jose-lema");

        assertThat(result.getNombre()).isEqualTo("José Lema");
    }

    @Test
    void findByClienteId_whenNotFound_throwsResourceNotFoundException() {
        when(clienteRepository.findByClienteId("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.findByClienteId("unknown"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Cliente");
    }

    // --- create ---

    @Test
    void create_whenClienteIdDuplicate_throwsClienteAlreadyExistsException() {
        when(clienteRepository.existsByClienteId("jose-lema")).thenReturn(true);

        assertThatThrownBy(() -> clienteService.create(requestDto))
                .isInstanceOf(ClienteAlreadyExistsException.class)
                .hasMessageContaining("clienteId");

        verify(clienteRepository, never()).save(any());
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    void create_whenIdentificacionDuplicate_throwsClienteAlreadyExistsException() {
        when(clienteRepository.existsByClienteId("jose-lema")).thenReturn(false);
        when(clienteRepository.existsById("1234567890")).thenReturn(true);

        assertThatThrownBy(() -> clienteService.create(requestDto))
                .isInstanceOf(ClienteAlreadyExistsException.class)
                .hasMessageContaining("identificacion");

        verify(clienteRepository, never()).save(any());
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    void create_whenValid_encodesPasswordAndPublishesEvent() {
        when(clienteRepository.existsByClienteId("jose-lema")).thenReturn(false);
        when(clienteRepository.existsById("1234567890")).thenReturn(false);
        when(clienteMapper.toEntity(requestDto)).thenReturn(cliente);
        when(passwordEncoder.encode("1234")).thenReturn("$2a$10$hashed");
        when(clienteRepository.save(cliente)).thenReturn(cliente);
        when(clienteMapper.toResponseDto(cliente)).thenReturn(responseDto);

        ClienteResponseDto result = clienteService.create(requestDto);

        assertThat(result.getClienteId()).isEqualTo("jose-lema");
        assertThat(cliente.getContrasena()).isEqualTo("$2a$10$hashed");
        verify(passwordEncoder).encode("1234");
        verify(eventPublisher).publish(any());
    }

    @Test
    void create_passwordIsNeverStoredInPlainText() {
        when(clienteRepository.existsByClienteId(anyString())).thenReturn(false);
        when(clienteRepository.existsById(anyString())).thenReturn(false);
        when(clienteMapper.toEntity(requestDto)).thenReturn(cliente);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$hashed");
        when(clienteRepository.save(cliente)).thenReturn(cliente);
        when(clienteMapper.toResponseDto(cliente)).thenReturn(responseDto);

        clienteService.create(requestDto);

        assertThat(cliente.getContrasena()).isNotEqualTo("1234");
    }

    @Test
    void create_whenRaceConditionHitsDbConstraint_propagatesDataIntegrityViolation() {
        // Simula: dos threads pasan el existsBy check, el segundo falla en el save por unique constraint
        when(clienteRepository.existsByClienteId("jose-lema")).thenReturn(false);
        when(clienteRepository.existsById("1234567890")).thenReturn(false);
        when(clienteMapper.toEntity(requestDto)).thenReturn(cliente);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$hashed");
        when(clienteRepository.save(any())).thenThrow(new DataIntegrityViolationException("unique constraint"));

        // La excepción sube — GlobalExceptionHandler la convierte en 409
        assertThatThrownBy(() -> clienteService.create(requestDto))
                .isInstanceOf(DataIntegrityViolationException.class);

        verify(eventPublisher, never()).publish(any());
    }

    // --- delete ---

    @Test
    void delete_whenExists_deletesAndPublishesEvent() {
        when(clienteRepository.findByClienteId("jose-lema")).thenReturn(Optional.of(cliente));

        clienteService.delete("jose-lema");

        verify(clienteRepository).delete(cliente);
        verify(eventPublisher).publish(any());
    }

    @Test
    void delete_whenNotFound_throwsResourceNotFoundException() {
        when(clienteRepository.findByClienteId("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.delete("unknown"))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(clienteRepository, never()).delete(any());
        verify(eventPublisher, never()).publish(any());
    }

    // --- dominio ---

    @Test
    void cliente_estadoDefaultsToTrue() {
        assertThat(new Cliente().getEstado()).isTrue();
    }
}
