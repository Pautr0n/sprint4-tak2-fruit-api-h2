package cat.itacademy.s04.s02.n01.fruit.mapper;

import cat.itacademy.s04.s02.n01.fruit.dto.OrderRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.OrderResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.model.Order;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    Order toEntity(OrderRequestDTO orderRequestDTO);

    OrderResponseDTO toResponseDTO(Order order);

    List<OrderResponseDTO> toResponseDTOList(List<Order> orders);
}
