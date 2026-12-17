package com.innowise.userservice.controller;

import com.innowise.userservice.dto.PaymentCardResponseDto;
import com.innowise.userservice.mapper.PaymentCardMapper;
import com.innowise.userservice.model.PaymentCard;
import com.innowise.userservice.model.User;
import com.innowise.userservice.service.PaymentCardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PaymentCardControllerTest {

    @Mock
    private PaymentCardService cardService;

    @Mock
    private PaymentCardMapper cardMapper;

    @InjectMocks
    private PaymentCardController paymentCardController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(paymentCardController)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void getAllCards_ShouldReturnPage() throws Exception {
        User user = new User();
        user.setId(1L);

        PaymentCard card = new PaymentCard();
        card.setId(10L);
        card.setNumber("1234567812345678");
        card.setHolder("EVGENIY TEST");
        card.setExpirationDate(LocalDate.of(2030, 1, 1));
        card.setUser(user);

        PaymentCardResponseDto dto = new PaymentCardResponseDto();
        dto.setId(10L);
        dto.setUserId(1L);
        dto.setNumber("1234567812345678");
        dto.setHolder("EVGENIY TEST");

        Page<PaymentCard> page = new PageImpl<>(List.of(card), PageRequest.of(0, 10), 1);
        when(cardService.getAllCards(eq("Evgeniy"), eq("Test"), any(Pageable.class))).thenReturn(page);
        when(cardMapper.toResponseDto(card)).thenReturn(dto);

        mockMvc.perform(get("/api/cards")
                        .param("name", "Evgeniy")
                        .param("surname", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.content[0].holder").value("EVGENIY TEST"))
                .andExpect(jsonPath("$.content[0].userId").value(1));
    }

    @Test
    void getAllCards_WithoutFilters_ShouldReturnPage() throws Exception {
        PaymentCard card = new PaymentCard();
        card.setId(11L);

        PaymentCardResponseDto dto = new PaymentCardResponseDto();
        dto.setId(11L);

        Page<PaymentCard> page = new PageImpl<>(List.of(card), PageRequest.of(0, 10), 1);
        when(cardService.getAllCards(eq(null), eq(null), any(Pageable.class))).thenReturn(page);
        when(cardMapper.toResponseDto(card)).thenReturn(dto);

        mockMvc.perform(get("/api/cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(11));
    }
}
