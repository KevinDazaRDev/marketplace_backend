package com.hackerrank.sample.item.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hackerrank.sample.item.dto.ItemResponse;
import com.hackerrank.sample.item.dto.ItemVariationResponse;
import com.hackerrank.sample.item.dto.VariationDefinitionResponse;
import com.hackerrank.sample.item.model.Item;
import com.hackerrank.sample.item.model.ItemAttribute;
import com.hackerrank.sample.item.model.ItemPicture;
import com.hackerrank.sample.item.model.ItemVariation;
import com.hackerrank.sample.item.model.ItemVariationAttribute;
import com.hackerrank.sample.item.model.ItemVariationPicture;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class ItemMapperImplTest {

    private final ItemMapperImpl itemMapper = new ItemMapperImpl();

    @Test
    void toResponse_shouldMapFriendlyNamesPictureIdsVariationDefinitionsAndFallbackPrice() {
        Item item = new Item("MLA-ITEM-TEST-1");
        item.setPriceAmount(new BigDecimal("100.00"));
        item.setCurrencyId("USD");
        item.addAttribute(new ItemAttribute("COLOR", "Black"));

        ItemPicture picture1 = new ItemPicture("PIC-1", "https://cdn.example.com/pic-1.jpg");
        picture1.setPosition(1);
        item.addPicture(picture1);

        ItemPicture picture2 = new ItemPicture("PIC-2", "https://cdn.example.com/pic-2.jpg");
        picture2.setPosition(2);
        item.addPicture(picture2);

        ItemVariation variation1 = new ItemVariation("VAR-1", 3);
        variation1.addAttribute(new ItemVariationAttribute("COLOR", "Black"));
        variation1.addAttribute(new ItemVariationAttribute("STORAGE", "128 GB"));
        variation1.addPicture(new ItemVariationPicture(picture1));
        variation1.addPicture(new ItemVariationPicture(picture2));
        item.addVariation(variation1);

        ItemVariation variation2 = new ItemVariation("VAR-2", 5);
        variation2.setPriceAmount(new BigDecimal("120.00"));
        variation2.setCurrencyId("USD");
        variation2.addAttribute(new ItemVariationAttribute("COLOR", "Blue"));
        variation2.addAttribute(new ItemVariationAttribute("STORAGE", "128 GB"));
        item.addVariation(variation2);

        ItemResponse response = itemMapper.toResponse(item);

        assertNotNull(response);
        assertEquals("Color", response.getAttributes().get(0).getName());

        List<ItemVariationResponse> variations = response.getVariations();
        assertEquals(2, variations.size());

        ItemVariationResponse mappedVariation1 = variations.get(0);
        assertEquals(new BigDecimal("100.00"), mappedVariation1.getPriceAmount());
        assertEquals("USD", mappedVariation1.getCurrencyId());
        assertEquals(List.of("PIC-1", "PIC-2"), mappedVariation1.getPictureIds());
        assertEquals("Color", mappedVariation1.getAttributes().get(0).getName());
        assertEquals("Storage", mappedVariation1.getAttributes().get(1).getName());

        ItemVariationResponse mappedVariation2 = variations.get(1);
        assertEquals(new BigDecimal("120.00"), mappedVariation2.getPriceAmount());
        assertEquals("USD", mappedVariation2.getCurrencyId());

        List<VariationDefinitionResponse> definitions = response.getVariationDefinitions();
        assertEquals(2, definitions.size());

        VariationDefinitionResponse colorDefinition = definitions.stream()
                .filter(def -> "COLOR".equals(def.getTechnicalName()))
                .findFirst()
                .orElseThrow();

        assertEquals("Color", colorDefinition.getName());
        assertEquals(List.of("Black", "Blue"), colorDefinition.getValueNames());

        VariationDefinitionResponse storageDefinition = definitions.stream()
                .filter(def -> "STORAGE".equals(def.getTechnicalName()))
                .findFirst()
                .orElseThrow();

        assertEquals("Storage", storageDefinition.getName());
        assertEquals(1, storageDefinition.getValueNames().size());
        assertTrue(storageDefinition.getValueNames().contains("128 GB"));
    }

    @Test
    void toResponse_shouldDeduplicatePicturesAndLimitToTen() {
        Item item = new Item("MLA-ITEM-TEST-2");

        ItemVariation variation = new ItemVariation("VAR-IMG", 10);
        ItemPicture firstPicture = null;

        for (int i = 1; i <= 12; i++) {
            String code = "PIC-" + i;
            ItemPicture picture = new ItemPicture(code, "https://cdn.example.com/" + code + ".jpg");
            picture.setPosition(i);
            item.addPicture(picture);
            variation.addPicture(new ItemVariationPicture(picture));
            if (i == 1) {
                firstPicture = picture;
            }
        }

        variation.addPicture(new ItemVariationPicture(firstPicture));
        item.addPicture(firstPicture);
        item.addVariation(variation);

        ItemResponse response = itemMapper.toResponse(item);

        assertEquals(10, response.getPictures().size());
        assertEquals("PIC-1", response.getPictures().get(0).getPictureCode());
        assertEquals(10, response.getPictures().stream().map(p -> p.getPictureCode()).distinct().count());

        List<String> variationPictureIds = response.getVariations().get(0).getPictureIds();
        assertEquals(10, variationPictureIds.size());
        assertEquals(10, variationPictureIds.stream().distinct().count());
        assertEquals("PIC-1", variationPictureIds.get(0));
    }
}