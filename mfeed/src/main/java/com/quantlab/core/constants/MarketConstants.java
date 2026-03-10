package com.quantlab.core.constants;

/**
 * Constants for market data instruments and exchange segments.
 * Centralizes magic numbers for better maintainability.
 */
public final class MarketConstants {

    private MarketConstants() {
        // Prevent instantiation
    }

    // ===== Index Instrument IDs =====
    public static final int NIFTY_INSTRUMENT_ID = 26000;
    public static final int BANKNIFTY_INSTRUMENT_ID = 26001;
    public static final int NIFTYIT_INSTRUMENT_ID = 26005;
    public static final int FINNIFTY_INSTRUMENT_ID = 26034;
    public static final int SENSEX_INSTRUMENT_ID = 26065;
    public static final int BANKEX_INSTRUMENT_ID = 26118;

    // ===== Exchange Segments =====
    public static final int NSE_CM = 1; // NSE Cash Market
    public static final int NSE_FO = 2; // NSE Futures & Options
    public static final int BSE_CM = 11; // BSE Cash Market
    public static final int BSE_FO = 12; // BSE Futures & Options

    // ===== Index Names =====
    public static final String NIFTY = "NIFTY";
    public static final String BANKNIFTY = "BANKNIFTY";
    public static final String FINNIFTY = "FINNIFTY";
    public static final String SENSEX = "SENSEX";
    public static final String BANKEX = "BANKEX";

    // ===== Option Types =====
    public static final String CALL_OPTION = "CE";
    public static final String PUT_OPTION = "PE";

    // ===== Series Types =====
    public static final String SERIES_OPTIDX = "OPTIDX";
    public static final String SERIES_FUTIDX = "FUTIDX";
    public static final String SERIES_IO = "IO";

    // ===== Exchange Names =====
    public static final String EXCHANGE_NSEFO = "NSEFO";
    public static final String EXCHANGE_BSEFO = "BSEFO";
    public static final String EXCHANGE_NSECM = "NSECM";
    public static final String EXCHANGE_BSECM = "BSECM";

    // ===== Redis Key Prefixes =====
    public static final String REDIS_PREFIX_MARKET_DATA = "MD_";
    public static final String REDIS_PREFIX_TOUCH_LINE = "TL_";
    public static final String REDIS_PREFIX_EXPIRY = "EXP_";
    public static final String REDIS_PREFIX_LOT = "LOT_";
    public static final String REDIS_PREFIX_INDEX_LIST = "INDEX_LIST_";

    // ===== Time Constants =====
    public static final int MARKET_OPEN_HOUR = 9;
    public static final int MARKET_OPEN_MINUTE = 15;
    public static final int MARKET_CLOSE_HOUR = 15;
    public static final int MARKET_CLOSE_MINUTE = 30;

    // ===== Default Values =====
    public static final double DEFAULT_RISK_FREE_RATE = 0.0675;
    public static final int DEFAULT_BATCH_SIZE = 100;
    public static final long SWITCHOVER_THRESHOLD_MS = 3000;

    /**
     * Get index name by instrument ID.
     */
    public static String getIndexNameByInstrumentId(int instrumentId) {
        return switch (instrumentId) {
            case NIFTY_INSTRUMENT_ID -> NIFTY;
            case BANKNIFTY_INSTRUMENT_ID -> BANKNIFTY;
            case FINNIFTY_INSTRUMENT_ID -> FINNIFTY;
            case SENSEX_INSTRUMENT_ID -> SENSEX;
            case BANKEX_INSTRUMENT_ID -> BANKEX;
            default -> null;
        };
    }

    /**
     * Check if instrument ID is a known index.
     */
    public static boolean isKnownIndex(int instrumentId) {
        return instrumentId == NIFTY_INSTRUMENT_ID ||
                instrumentId == BANKNIFTY_INSTRUMENT_ID ||
                instrumentId == FINNIFTY_INSTRUMENT_ID ||
                instrumentId == SENSEX_INSTRUMENT_ID ||
                instrumentId == BANKEX_INSTRUMENT_ID;
    }

    /**
     * Get exchange segment for FO based on index name.
     */
    public static int getFOExchangeSegment(String indexName) {
        if (SENSEX.equalsIgnoreCase(indexName) || BANKEX.equalsIgnoreCase(indexName)) {
            return BSE_FO;
        }
        return NSE_FO;
    }
}
