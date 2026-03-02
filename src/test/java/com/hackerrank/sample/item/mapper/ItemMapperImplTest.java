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
    void toResponse_shouldApplyVariationOverrides_whenVariationCodeSelected() {
        Item item = new Item("MLA-ITEM-TEST-OVERRIDE");
        item.setProductIdentifier("IPHONE-17-PRO-MAX-BASE");
        item.setTitle("iPhone 17 Pro Max");
        item.setDescriptionPlainText("Base description");
        item.setPriceAmount(new BigDecimal("9999.00"));
        item.setOriginalPriceAmount(new BigDecimal("10999.00"));
        item.setDiscountPercent(new BigDecimal("9.09"));
        item.setCurrencyId("COP");
        item.addAttribute(new ItemAttribute("BRAND", "Apple"));
        item.addAttribute(new ItemAttribute("MODEL", "iPhone 17 Pro Max"));
        item.addAttribute(new ItemAttribute("INTERNAL_STORAGE", "512 GB"));

        ItemPicture basePicture = new ItemPicture("PIC-BASE", "https://cdn.example.com/base.jpg");
        basePicture.setPosition(1);
        item.addPicture(basePicture);

        ItemPicture bluePicture = new ItemPicture("PIC-BLUE", "https://cdn.example.com/blue.jpg");
        bluePicture.setPosition(2);
        item.addPicture(bluePicture);

        ItemVariation variation = new ItemVariation("VAR-BLUE-1TB", 7);
        variation.setTitleOverride("iPhone 17 Pro Max (1 TB) - Azul profundo");
        variation.setProductIdentifierOverride("IPHONE-17-PRO-MAX-BLUE-1TB");
        variation.setDescriptionPlainTextOverride("Blue 1TB description");
        variation.setPriceAmount(new BigDecimal("8389.90"));
        variation.setOriginalPriceAmount(new BigDecimal("9999.00"));
        variation.setDiscountPercent(new BigDecimal("16.09"));
        variation.setCurrencyId("COP");
        variation.addAttribute(new ItemVariationAttribute("COLOR", "Blue"));
        variation.addAttribute(new ItemVariationAttribute("STORAGE", "1 TB"));
        variation.addPicture(new ItemVariationPicture(bluePicture));
        item.addVariation(variation);

        ItemResponse response = itemMapper.toResponse(item, "VAR-BLUE-1TB");

        assertEquals("VAR-BLUE-1TB", response.getSelectedVariation());
        assertTrue(response.isVariationResolved());
        assertEquals("iPhone 17 Pro Max (1 TB) - Azul profundo", response.getTitle());
        assertEquals("IPHONE-17-PRO-MAX-BLUE-1TB", response.getProductIdentifier());
        assertEquals(new BigDecimal("8389.90"), response.getPriceAmount());
        assertEquals(new BigDecimal("9999.00"), response.getOriginalPriceAmount());
        assertEquals(new BigDecimal("16.09"), response.getDiscountPercent());
        assertEquals("Blue 1TB description", response.getDescriptionPlainText());
        assertEquals(4, response.getAttributes().size());
        assertEquals("Apple", response.getAttributes().get(0).getValueName());
        assertEquals("1 TB", response.getAttributes().get(2).getValueName());
        assertEquals("PIC-BLUE", response.getPictures().get(0).getPictureCode());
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
    @Test
    void toResponse_shouldNormalizeVariationAttributesSchema_whenOneVariationMissesAField() {
        Item item = new Item("MLA-ITEM-TEST-3");
        item.setPriceAmount(new BigDecimal("100.00"));
        item.setCurrencyId("USD");

        ItemVariation variation1 = new ItemVariation("VAR-1", 3);
        variation1.addAttribute(new ItemVariationAttribute("COLOR", "Black"));
        variation1.addAttribute(new ItemVariationAttribute("STORAGE", "128 GB"));
        item.addVariation(variation1);

        ItemVariation variation2 = new ItemVariation("VAR-2", 5);
        variation2.addAttribute(new ItemVariationAttribute("COLOR", "Blue"));
        item.addVariation(variation2);

        ItemResponse response = itemMapper.toResponse(item);

        List<ItemVariationResponse> variations = response.getVariations();
        assertEquals(2, variations.size());
        assertEquals(2, variations.get(0).getAttributes().size());
        assertEquals(2, variations.get(1).getAttributes().size());
        assertEquals("COLOR", variations.get(1).getAttributes().get(0).getTechnicalName());
        assertEquals("STORAGE", variations.get(1).getAttributes().get(1).getTechnicalName());
        assertEquals(null, variations.get(1).getAttributes().get(1).getValueName());
    }
}

