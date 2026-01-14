package cat.itacademy.s04.s02.n01.fruit.services;


import cat.itacademy.s04.s02.n01.fruit.dto.OrderItemRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.OrderRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.OrderResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.exception.OrderNotFoundException;
import cat.itacademy.s04.s02.n01.fruit.mapper.OrderMapper;
import cat.itacademy.s04.s02.n01.fruit.model.Order;
import cat.itacademy.s04.s02.n01.fruit.model.OrderItem;
import cat.itacademy.s04.s02.n01.fruit.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

/**
 * Test unitario para OrderService usando JUnit 5 y Mockito.
 * Estos tests validan la lógica de negocio aislada, sin base de datos real.
 */

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {
    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderService orderService;

    private OrderRequestDTO orderRequestDTO;
    private Order order;
    private OrderResponseDTO orderResponseDTO;

    @BeforeEach
    void setUp() {
        // Preparar datos de prueba
        OrderItemRequestDTO item1 = new OrderItemRequestDTO("Manzanas", 5);
        OrderItemRequestDTO item2 = new OrderItemRequestDTO("Naranjas", 3);

        orderRequestDTO = new OrderRequestDTO(
                "Maria García",
                LocalDate.now().plusDays(2),
                Arrays.asList(item1, item2)
        );

        OrderItem orderItem1 = new OrderItem("Manzanas", 5);
        OrderItem orderItem2 = new OrderItem("Naranjas", 3);

        order = new Order(
                "123abc",
                "Maria García",
                LocalDate.now().plusDays(2),
                Arrays.asList(orderItem1, orderItem2)
        );

        orderResponseDTO = new OrderResponseDTO(
                "123abc",
                "Maria García",
                LocalDate.now().plusDays(2),
                Arrays.asList(
                        new cat.itacademy.s04.s02.n01.fruit.dto.OrderItemResponseDTO("Manzanas", 5),
                        new cat.itacademy.s04.s02.n01.fruit.dto.OrderItemResponseDTO("Naranjas", 3)
                )
        );
    }

    /**
     * Historia 1: Crear una nueva comanda
     * Criterio: Retorna HTTP 201 Created con la comanda guardada
     */
    @Test
    @DisplayName("Debería crear una comanda exitosamente y devolverla con ID generado")
    void testCreateOrder_Success() {
        // Given
        given(orderMapper.toEntity(orderRequestDTO)).willReturn(order);
        given(orderRepository.save(any(Order.class))).willReturn(order);
        given(orderMapper.toResponseDTO(order)).willReturn(orderResponseDTO);

        // When
        OrderResponseDTO result = orderService.createOrder(orderRequestDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo("123abc");
        assertThat(result.clientName()).isEqualTo("Maria García");
        assertThat(result.items()).hasSize(2);

        verify(orderRepository, times(1)).save(any(Order.class));
        verify(orderMapper, times(1)).toEntity(orderRequestDTO);
        verify(orderMapper, times(1)).toResponseDTO(order);
    }

    /**
     * Historia 2: Consultar todas las comandes
     * Criterio: Retorna HTTP 200 OK con todas las comandes
     */
    @Test
    @DisplayName("Debería obtener todas las comandas exitosamente")
    void testGetAllOrders_Success() {
        // Given
        List<Order> orders = Arrays.asList(order);
        List<OrderResponseDTO> responseDTOs = Arrays.asList(orderResponseDTO);

        given(orderRepository.findAll()).willReturn(orders);
        given(orderMapper.toResponseDTOList(orders)).willReturn(responseDTOs);

        // When
        List<OrderResponseDTO> result = orderService.getAllOrders();

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).clientName()).isEqualTo("Maria García");

        verify(orderRepository, times(1)).findAll();
        verify(orderMapper, times(1)).toResponseDTOList(orders);
    }

    /**
     * Historia 2: Consultar todas las comandes
     * Criterio: Si no hay, retorna una lista vacía
     */
    @Test
    @DisplayName("Debería devolver lista vacía cuando no hay comandas")
    void testGetAllOrders_EmptyList() {
        // Given
        given(orderRepository.findAll()).willReturn(Arrays.asList());
        given(orderMapper.toResponseDTOList(anyList())).willReturn(Arrays.asList());

        // When
        List<OrderResponseDTO> result = orderService.getAllOrders();

        // Then
        assertThat(result).isEmpty();
        verify(orderRepository, times(1)).findAll();
    }

    /**
     * Historia 3: Consultar una comanda por ID
     * Criterio: Si el ID existe, retorna HTTP 200 OK con la comanda
     */
    @Test
    @DisplayName("Debería obtener una comanda por ID exitosamente")
    void testGetOrderById_Success() {
        // Given
        given(orderRepository.findById("123abc")).willReturn(Optional.of(order));
        given(orderMapper.toResponseDTO(order)).willReturn(orderResponseDTO);

        // When
        OrderResponseDTO result = orderService.getOrderById("123abc");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo("123abc");
        assertThat(result.clientName()).isEqualTo("Maria García");

        verify(orderRepository, times(1)).findById("123abc");
        verify(orderMapper, times(1)).toResponseDTO(order);
    }

    /**
     * Historia 3: Consultar una comanda por ID
     * Criterio: Si no existe, retorna HTTP 404 Not Found
     */
    @Test
    @DisplayName("Debería lanzar ResourceNotFoundException cuando la comanda no existe")
    void testGetOrderById_NotFound() {
        // Given
        given(orderRepository.findById("999")).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> orderService.getOrderById("999"))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("Comanda no encontrada con id: 999");

        verify(orderRepository, times(1)).findById("999");
        verify(orderMapper, never()).toResponseDTO(any());
    }

    /**
     * Historia 4: Modificar una comanda
     * Criterio: Si las dades son válidas, retorna HTTP 200 OK
     */
    @Test
    @DisplayName("Debería actualizar una comanda exitosamente")
    void testUpdateOrder_Success() {
        // Given
        given(orderRepository.existsById("123abc")).willReturn(true);
        given(orderMapper.toEntity(orderRequestDTO)).willReturn(order);
        given(orderRepository.save(any(Order.class))).willReturn(order);
        given(orderMapper.toResponseDTO(order)).willReturn(orderResponseDTO);

        // When
        OrderResponseDTO result = orderService.updateOrder("123abc", orderRequestDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo("123abc");

        verify(orderRepository, times(1)).existsById("123abc");
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    /**
     * Historia 4: Modificar una comanda
     * Criterio: Si el ID no existe, retorna 404
     */
    @Test
    @DisplayName("Debería lanzar ResourceNotFoundException al actualizar comanda inexistente")
    void testUpdateOrder_NotFound() {
        // Given
        given(orderRepository.existsById("999")).willReturn(false);

        // When & Then
        assertThatThrownBy(() -> orderService.updateOrder("999", orderRequestDTO))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("Comanda no encontrada con id: 999");

        verify(orderRepository, times(1)).existsById("999");
        verify(orderRepository, never()).save(any());
    }

    /**
     * Historia 5: Eliminar una comanda
     * Criterio: Si el ID existe, elimina la comanda y retorna HTTP 204 No Content
     */
    @Test
    @DisplayName("Debería eliminar una comanda exitosamente")
    void testDeleteOrder_Success() {
        // Given
        given(orderRepository.existsById("123abc")).willReturn(true);
        doNothing().when(orderRepository).deleteById("123abc");

        // When
        orderService.deleteOrder("123abc");

        // Then
        verify(orderRepository, times(1)).existsById("123abc");
        verify(orderRepository, times(1)).deleteById("123abc");
    }

    /**
     * Historia 5: Eliminar una comanda
     * Criterio: Si no existe, retorna HTTP 404 Not Found
     */
    @Test
    @DisplayName("Debería lanzar ResourceNotFoundException al eliminar comanda inexistente")
    void testDeleteOrder_NotFound() {
        // Given
        given(orderRepository.existsById("999")).willReturn(false);

        // When & Then
        assertThatThrownBy(() -> orderService.deleteOrder("999"))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("Comanda no encontrada con id: 999");

        verify(orderRepository, times(1)).existsById("999");
        verify(orderRepository, never()).deleteById(anyString());
    }
}