package com.quantlab.core.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PositionResponse {

    public String Exchange;
    public String Tsym;
    public String Netqty;
    public String Netamt;
    public String Pcode;
    public String MtoM;
    public String BEP;
    public String LTP;
    public String Instname;
    public String Expdate;
    public String Opttype;
    public String Stikeprc;
    public String Buyavgprc;
    public String Sellavgprc;
    public String Bqty;
    public String Sqty;
    public String Fillbuyamt;
    public String Fillsellamt;
    public String BLQty;
    public String Token;
    public String Symbol;
    public String Exchangeseg;
    public String Fillbuyqty;
    public String Fillsellqty;
    public String s_NetQtyPosConv;
    public String posflag;
    public String sSqrflg;
    public String discQty;
    public String PriceNumerator;
    public String GeneralNumerator;
    public String PriceDenomenator;
    public String GeneralDenomenator;
    public String companyname;
    public String realisedprofitloss;
    public String unrealisedprofitloss;
    public String Type;
    public String UniqueKey;
    public String overallMtoM;
    public String multiplier;
    public String instrumentName;
    public String corporateAction;
    public String PrevClose;
    public String NETCalculationFlag;
    public String ovrlBAvgPrc;
    public String ovrlSAvgPrc;
    public String ovrlBVal;
    public String ovrlSVal;
    public String ovrlNtVal;
    public String ovrlBEP;
    public String ovrlRlzdMtoM;
    public String ovrlUnRlzdMtoM;


    //for net wise positions
    private String netSellamt;       // Net Sell amount
    private String netbuyamt;        // Net Buy amount
    private String netbuyqty;        // Net Buy quantity
    private String netsellqty;       // Net Sell quantity
    private String CFBuyavgprc;      // CF net buy average price
    private String CFsellavgprc;     // CF net sell average price
    private String CFbuyqty;         // CF buy quantity
    private String CFsellqty;        // CF sell quantity
    private String FillbuyamtCF;     // CF fill buy amount
    private String FillsellamtCF;    // CF fill sell amount
    private String actid;            // Account ID
    private String NetBuyavgprc;     // Net Buy average price
    private String NetSellavgprc;    // Net Sell average price
    private String CFActualBAP;      // CF Actual buy average price
    private String CFActualSAP;      // CF Actual sell average price
}
