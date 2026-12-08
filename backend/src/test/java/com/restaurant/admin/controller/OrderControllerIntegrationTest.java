package com.restaurant.admin.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurant.admin.entity.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldRetrieveAllSeededOrders() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)))
                .andExpect(jsonPath("$[0].orderCode").exists())
                .andExpect(jsonPath("$[0].customerName").exists())
                .andExpect(jsonPath("$[0].mobileNumber").exists())
                .andExpect(jsonPath("$[0].totalAmount").exists())
                .andExpect(jsonPath("$[0].status").exists())
                .andExpect(jsonPath("$[0].orderDate").exists());
    }

    @Test
    void shouldFilterOrdersByStatusEndpointAndQueryParam() throws Exception {
        mockMvc.perform(get("/api/orders/status/PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].status", is("PENDING")));

        mockMvc.perform(get("/api/orders").param("status", "preparing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].status", is("PREPARING")));
    }

    @Test
    void shouldSearchOrdersByCustomerNameOrOrderCodeOrNumericId() throws Exception {
        mockMvc.perform(get("/api/orders").param("search", "Aarav"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].orderCode", is("ORD-1001")));

        mockMvc.perform(get("/api/orders").param("search", "ORD-1003"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].customerName", is("Daniel Brooks")));

        MvcResult listResult = mockMvc.perform(get("/api/orders").param("search", "Maya"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode arr = objectMapper.readTree(listResult.getResponse().getContentAsString());
        long mayaOrderId = arr.get(0).get("id").asLong();

        mockMvc.perform(get("/api/orders").param("search", "#" + mayaOrderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.customerName == 'Maya Lin')]", hasSize(1)));
    }

    @Test
    void shouldRetrieveIndividualOrderDetailsWithItems() throws Exception {
        MvcResult listResult = mockMvc.perform(get("/api/orders").param("search", "ORD-1001"))
                .andExpect(status().isOk())
                .andReturn();
        long orderId = objectMapper.readTree(listResult.getResponse().getContentAsString())
                .get(0).get("id").asLong();

        mockMvc.perform(get("/api/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderCode", is("ORD-1001")))
                .andExpect(jsonPath("$.customerName", is("Aarav Sharma")))
                .andExpect(jsonPath("$.items", hasSize(3)))
                .andExpect(jsonPath("$.items[0].itemName").exists())
                .andExpect(jsonPath("$.items[0].category").exists());
    }

    @Test
    void shouldUpdateOrderStatusAndReflectInDashboardStats() throws Exception {
        MvcResult listResult = mockMvc.perform(get("/api/orders").param("search", "ORD-1001"))
                .andExpect(status().isOk())
                .andReturn();
        long orderId = objectMapper.readTree(listResult.getResponse().getContentAsString())
                .get(0).get("id").asLong();

        mockMvc.perform(patch("/api/orders/" + orderId + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PREPARING\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is(OrderStatus.PREPARING.name())));

        mockMvc.perform(get("/api/orders/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalOrders", is(10)))
                .andExpect(jsonPath("$.statusCounts.PENDING", is(1)))
                .andExpect(jsonPath("$.statusCounts.PREPARING", is(3)));
    }

    @Test
    void shouldCreateNewOrderWithValidPayload() throws Exception {
        MvcResult menuResult = mockMvc.perform(get("/api/menu-items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andReturn();
        long foodItemId = objectMapper.readTree(menuResult.getResponse().getContentAsString())
                .get(0).get("id").asLong();

        String payload = """
                {
                  "customerName": "Jordan Lee",
                  "mobileNumber": "+1-555-777-8899",
                  "customerEmail": "jordan@example.com",
                  "orderType": "TAKEAWAY",
                  "deliveryAddress": "Counter Pickup",
                  "notes": "Extra spicy",
                  "items": [
                    { "foodItemId": %d, "quantity": 2 }
                  ]
                }
                """.formatted(foodItemId);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerName", is("Jordan Lee")))
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andExpect(jsonPath("$.items", hasSize(1)));
    }

    @Test
    void shouldReturnStructuredErrorsForNotFoundAndValidationFailures() throws Exception {
        mockMvc.perform(get("/api/orders/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("999999")));

        mockMvc.perform(get("/api/orders/status/NOT_A_STATUS"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("Invalid order status")));

        mockMvc.perform(patch("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INVALID_ENUM\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("Invalid order status")));

        mockMvc.perform(patch("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.fieldErrors.status", is("Order status is required")));

        mockMvc.perform(get("/api/orders/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    void shouldSupportPutStatusHealthAndCreateOrderValidation() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));

        mockMvc.perform(get("/api/orders/status/ALL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)));

        MvcResult listResult = mockMvc.perform(get("/api/orders").param("search", "ORD-1002"))
                .andExpect(status().isOk())
                .andReturn();
        long orderId = objectMapper.readTree(listResult.getResponse().getContentAsString())
                .get(0).get("id").asLong();

        mockMvc.perform(put("/api/orders/" + orderId + "/status")
                        .header("Origin", "http://127.0.0.1:5173")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"READY\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("READY")));

        mockMvc.perform(patch("/api/orders/" + orderId + "/status")
                        .header("Origin", "https://bistro-admin.netlify.app")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DELIVERED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("DELIVERED")));

        String invalidOrderPayload = """
                {
                  "customerName": "",
                  "mobileNumber": "12",
                  "items": []
                }
                """;
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidOrderPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.customerName").exists())
                .andExpect(jsonPath("$.fieldErrors.mobileNumber").exists())
                .andExpect(jsonPath("$.fieldErrors.items").exists());
    }
}
