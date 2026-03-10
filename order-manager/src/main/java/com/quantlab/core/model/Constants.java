package com.quantlab.core.model;

import java.util.ArrayList;
import java.util.List;

public class Constants {

    public static final String ORDER_TYPE_BUY = "B";
    public static final String ORDER_TYPE_SELL = "S";
    public static final String PLACE_ORDER_STATUS_PENDING = "pending";
    public static final String PLACE_ORDER_STATUS_PLACED = "Placed";
    public static final String PLACE_ORDER_STATUS_NA = "NA";
    public static final String PLACE_ORDER_STATUS_COMPLETED = "complete";
    public static final String ORDER_STATUS_PENDING = "pending";
    public static final String ORDER_STATUS_FILLED = "complete";
    public static final String SIGNAL_ORDER_STATUS_PENDING = "pending";
    public static final String SIGNAL_ORDER_STATUS_COMPLETED = "completed";
    public static final String SIGNAL_ORDER_STATUS_NOT_PLACED = "NotPlaced";
    public static final String SIGNAL_ORDER_STATUS_OPEN = "open";
    public static final String OD_TR = "OD_TR_NM_";
    public static final String ORDER_STATUS_REJECTED = "Rejected";
    public static final String MARGIN_NOT_AVAILABLE = "MARGIN NOT AVAILABLE";
    public static final String MARGIN_REJECT_CODE = "11221122";
    public static final String STATUS_OK = "Ok";
    public static final String SOCKET_FLAG_YES = "Yes";
    public static final String SOCKET_FLAG_NO = "No";
    public static final String STATUS_NOT_OK = "Not_Ok";
    public static final String STATUS_NOT_MODIFIED = "not modified";
    public static  String CUG_USERS_LIST = "CUG_USERS_LIST";
    public static final List<String> CUG_USERS = new ArrayList<>(List.of(
            "614598", "1045454", "1055307", "614627", "1052888",
            "1061643", "1052057", "1054754", "1059905", "1067941", "1070680",
            "1065761", "1062554", "1065077", "1060260", "1056348", "336814",
            "1060434", "1060644", "1055346", "1054295", "1067527",
            "1014640", "1051000", "1053886", "1056202", "108263",
            "122860", "207550", "210678", "211877", "226501",
            "3426", "364022", "396584", "414046", "42693",
            "432898", "441303", "532178", "547280", "560310",
            "560451", "578759", "604159", "614635", "74459",
            "810573", "93454", "BY1357", "BY4375", "BY4420",
            "JM284", "PU1464"
    ));

    public static final ArrayList<String> SAFE_STATUS_LIST = new ArrayList<>(List.of("complete", "placed", "completed", "cancelled", "Rejected", "rejected", "Filled", "filled", "Completed", "Cancelled"));

}
