package com.hackerrank.sample.item.repository;

import com.hackerrank.sample.item.model.Item;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository("itemRepository")
public interface ItemRepository extends JpaRepository<Item, String> {

    @EntityGraph(attributePaths = {
            "pictures",
            "attributes",
            "variations",
            "variations.attributes",
            "variations.pictures",
            "variations.pictures.picture"
    })
    Optional<Item> findItemDetailById(String id);

    @EntityGraph(attributePaths = {
            "pictures",
            "attributes",
            "variations",
            "variations.attributes",
            "variations.pictures",
            "variations.pictures.picture"
    })
    @Query("select distinct i from Item i join i.variations v where v.variationCode = :variationCode")
    Optional<Item> findItemDetailByVariationCode(@Param("variationCode") String variationCode);

    @EntityGraph(attributePaths = {
            "pictures",
            "attributes",
            "variations",
            "variations.attributes",
            "variations.pictures",
            "variations.pictures.picture"
    })
    @Query("select distinct i from Item i")
    List<Item> findAllDetail();
}
