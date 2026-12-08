package com.plazoleta.jpa.adapter;

import com.plazoleta.jpa.entity.DishEntity;
import com.plazoleta.jpa.mapper.IDishEntityMapper;
import com.plazoleta.jpa.repository.IDishRepository;
import com.plazoleta.model.dish.Dish;
import com.plazoleta.model.dish.gateways.IDishPersistencePort;
import com.plazoleta.model.exception.DishNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

@RequiredArgsConstructor
public class DishJpaAdapter implements IDishPersistencePort {

    private final IDishRepository dishRepository;
    private final IDishEntityMapper dishEntityMapper;

    @Override
    public void createDish(Dish dish) {
        dishRepository.save(dishEntityMapper.toEntity(dish));
    }

    @Override
    public Dish getDishById(Long id) {
        return dishEntityMapper.toModel(dishRepository.findById(id)
                .orElseThrow(DishNotFoundException::new));
    }


    @Override
    public void updateDish(Dish dish) {
        dishRepository.save(dishEntityMapper.toEntity(dish));
    }

    @Override
    public void updateDishState(Dish dish) {
        dishRepository.save(dishEntityMapper.toEntity(dish));
    }

    @Override
    public List<Dish> getDishesCategorizedByRestaurant(Long restaurantId, Long idCategory, int page, int elementsXpage) {
        Pageable pageable = PageRequest.of(page, elementsXpage, Sort.by("name").ascending());
        Page<DishEntity> dishEntityPage = idCategory == null
                ? dishRepository.findByRestaurantIdAndActive(restaurantId, true, pageable)
                : dishRepository.findByRestaurantIdAndCategoryIdAndActive(restaurantId, idCategory, true, pageable);
        List<DishEntity> dishEntities = dishEntityPage.getContent();

        return dishEntities.stream()
                .map(dishEntityMapper::toModel)
                .toList();
    }
}
