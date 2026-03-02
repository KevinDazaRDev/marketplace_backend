package com.hackerrank.sample.item.controller;

import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hackerrank.sample.exception.BadResourceRequestException;
import com.hackerrank.sample.exception.GlobalExceptionHandler;
import com.hackerrank.sample.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.item.dto.ItemAttributeResponse;
import com.hackerrank.sample.item.dto.ItemPictureResponse;
import com.hackerrank.sample.item.dto.ItemResponse;
import com.hackerrank.sample.item.dto.ItemVariationAttributeResponse;
import com.hackerrank.sample.item.dto.ItemVariationResponse;
import com.hackerrank.sample.item.dto.VariationDefinitionResponse;
import com.hackerrank.sample.item.service.ItemService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ItemController.class)
@Import(GlobalExceptionHandler.class)
class ItemControllerContractTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ItemService itemService;

    @Test
    void getItemDetail_shouldReturnDetailContract_whenItemExists() throws Exception {
        ItemResponse response = createItemResponse("MLA-ITEM-0001", "iPhone 15 128GB Black", null, false);
        when(itemService.getItemDetailById("MLA-ITEM-0001", null)).thenReturn(response);

        mockMvc.perform(get("/items/{id}", "MLA-ITEM-0001"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("MLA-ITEM-0001"))
                .andExpect(jsonPath("$.attributes[0].technical_name").value("COLOR"))
                .andExpect(jsonPath("$.attributes[0].name").value("Color"))
                .andExpect(jsonPath("$.variations[0].picture_ids[0]").value("PIC-ITEM-0001-FRONT"))
                .andExpect(jsonPath("$.variations[0].attributes[1].name").value("Storage"))
                .andExpect(jsonPath("$.variation_definitions[0].technical_name").value("COLOR"))
                .andExpect(jsonPath("$.variation_definitions[0].name").value("Color"))
                .andExpect(jsonPath("$.variation_definitions[0].value_names[1]").value("Blue"));
    }

    @Test
    void getItemDetail_shouldResolveSelectedVariation_whenVariationCodeProvided() throws Exception {
        ItemResponse response = createItemResponse(
                "MLA-ITEM-0001",
                "iPhone 15 256GB Blue",
                "VAR-ITEM-0001-BLUE-256",
                true
        );
        when(itemService.getItemDetailById("MLA-ITEM-0001", "VAR-ITEM-0001-BLUE-256")).thenReturn(response);

        mockMvc.perform(get("/items/{id}", "MLA-ITEM-0001").param("variationCode", "VAR-ITEM-0001-BLUE-256"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.selected_variation").value("VAR-ITEM-0001-BLUE-256"))
                .andExpect(jsonPath("$.variation_resolved").value(true))
                .andExpect(jsonPath("$.title").value("iPhone 15 256GB Blue"))
                .andExpect(jsonPath("$.priceAmount").value(1399.99))
                .andExpect(jsonPath("$.pictures[0].pictureCode").value("PIC-ITEM-0001-BACK"));
    }

    @Test
    void getItemDetailByVariationCode_shouldReturnResolvedContract_whenVariationExists() throws Exception {
        ItemResponse response = createItemResponse(
                "MLA-ITEM-0001",
                "iPhone 15 256GB Blue",
                "VAR-ITEM-0001-BLUE-256",
                true
        );
        when(itemService.getItemDetailByVariationCode("VAR-ITEM-0001-BLUE-256")).thenReturn(response);

        mockMvc.perform(get("/items/variations/{variationCode}", "VAR-ITEM-0001-BLUE-256"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("MLA-ITEM-0001"))
                .andExpect(jsonPath("$.selected_variation").value("VAR-ITEM-0001-BLUE-256"))
                .andExpect(jsonPath("$.variation_resolved").value(true));
    }

    @Test
    void getItemDetail_shouldReturnNotFoundErrorPayload_whenItemDoesNotExist() throws Exception {
        when(itemService.getItemDetailById("MLA-ITEM-9999", null))
                .thenThrow(new NoSuchResourceFoundException("No item with given id found."));

        mockMvc.perform(get("/items/{id}", "MLA-ITEM-9999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("No item with given id found."))
                .andExpect(jsonPath("$.path").value("/items/MLA-ITEM-9999"));
    }

    @Test
    void getItemDetail_shouldReturnBadRequestErrorPayload_whenRequestIsInvalid() throws Exception {
        when(itemService.getItemDetailById("MLA-ITEM-BAD", null))
                .thenThrow(new BadResourceRequestException("Invalid item id format."));

        mockMvc.perform(get("/items/{id}", "MLA-ITEM-BAD"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid item id format."))
                .andExpect(jsonPath("$.path").value("/items/MLA-ITEM-BAD"));
    }    @Test
    void getItemDetail_shouldReturnBadRequest_whenVariationDoesNotBelongToItem() throws Exception {
        when(itemService.getItemDetailById("MLA-ITEM-0001", "VAR-ITEM-9999-UNKNOWN"))
                .thenThrow(new BadResourceRequestException(
                        "Variation code VAR-ITEM-9999-UNKNOWN does not belong to item MLA-ITEM-0001."
                ));

        mockMvc.perform(get("/items/{id}", "MLA-ITEM-0001").param("variationCode", "VAR-ITEM-9999-UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(
                        "Variation code VAR-ITEM-9999-UNKNOWN does not belong to item MLA-ITEM-0001."
                ))
                .andExpect(jsonPath("$.path").value("/items/MLA-ITEM-0001"));
    }


    @Test
    void getAllItems_shouldReturnListContract_whenItemsExist() throws Exception {
        ItemResponse response1 = createItemResponse("MLA-ITEM-0001", "iPhone 15 128GB Black", null, false);
        ItemResponse response2 = createItemResponse("MLA-ITEM-0002", "iPhone 15 256GB Blue", null, false);
        when(itemService.getAllItems()).thenReturn(List.of(response1, response2));

        mockMvc.perform(get("/items"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("MLA-ITEM-0001"))
                .andExpect(jsonPath("$[0].variations[0].picture_ids[1]").value("PIC-ITEM-0001-SIDE"))
                .andExpect(jsonPath("$[1].id").value("MLA-ITEM-0002"));
    }

    @Test
    void getAllItems_shouldReturnEmptyArray_whenNoItems() throws Exception {
        when(itemService.getAllItems()).thenReturn(List.of());

        mockMvc.perform(get("/items"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(0));
    }

    private ItemResponse createItemResponse(String id, String title, String selectedVariation, boolean variationResolved) {
        ItemResponse response = new ItemResponse();
        response.setId(id);
        response.setTitle(title);
        response.setPriceAmount(new BigDecimal("1299.99"));
        response.setCurrencyId("USD");
        response.setSelectedVariation(selectedVariation);
        response.setVariationResolved(variationResolved);

        ItemAttributeResponse itemAttribute = new ItemAttributeResponse("COLOR", "Color", "Black");
        response.setAttributes(List.of(itemAttribute));

        ItemPictureResponse pictureFront = new ItemPictureResponse();
        pictureFront.setPictureCode("PIC-ITEM-0001-FRONT");
        pictureFront.setPosition(1);
        ItemPictureResponse pictureBack = new ItemPictureResponse();
        pictureBack.setPictureCode("PIC-ITEM-0001-BACK");
        pictureBack.setPosition(2);
        response.setPictures(variationResolved ? List.of(pictureBack, pictureFront) : List.of(pictureFront, pictureBack));

        ItemVariationResponse variation = new ItemVariationResponse();
        variation.setVariationCode("VAR-ITEM-0001-BLACK-128");
        variation.setPriceAmount(new BigDecimal("1299.99"));
        variation.setCurrencyId("USD");
        variation.setPictureIds(List.of("PIC-ITEM-0001-FRONT", "PIC-ITEM-0001-SIDE"));
        variation.setAttributes(List.of(
                new ItemVariationAttributeResponse("COLOR", "Color", "Black"),
                new ItemVariationAttributeResponse("STORAGE", "Storage", "128 GB")
        ));

        ItemVariationResponse selected = new ItemVariationResponse();
        selected.setVariationCode("VAR-ITEM-0001-BLUE-256");
        selected.setPriceAmount(new BigDecimal("1399.99"));
        selected.setCurrencyId("USD");
        selected.setPictureIds(List.of("PIC-ITEM-0001-BACK", "PIC-ITEM-0001-FRONT"));
        selected.setAttributes(List.of(
                new ItemVariationAttributeResponse("COLOR", "Color", "Blue"),
                new ItemVariationAttributeResponse("STORAGE", "Storage", "256 GB")
        ));

        response.setVariations(List.of(variation, selected));

        VariationDefinitionResponse definitionColor = new VariationDefinitionResponse();
        definitionColor.setTechnicalName("COLOR");
        definitionColor.setName("Color");
        definitionColor.setValueNames(List.of("Black", "Blue"));

        VariationDefinitionResponse definitionStorage = new VariationDefinitionResponse();
        definitionStorage.setTechnicalName("STORAGE");
        definitionStorage.setName("Storage");
        definitionStorage.setValueNames(List.of("128 GB", "256 GB"));

        response.setVariationDefinitions(List.of(definitionColor, definitionStorage));
        if (variationResolved) {
            response.setPriceAmount(new BigDecimal("1399.99"));
        }
        return response;
    }
}