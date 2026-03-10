package com.quantlab.core.service;

import com.quantlab.core.model.LoginDetails;
import com.quantlab.core.model.OrderBookResponse;
import com.quantlab.core.model.OrderDetails;
import com.quantlab.core.util.Mapper;
import com.market.proto.tr.*;
import com.quantlab.core.model.PositionResponse;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;

import java.security.PublicKey;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.quantlab.core.service.InteractiveService.loginDetailsMap;
import static java.util.stream.Collectors.toList;

@GrpcService
public class PositionService extends PositionServiceGrpc.PositionServiceImplBase {

    public static Logger logger = LoggerFactory.getLogger(PositionService.class);

    @Autowired
    private Mapper mapper;
    @Autowired
    private TrService trService;

    public static Map<String, Double> loosingMtmMap = new HashMap<>();

    private StreamObserver<PositionResponseStream> positionStreamObserver;

    // Method to start the streaming - to be triggered from InteractiveService when
    // new data is received
    public void startStreaming(StreamObserver<PositionResponseStream> responseObserver) {
        this.positionStreamObserver = responseObserver;
    }

    @Override
    public void streamPositionData(PositionStreamRequest request,
            StreamObserver<PositionResponseStream> responseObserver) {
        // This is triggered by the client, so start the streaming session
        startStreaming(responseObserver);
    }

    // Method to send position data to the client when we receive position updates
    public void sendPositionUpdate(List<PositionResponse> positionResponseList, String userId) {
        logger.info("Sending position update for user: " + userId);

        logger.info("Position response list size: " + positionResponseList.size());
        if (positionStreamObserver != null) {

            List<com.market.proto.tr.PositionResponse> protoList = positionResponseList.stream()
                    .map(p -> mapper.mapPositionResponseToProto(p)).toList();
            PositionResponseStream responseStream = PositionResponseStream.newBuilder()
                    .addAllPositions(protoList)
                    .setUserId(userId)
                    .build();
            positionStreamObserver.onNext(responseStream);
        } else {
            // If the stream is not active, we log or handle the error
            logger.error("Position stream observer is not active.");
        }
    }

    // Mark the stream as completed (typically triggered on stream completion)
    public void completeStream() {
        if (positionStreamObserver != null) {
            positionStreamObserver.onCompleted();
        }
    }

    @Scheduled(fixedRate = 300000)
    public void getPositions() {

        LocalTime now = LocalTime.now(ZoneId.of("Asia/Kolkata"));
        LocalTime marketStart = LocalTime.of(9, 15);
        LocalTime marketEnd = LocalTime.of(15, 30);

        if (now.isBefore(marketStart) || now.isAfter(marketEnd)) {
            return;
        }
        // loginDetailsMap.values().parallelStream().forEach(loginDetails -> {
        // try{
        // List<OrderBookResponse> orderBookResponseList =
        // trService.getOrderBookData(loginDetails);
        //
        // }catch (Exception e){
        // logger.error("Failed to process user " + loginDetails.getUserId() + ": " +
        // e.getMessage());
        // }
        // });

        loginDetailsMap.values().parallelStream()
                .forEach(loginDetails -> {
                    try {
                        List<PositionResponse> positionResponseList = trService.getPositonData(loginDetails);
                        if (positionResponseList != null && !positionResponseList.isEmpty()) {
                            String userId = loginDetails.getUserId();
                            updateLoosingMTM(positionResponseList, userId);
                            sendPositionUpdate(positionResponseList, userId);
                        }

                    } catch (Exception e) {
                        logger.error("Failed to process user " + loginDetails.getUserId() + ": " + e.getMessage());
                    }
                });
    }

    public void updateLoosingMTM(List<PositionResponse> positionResponseList, String userId) {
        try {
            Double losingMTM = 0.0;
            for (PositionResponse position : positionResponseList) {
                Double mtom = Double.valueOf(position.getMtoM());
                if (mtom != null) {
                    if (mtom <= 0) {
                        losingMTM += mtom;
                    }
                }
            }
            loosingMtmMap.put(userId, losingMTM);
        } catch (Exception e) {
            logger.error("Error updating losing MTM for user " + userId + ": " + e.getMessage());
        }
    }

}
