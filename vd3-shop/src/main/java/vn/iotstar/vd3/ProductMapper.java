package vn.iotstar.vd3;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
interface ProductMapper {
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "ownerName", source = "user.fullName")
    ProductDTO toDto(Product product);

    @Mapping(target = "name", source = "form.name")
    @Mapping(target = "description", source = "form.description")
    @Mapping(target = "price", source = "form.price")
    @Mapping(target = "user", source = "owner")
    Product toEntity(ProductForm form, User owner);
}
