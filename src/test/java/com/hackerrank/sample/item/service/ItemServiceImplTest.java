package com.hackerrank.sample.item.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.hackerrank.sample.exception.BadResourceRequestException;
import com.hackerrank.sample.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.item.dto.ItemResponse;
import com.hackerrank.sample.item.mapper.ItemMapper;
import com.hackerrank.sample.item.model.Item;
import com.hackerrank.sample.item.model.ItemVariation;
import com.hackerrank.sample.item.model.ItemVariationAttribute;
import com.hackerrank.sample.item.repository.ItemRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemMapper itemMapper;

    @InjectMocks
    private ItemServiceImpl itemService;

    @Test
    void getItemDetailById_shouldReturnMappedDto_whenItemExists() {
        String itemId = "MLA-ITEM-0001";
        Item item = new Item(itemId);
        ItemResponse expectedResponse = new ItemResponse();
        expectedResponse.setId(itemId);

        when(itemRepository.findItemDetailById(itemId)).thenReturn(Optional.of(item));
        when(itemMapper.toResponse(item)).thenReturn(expectedResponse);

        ItemResponse result = itemService.getItemDetailById(itemId);

        assertSame(expectedResponse, result);
        verify(itemRepository).findItemDetailById(itemId);
        verify(itemMapper).toResponse(item);
    }

    @Test
    void getItemDetailById_shouldResolveFirstVariationByDefault_whenItemHasVariations() {
        String itemId = "MLA-ITEM-0001";
        String firstVariationCode = "VAR-ITEM-0001-BLACK-128";

        Item item = new Item(itemId);
        item.addVariation(new ItemVariation(firstVariationCode, 10));
        item.addVariation(new ItemVariation("VAR-ITEM-0001-BLUE-256", 7));

        ItemResponse expectedResponse = new ItemResponse();
        expectedResponse.setId(itemId);
        expectedResponse.setSelectedVariation(firstVariationCode);
        expectedResponse.setVariationResolved(true);

        when(itemRepository.findItemDetailById(itemId)).thenReturn(Optional.of(item));
        when(itemMapper.toResponse(item, firstVariationCode)).thenReturn(expectedResponse);

        ItemResponse result = itemService.getItemDetailById(itemId);

        assertSame(expectedResponse, result);
        verify(itemRepository).findItemDetailById(itemId);
        verify(itemMapper).toResponse(item, firstVariationCode);
    }

    @Test
    void getItemDetailById_shouldResolveFirstInStockVariationByDefault_whenFirstVariationHasNoStock() {
        String itemId = "MLA-ITEM-0001";
        String outOfStockVariationCode = "VAR-ITEM-0001-BLACK-128";
        String inStockVariationCode = "VAR-ITEM-0001-BLUE-256";

        Item item = new Item(itemId);
        item.addVariation(new ItemVariation(outOfStockVariationCode, 0));
        item.addVariation(new ItemVariation(inStockVariationCode, 7));

        ItemResponse expectedResponse = new ItemResponse();
        expectedResponse.setId(itemId);
        expectedResponse.setSelectedVariation(inStockVariationCode);
        expectedResponse.setVariationResolved(true);

        when(itemRepository.findItemDetailById(itemId)).thenReturn(Optional.of(item));
        when(itemMapper.toResponse(item, inStockVariationCode)).thenReturn(expectedResponse);

        ItemResponse result = itemService.getItemDetailById(itemId);

        assertSame(expectedResponse, result);
        verify(itemRepository).findItemDetailById(itemId);
        verify(itemMapper).toResponse(item, inStockVariationCode);
    }
    @Test
    void getItemDetailById_shouldSelectVariation_whenVariationCodeProvided() {
        String itemId = "MLA-ITEM-0001";
        String variationCode = "VAR-ITEM-0001-BLUE-256";
        Item item = new Item(itemId);
        item.addVariation(new ItemVariation(variationCode, 10));
        ItemResponse expectedResponse = new ItemResponse();
        expectedResponse.setId(itemId);
        expectedResponse.setSelectedVariation(variationCode);
        expectedResponse.setVariationResolved(true);

        when(itemRepository.findItemDetailById(itemId)).thenReturn(Optional.of(item));
        when(itemMapper.toResponse(item, variationCode)).thenReturn(expectedResponse);

        ItemResponse result = itemService.getItemDetailById(itemId, variationCode);

        assertSame(expectedResponse, result);
        assertTrue(result.isVariationResolved());
        verify(itemRepository).findItemDetailById(itemId);
        verify(itemMapper).toResponse(item, variationCode);
    }

    @Test
    void getItemDetailById_shouldTreatBlankVariationCodeAsNotProvided() {
        String itemId = "MLA-ITEM-0001";
        String defaultVariationCode = "VAR-ITEM-0001-BLACK-128";

        Item item = new Item(itemId);
        item.addVariation(new ItemVariation(defaultVariationCode, 5));

        ItemResponse expectedResponse = new ItemResponse();
        expectedResponse.setId(itemId);
        expectedResponse.setSelectedVariation(defaultVariationCode);
        expectedResponse.setVariationResolved(true);

        when(itemRepository.findItemDetailById(itemId)).thenReturn(Optional.of(item));
        when(itemMapper.toResponse(item, defaultVariationCode)).thenReturn(expectedResponse);

        ItemResponse result = itemService.getItemDetailById(itemId, "   ");

        assertSame(expectedResponse, result);
        verify(itemRepository).findItemDetailById(itemId);
        verify(itemMapper).toResponse(item, defaultVariationCode);
    }
    @Test
    void getItemDetailById_shouldThrowBadRequest_whenVariationDoesNotBelongToItem() {
        String itemId = "MLA-ITEM-0001";
        String variationCode = "VAR-ITEM-9999-UNKNOWN";

        Item item = new Item(itemId);
        item.addVariation(new ItemVariation("VAR-ITEM-0001-BLACK-128", 10));

        when(itemRepository.findItemDetailById(itemId)).thenReturn(Optional.of(item));

        BadResourceRequestException ex = assertThrows(
                BadResourceRequestException.class,
                () -> itemService.getItemDetailById(itemId, variationCode)
        );

        assertTrue(ex.getMessage().contains("does not belong to item"));
        verify(itemRepository).findItemDetailById(itemId);
        verifyNoInteractions(itemMapper);
    }

    @Test
    void getItemDetailById_shouldThrowNotFound_whenItemDoesNotExist() {
        String itemId = "MLA-ITEM-9999";
        when(itemRepository.findItemDetailById(itemId)).thenReturn(Optional.empty());

        assertThrows(NoSuchResourceFoundException.class, () -> itemService.getItemDetailById(itemId));

        verify(itemRepository).findItemDetailById(itemId);
        verifyNoInteractions(itemMapper);
    }

    @Test
    void getItemDetailByVariationCode_shouldReturnMappedDto_whenVariationExists() {
        String variationCode = "VAR-ITEM-0001-BLUE-256";
        Item item = new Item("MLA-ITEM-0001");
        ItemResponse expectedResponse = new ItemResponse();
        expectedResponse.setId("MLA-ITEM-0001");
        expectedResponse.setSelectedVariation(variationCode);
        expectedResponse.setVariationResolved(true);

        when(itemRepository.findItemDetailByVariationCode(variationCode)).thenReturn(Optional.of(item));
        when(itemMapper.toResponse(item, variationCode)).thenReturn(expectedResponse);

        ItemResponse result = itemService.getItemDetailByVariationCode(variationCode);

        assertSame(expectedResponse, result);
        verify(itemRepository).findItemDetailByVariationCode(variationCode);
        verify(itemMapper).toResponse(item, variationCode);
    }

    @Test
    void getItemDetailByVariationCode_shouldThrowNotFound_whenVariationDoesNotExist() {
        String variationCode = "VAR-ITEM-UNKNOWN";
        when(itemRepository.findItemDetailByVariationCode(variationCode)).thenReturn(Optional.empty());

        assertThrows(NoSuchResourceFoundException.class, () -> itemService.getItemDetailByVariationCode(variationCode));

        verify(itemRepository).findItemDetailByVariationCode(variationCode);
        verifyNoInteractions(itemMapper);
    }

    @Test
    void getItemDetailById_shouldPropagateException_whenRepositoryFails() {
        String itemId = "MLA-ITEM-ERROR";
        RuntimeException expectedException = new RuntimeException("Database error");
        when(itemRepository.findItemDetailById(itemId)).thenThrow(expectedException);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> itemService.getItemDetailById(itemId));

        assertSame(expectedException, thrown);
        verify(itemRepository).findItemDetailById(itemId);
        verifyNoInteractions(itemMapper);
    }

    @Test
    void getAllItems_shouldReturnMappedList_whenRepositoryReturnsItems() {
        List<Item> items = List.of(new Item("MLA-ITEM-0001"), new Item("MLA-ITEM-0002"));
        ItemResponse response1 = new ItemResponse();
        response1.setId("MLA-ITEM-0001");
        ItemResponse response2 = new ItemResponse();
        response2.setId("MLA-ITEM-0002");
        List<ItemResponse> expectedResponses = List.of(response1, response2);

        when(itemRepository.findAllDetail()).thenReturn(items);
        when(itemMapper.toResponseList(items)).thenReturn(expectedResponses);

        List<ItemResponse> result = itemService.getAllItems();

        assertSame(expectedResponses, result);
        verify(itemRepository).findAllDetail();
        verify(itemMapper).toResponseList(items);
    }

    @Test
    void getAllItems_shouldReturnEmptyList_whenRepositoryReturnsEmpty() {
        List<Item> items = List.of();
        List<ItemResponse> expectedResponses = List.of();

        when(itemRepository.findAllDetail()).thenReturn(items);
        when(itemMapper.toResponseList(items)).thenReturn(expectedResponses);

        List<ItemResponse> result = itemService.getAllItems();

        assertSame(expectedResponses, result);
        verify(itemRepository).findAllDetail();
        verify(itemMapper).toResponseList(items);
    }

    @Test
    void getItemDetailById_shouldThrowBadRequest_whenVariationAttributeSchemaIsInconsistent() {
        String itemId = "MLA-ITEM-0001";
        Item item = new Item(itemId);

        ItemVariation variation1 = new ItemVariation("VAR-1", 10);
        variation1.addAttribute(new ItemVariationAttribute("COLOR", "Black"));
        variation1.addAttribute(new ItemVariationAttribute("STORAGE", "128 GB"));
        item.addVariation(variation1);

        ItemVariation variation2 = new ItemVariation("VAR-2", 8);
        variation2.addAttribute(new ItemVariationAttribute("COLOR", "Blue"));
        item.addVariation(variation2);

        when(itemRepository.findItemDetailById(itemId)).thenReturn(Optional.of(item));

        assertThrows(BadResourceRequestException.class, () -> itemService.getItemDetailById(itemId));

        verify(itemRepository).findItemDetailById(itemId);
        verifyNoInteractions(itemMapper);
    }
}
