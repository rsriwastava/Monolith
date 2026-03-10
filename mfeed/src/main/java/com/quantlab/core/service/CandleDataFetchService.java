package com.quantlab.core.service;

import com.quantlab.core.queue.MDScheduler;
import com.quantlab.core.model.CandleData;
import com.sf.xts.api.sdk.marketdata.ohlc.OHLCRequest;
import com.sf.xts.api.sdk.marketdata.ohlc.OHLCResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Service
@Slf4j
public class CandleDataFetchService {


    @Autowired
    MDScheduler mdScheduler;

//    @PostConstruct
//    public void init() {
//        try {
//            marketDataApi = new MarketdataClient(this);
//        } catch (IOException e) {
//            logger.error("Error occured in init() :"+ e.getMessage() );
//        }
//    }

    public List<CandleData> fetchCandles(String exchange, int instrumentId,
                                         ZonedDateTime start, ZonedDateTime end,
                                         int compressionType) {

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd yyyy HHmmss", Locale.ENGLISH);
            OHLCRequest request = new OHLCRequest();
            request.exchange = exchange;
            request.exchangeInstrumentId = instrumentId;
            request.startTime = start.format(formatter);
            request.endTime = end.format(formatter);
            request.compressionType = compressionType;

            OHLCResponse response = mdScheduler.fetchCandlesFromApi(request);

            if (response == null || response.getResult() == null
                    || response.getResult().getDataReponse() == null) {
                log.info("No OHLC data found for instrumentId {}", instrumentId);
                return Collections.emptyList();
            }

            String rawData = response.getResult().getDataReponse();
            return parseCandleData(rawData);

        } catch (Exception e) {
            log.error("Error fetching candle data for instrumentId {}", instrumentId, e);
            return Collections.emptyList();
        }
    }

    private List<CandleData> parseCandleData(String dataResponse) {
        List<CandleData> candles = new ArrayList<>();
        try {
            String[] rows = dataResponse.split(",");
            for (String row : rows) {
                if (row.trim().isEmpty()) continue;
                String[] parts = row.split("\\|");
                if (parts.length < 6) continue;

                candles.add(CandleData.builder()
                        .epochTime(Long.parseLong(parts[0])) // use as-is
                        .open(Double.parseDouble(parts[1]))
                        .high(Double.parseDouble(parts[2]))
                        .low(Double.parseDouble(parts[3]))
                        .close(Double.parseDouble(parts[4]))
                        .volume(Double.parseDouble(parts[5]))
                        .build());
            }
        } catch (Exception e) {
            log.error("Error parsing dataReponse: {}", dataResponse, e);
        }
        return candles;
    }



}

