package com.quantlab.core.broker;

/**
 * Common Broker Execution Interface for Multi-Tenant Unified Routing.
 * Implementations (e.g., ArihantBrokerClient, IndiabullsBrokerClient) will be
 * resolved dynamically at runtime by the OrderManager based on the JWT tenant_id.
 */
public interface BrokerClientInterface {

    /**
     * Executes a new order on the broker's exchange.
     */
    String placeOrder(String tenantId, Object orderDetails);

    /**
     * Modifies an existing open order.
     */
    String modifyOrder(String tenantId, String orderId, Object newDetails);

    /**
     * Cancels an open order.
     */
    boolean cancelOrder(String tenantId, String orderId);

    /**
     * Fetches the live order book for a specific tenant.
     */
    Object getOrderBook(String tenantId);

    /**
     * Fetches current MTM/Positions for a specific tenant.
     */
    Object getPositions(String tenantId);
}
