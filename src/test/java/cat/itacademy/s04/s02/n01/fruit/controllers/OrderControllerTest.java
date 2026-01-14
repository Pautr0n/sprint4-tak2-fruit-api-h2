package cat.itacademy.s04.s02.n01.fruit.controllers;

import cat.itacademy.s04.s02.n01.fruit.dto.OrderItemRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.OrderItemResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.OrderRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.OrderResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.exception.OrderNotFoundException;
import cat.itacademy.s04.s02.n01.fruit.services.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test de integración para OrderController usando @WebMvcTest.
 * Estos tests validan los endpoints REST y las validaciones,
 * mockeando la capa de servicio.
 */
@WebMvcTest(OrderController.class)
public class OrderControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    private OrderRequestDTO orderRequestDTO;
    private OrderResponseDTO orderResponseDTO;

    @BeforeEach
    void setUp() {
        OrderItemRequestDTO item1 = new OrderItemRequestDTO("Manzanas", 5);
        OrderItemRequestDTO item2 = new OrderItemRequestDTO("Naranjas", 3);

        orderRequestDTO = new OrderRequestDTO(
                "Maria García",
                LocalDate.now().plusDays(2),
                Arrays.asList(item1, item2)
        );

        OrderItemResponseDTO responseItem1 = new OrderItemResponseDTO("Manzanas", 5);
        OrderItemResponseDTO responseItem2 = new OrderItemResponseDTO("Naranjas", 3);

        orderResponseDTO = new OrderResponseDTO(
                "123abc",
                "Maria García",
                LocalDate.now().plusDays(2),
                Arrays.asList(responseItem1, responseItem2)
        );
    }

    /**
     * Historia 1: Crear una nueva comanda
     * Criterio: Retorna HTTP 201 Created con la comanda guardada
     */
    @Test
    void testCreateOrder_Success() throws Exception {
        // Given
        given(orderService.createOrder(any(OrderRequestDTO.class)))
                .willReturn(orderResponseDTO);

        // When & Then
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is("123abc")))
                .andExpect(jsonPath("$.clientName", is("Maria García")))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].fruitName", is("Manzanas")))
                .andExpect(jsonPath("$.items[0].quantityInKilos", is(5)));

        verify(orderService, times(1)).createOrder(any(OrderRequestDTO.class));
    }

    /**
     * Historia 1: Crear una nueva comanda
     * Criterio: Si la fecha es anterior a mañana, retorna HTTP 400 Bad Request
     */
    @Test
    @DisplayName("POST /orders - Debería devolver 400 cuando la fecha es hoy")
    void testCreateOrder_InvalidDate_Today() throws Exception {
        // Given - Fecha inválida (hoy)
        OrderItemRequestDTO item = new OrderItemRequestDTO("Manzanas", 5);
        OrderRequestDTO invalidRequest = new OrderRequestDTO(
                "Maria García",
                LocalDate.now(), // HOY - INVÁLIDO
                Arrays.asList(item)
        );

        // When & Then
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Error"))
                .andExpect(jsonPath("$.validationErrors.deliveryDate").exists())
                .andExpect(jsonPath("$.validationErrors.deliveryDate").value("La fecha de entrega debe ser como mínimo mañana"));

        verify(orderService, never()).createOrder(any());
    }


    /**
     * Historia 1: Crear una nueva comanda
     * Criterio: El cliente debe indicar su nombre
     */
    @Test
    @DisplayName("POST /orders - Debería devolver 400 cuando falta el nombre del cliente")
    void testCreateOrder_MissingClientName() throws Exception {
        // Given
        OrderItemRequestDTO item = new OrderItemRequestDTO("Manzanas", 5);
        OrderRequestDTO invalidRequest = new OrderRequestDTO(
                "", // NOMBRE VACÍO
                LocalDate.now().plusDays(2),
                Arrays.asList(item)
        );

        // When & Then
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Error"))
                .andExpect(jsonPath("$.validationErrors.clientName").exists())
                .andExpect(jsonPath("$.validationErrors.clientName").value("El nombre del cliente es obligatorio"));

        verify(orderService, never()).createOrder(any());
    }

    /**
     * Historia 1: Crear una nueva comanda
     * Criterio: Debe incluir al menos una fruta
     */
    @Test
    @DisplayName("POST /orders - Debería devolver 400 cuando la lista de items está vacía")
    void testCreateOrder_EmptyItemsList() throws Exception {
        // Given
        OrderRequestDTO invalidRequest = new OrderRequestDTO(
                "Maria García",
                LocalDate.now().plusDays(2),
                Arrays.asList() // LISTA VACÍA
        );

        // When & Then
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Error"))
                .andExpect(jsonPath("$.validationErrors.items").exists())
                .andExpect(jsonPath("$.validationErrors.items").value("Debe incluir al menos una fruta"));

        verify(orderService, never()).createOrder(any());
    }

    /**
     * Historia 1: Crear una nueva comanda
     * Criterio: Cada fruta debe tener cantidad positiva
     */
    @Test
    @DisplayName("POST /orders - Debería devolver 400 cuando la cantidad es negativa")
    void testCreateOrder_NegativeQuantity() throws Exception {
        // Given
        OrderItemRequestDTO item = new OrderItemRequestDTO("Manzanas", -5); // CANTIDAD NEGATIVA
        OrderRequestDTO invalidRequest = new OrderRequestDTO(
                "Maria García",
                LocalDate.now().plusDays(2),
                Arrays.asList(item)
        );

        // When & Then
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Error"))
                .andExpect(jsonPath("$.validationErrors['items[0].quantityInKilos']").exists());

        verify(orderService, never()).createOrder(any());
    }

    /**
     * Historia 2: Consultar todas las comandes
     * Criterio: Retorna HTTP 200 OK con todas las comandes
     */
    @Test
    @DisplayName("GET /orders - Debería obtener todas las comandas y devolver 200 OK")
    void testGetAllOrders_Success() throws Exception {
        // Given
        List<OrderResponseDTO> orders = Arrays.asList(orderResponseDTO);
        given(orderService.getAllOrders()).willReturn(orders);

        // When & Then
        mockMvc.perform(get("/orders")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is("123abc")))
                .andExpect(jsonPath("$[0].clientName", is("Maria García")));

        verify(orderService, times(1)).getAllOrders();
    }

    /**
     * Historia 2: Consultar todas las comandes
     * Criterio: Si no hay, retorna una lista vacía
     */
    @Test
    @DisplayName("GET /orders - Debería devolver lista vacía cuando no hay comandas")
    void testGetAllOrders_EmptyList() throws Exception {
        // Given
        given(orderService.getAllOrders()).willReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/orders")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        verify(orderService, times(1)).getAllOrders();
    }

    /**
     * Historia 3: Consultar una comanda por ID
     * Criterio: Si el ID existe, retorna HTTP 200 OK
     */
    @Test
    @DisplayName("GET /orders/{id} - Debería obtener comanda por ID y devolver 200 OK")
    void testGetOrderById_Success() throws Exception {
        // Given
        given(orderService.getOrderById("123abc")).willReturn(orderResponseDTO);

        // When & Then
        mockMvc.perform(get("/orders/123abc")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is("123abc")))
                .andExpect(jsonPath("$.clientName", is("Maria García")));

        verify(orderService, times(1)).getOrderById("123abc");
    }

    /**
     * Historia 3: Consultar una comanda por ID
     * Criterio: Si no existe, retorna HTTP 404 Not Found
     */
    @Test
    @DisplayName("GET /orders/{id} - Debería devolver 404 cuando la comanda no existe")
    void testGetOrderById_NotFound() throws Exception {
        // Given
        given(orderService.getOrderById("999"))
                .willThrow(new OrderNotFoundException("Comanda no encontrada con id: 999"));

        // When & Then
        mockMvc.perform(get("/orders/999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Order not found"))
                .andExpect(jsonPath("$.message").value("Comanda no encontrada con id: 999"));

        verify(orderService, times(1)).getOrderById("999");
    }

    /**
     * Historia 4: Modificar una comanda
     * Criterio: Si las dades son válidas, retorna HTTP 200 OK
     */
    @Test
    @DisplayName("PUT /orders/{id} - Debería actualizar comanda y devolver 200 OK")
    void testUpdateOrder_Success() throws Exception {
        // Given
        given(orderService.updateOrder(anyString(), any(OrderRequestDTO.class)))
                .willReturn(orderResponseDTO);

        // When & Then
        mockMvc.perform(put("/orders/123abc")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is("123abc")))
                .andExpect(jsonPath("$.clientName", is("Maria García")));

        verify(orderService, times(1)).updateOrder(anyString(), any(OrderRequestDTO.class));
    }

    /**
     * Historia 4: Modificar una comanda
     * Criterio: Si el ID no existe, retorna 404
     */
    @Test
    @DisplayName("PUT /orders/{id} - Debería devolver 404 al actualizar comanda inexistente")
    void testUpdateOrder_NotFound() throws Exception {
        // Given
        given(orderService.updateOrder(anyString(), any(OrderRequestDTO.class)))
                .willThrow(new OrderNotFoundException("Comanda no encontrada con id: 999"));

        // When & Then
        mockMvc.perform(put("/orders/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequestDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Order not found"))
                .andExpect(jsonPath("$.message").value("Comanda no encontrada con id: 999"));

        verify(orderService, times(1)).updateOrder(anyString(), any(OrderRequestDTO.class));
    }

    /**
     * Historia 5: Eliminar una comanda
     * Criterio: Si el ID existe, retorna HTTP 204 No Content
     */
    @Test
    @DisplayName("DELETE /orders/{id} - Debería eliminar comanda y devolver 204 No Content")
    void testDeleteOrder_Success() throws Exception {
        // Given
        doNothing().when(orderService).deleteOrder("123abc");

        // When & Then
        mockMvc.perform(delete("/orders/123abc"))
                .andExpect(status().isNoContent());

        verify(orderService, times(1)).deleteOrder("123abc");
    }

    /**
     * Historia 5: Eliminar una comanda
     * Criterio: Si no existe, retorna HTTP 404 Not Found
     */
    @Test
    @DisplayName("DELETE /orders/{id} - Debería devolver 404 al eliminar comanda inexistente")
    void testDeleteOrder_NotFound() throws Exception {
        // Given
        doThrow(new OrderNotFoundException("Comanda no encontrada con id: 999"))
                .when(orderService).deleteOrder("999");

        // When & Then
        mockMvc.perform(delete("/orders/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Order not found"))
                .andExpect(jsonPath("$.message").value("Comanda no encontrada con id: 999"));

        verify(orderService, times(1)).deleteOrder("999");
    }
}
