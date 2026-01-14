package cat.itacademy.s04.s02.n01.fruit.mapper;

import cat.itacademy.s04.s02.n01.fruit.dto.OrderRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.OrderResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.model.Order;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    // Request DTO -> Entity
    Order toEntity(OrderRequestDTO orderRequestDTO);

    // Entity -> Response DTO
    OrderResponseDTO toResponseDTO(Order order);

    // List Entity -> List Response DTO
    List<OrderResponseDTO> toResponseDTOList(List<Order> orders);
}
