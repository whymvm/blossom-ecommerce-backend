package com.blossom.ecommerce.application.order;

import java.util.UUID;

/** What the customer asks for. The name and price of the product come from the shop. */
public record OrderLine(UUID productId, int quantity) {

}
