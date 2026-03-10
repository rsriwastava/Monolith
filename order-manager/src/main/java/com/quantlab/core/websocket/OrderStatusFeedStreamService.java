package com.quantlab.core.websocket;

import com.quantlab.core.model.OSFMapper;
import com.quantlab.core.util.Mapper;
import com.market.proto.tr.*;
import com.google.protobuf.util.JsonFormat;
import io.grpc.stub.StreamObserver;

import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@GrpcService
public class OrderStatusFeedStreamService
        extends OrderStatusFeedStreamServiceGrpc.OrderStatusFeedStreamServiceImplBase {

    private final ExecutorService streamExecutor = Executors.newSingleThreadExecutor();

    @Autowired
    private Mapper mapper;
    public static Logger logger = LoggerFactory.getLogger(OrderStatusFeedStreamService.class);
    private StreamObserver<OrderStatusFeed> OrderStatusFeedStreamObserver;

    @Autowired
    private OpenPositionsSocketHandler socketHandler;

    // Method to start the streaming - to be triggered from InteractiveService when
    // new order book data is received
    public void startStreaming(StreamObserver<OrderStatusFeed> responseObserver) {
        this.OrderStatusFeedStreamObserver = responseObserver;
    }

    @Override
    public void streamOrderStatusFeed(OrderStatusFeedStreamRequest request,
            StreamObserver<OrderStatusFeed> responseObserver) {
        // This is triggered by the client, so start the streaming session
        System.out.println("Starting Order Status Feed Stream");
        startStreaming(responseObserver);
    }

    // Method to send order book data to the client when we receive order book
    // updates
    public void sendOrderBookUpdate(OSFMapper osfMapper) {
        if (OrderStatusFeedStreamObserver != null) {
            // Build the OrderBookResponseStream object from the incoming order book data

            logger.info("Received order book update: " + osfMapper);
            OrderStatusFeed orderStatusFeed = mapper.getOrderFeed(osfMapper);
            logger.info("Socket data final :" + orderStatusFeed);
            // OrderStatusFeedStreamObserver.onNext(orderStatusFeed);
        } else {
            logger.error("Order book stream observer is not active.");
        }
    }

    @Async
    public void sendOrderBookFeedUpdate(OrderStatusFeed orderStatusFeed) {

        logger.info("Socket data final for the order book APi  :" + orderStatusFeed);
        OrderStatusFeedStreamObserver.onNext(orderStatusFeed);

    }

    public void sendToClient(OrderStatusFeed orderStatusFeed) {
        streamExecutor.execute(() -> {
            try {
                logger.info("Socket data final for the order book API: {}", orderStatusFeed);
                if (OrderStatusFeedStreamObserver != null) {
                    OrderStatusFeedStreamObserver.onNext(orderStatusFeed);
                }

                // Broadcast over legacy WebSocket route to connected UI clients
                String jsonResponse = JsonFormat.printer().includingDefaultValueFields().print(orderStatusFeed);
                if (socketHandler != null) {
                    socketHandler.broadcast(jsonResponse);
                }
            } catch (Exception e) {
                logger.error("Send failed for {}", orderStatusFeed.getNestOrderNumber(), e);
            }
        });
    }

    public void completeStream() {
        if (OrderStatusFeedStreamObserver != null) {
            OrderStatusFeedStreamObserver.onCompleted();
        }
    }
}
