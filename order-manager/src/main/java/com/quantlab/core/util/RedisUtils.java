package com.quantlab.core.util;

import com.quantlab.core.model.OrderDetails;
import com.quantlab.core.model.OrderStatus;
import com.quantlab.core.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.quantlab.core.model.Constants.OD_TR;
import static com.quantlab.core.model.Constants.SIGNAL_ORDER_STATUS_COMPLETED;

@Component
public class RedisUtils {

    @Autowired
    private OrderRepository orderRepository;

    public void markSignalAsCompleted(String signalID, List<OrderDetails> orderList) {
        boolean allStatusesValid = orderList.stream()
                .allMatch(orderDetails -> orderDetails != null
                        && orderDetails.getOrderStatus() != null
                        && !orderDetails.getOrderStatus().isEmpty());
        if (allStatusesValid) {
            // logger.info("Processing Signal ID completed: " + signalID);
            orderList.forEach(OrderDetails -> {
                OrderDetails.setSignalOrderStatus(SIGNAL_ORDER_STATUS_COMPLETED);
                try {

                    // String redisKey = OD_TR + orderIdMap.get(OrderDetails.getNon());
                    orderRepository.save(OD_TR + OrderDetails.getOrderUniqueIdentifier(), OrderDetails);
                } catch (Exception e) {
                }
            });
        }

    }

    public boolean isModify(String key) {
        try {
            OrderDetails orderDetails = orderRepository.getOrderDetailsFromRedis(key);
            if (orderDetails != null && orderDetails.getOrderStatus() != null) {
                return OrderStatus.contains(orderDetails.getOrderStatus());
            }
        } catch (Exception e) {
            // Handle exception if needed
        }
        return false;
    }
}
