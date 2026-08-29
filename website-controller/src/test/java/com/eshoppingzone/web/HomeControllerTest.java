package com.eshoppingzone.web;

import com.eshoppingzone.web.client.ProductWebClient;
import com.eshoppingzone.web.controller.HomeController;
import com.eshoppingzone.web.dto.WebDtos.ProductDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HomeControllerTest {

    @Mock
    private ProductWebClient productWebClient;

    @InjectMocks
    private HomeController homeController;

    @Test
    @DisplayName("Index View - Renders index template for unauthenticated guest")
    void index_RendersIndexPage() {
        MockHttpSession session = new MockHttpSession();
        Model model = new ConcurrentModel();

        when(productWebClient.getAllProducts()).thenReturn(List.of(
                ProductDto.builder().productId(1L).productName("Phone").price(new BigDecimal("1000.00")).build()
        ));

        String viewName = homeController.index(session, model);
        assertEquals("index", viewName);
    }
}
