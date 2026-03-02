package com.hackerrank.sample.item.repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hackerrank.sample.item.model.Item;
import com.hackerrank.sample.item.model.ItemVariation;
import com.hackerrank.sample.item.model.ItemVariationPicture;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceUnitUtil;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class ItemRepositoryIntegrationTest {

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void findItemDetailById_shouldLoadFullGraph_whenItemExists() {
        Optional<Item> result = itemRepository.findItemDetailById("MLA-ITEM-0001");

        assertTrue(result.isPresent());

        Item item = result.get();
        PersistenceUnitUtil persistenceUnitUtil = entityManagerFactory.getPersistenceUnitUtil();

        assertTrue(persistenceUnitUtil.isLoaded(item, "pictures"));
        assertTrue(persistenceUnitUtil.isLoaded(item, "attributes"));
        assertTrue(persistenceUnitUtil.isLoaded(item, "variations"));

        assertFalse(item.getVariations().isEmpty());
        ItemVariation variation = item.getVariations().get(0);

        assertTrue(persistenceUnitUtil.isLoaded(variation, "attributes"));
        assertTrue(persistenceUnitUtil.isLoaded(variation, "pictures"));

        assertFalse(variation.getPictures().isEmpty());
        ItemVariationPicture variationPicture = variation.getPictures().get(0);

        assertTrue(persistenceUnitUtil.isLoaded(variationPicture, "picture"));
        assertNotNull(variationPicture.getPicture());
        assertNotNull(variationPicture.getPicture().getPictureCode());
    }

    @Test
    void findItemDetailByVariationCode_shouldLoadFullGraph_whenVariationExists() {
        Optional<Item> result = itemRepository.findItemDetailByVariationCode("VAR-ITEM-0002-BLUE-16-512");

        assertTrue(result.isPresent());

        Item item = result.get();
        PersistenceUnitUtil persistenceUnitUtil = entityManagerFactory.getPersistenceUnitUtil();

        assertTrue(persistenceUnitUtil.isLoaded(item, "pictures"));
        assertTrue(persistenceUnitUtil.isLoaded(item, "attributes"));
        assertTrue(persistenceUnitUtil.isLoaded(item, "variations"));
        assertFalse(item.getVariations().isEmpty());
    }

    @Test
    void findItemDetailById_shouldReturnEmpty_whenItemDoesNotExist() {
        Optional<Item> result = itemRepository.findItemDetailById("MLA-ITEM-DOES-NOT-EXIST");

        assertTrue(result.isEmpty());
    }

    @Test
    void findItemDetailByVariationCode_shouldReturnEmpty_whenVariationDoesNotExist() {
        Optional<Item> result = itemRepository.findItemDetailByVariationCode("VAR-ITEM-DOES-NOT-EXIST");

        assertTrue(result.isEmpty());
    }
}