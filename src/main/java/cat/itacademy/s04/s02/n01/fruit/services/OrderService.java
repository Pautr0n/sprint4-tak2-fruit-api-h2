package cat.itacademy.s04.s02.n01.fruit.services;

import cat.itacademy.s04.s02.n01.fruit.dto.OrderRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.OrderResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.exception.OrderNotFoundException;
import cat.itacademy.s04.s02.n01.fruit.mapper.OrderMapper;
import cat.itacademy.s04.s02.n01.fruit.model.Order;
import cat.itacademy.s04.s02.n01.fruit.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    public OrderResponseDTO createOrder(OrderRequestDTO orderRequestDTO) {
        Order order = orderMapper.toEntity(orderRequestDTO);
        Order savedOrder = orderRepository.save(order);
        return orderMapper.toResponseDTO(savedOrder);
    }

    public List<OrderResponseDTO> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        return orderMapper.toResponseDTOList(orders);
    }

    public OrderResponseDTO getOrderById(String id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Comanda no encontrada con id: " + id));
        return orderMapper.toResponseDTO(order);
    }

    public OrderResponseDTO updateOrder(String id, OrderRequestDTO orderRequestDTO) {
        if (!orderRepository.existsById(id)) {
            throw new OrderNotFoundException("Comanda no encontrada con id: " + id);
        }
        Order order = orderMapper.toEntity(orderRequestDTO);
        order.setId(id);
        Order updatedOrder = orderRepository.save(order);
        return orderMapper.toResponseDTO(updatedOrder);
    }

    public void deleteOrder(String id) {
        if (!orderRepository.existsById(id)) {
            throw new OrderNotFoundException("Comanda no encontrada con id: " + id);
        }
        orderRepository.deleteById(id);
    }
}
