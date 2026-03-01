package com.hackerrank.sample.item.repository;

import com.hackerrank.sample.item.model.Item;
import jakarta.transaction.Transactional;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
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
}
