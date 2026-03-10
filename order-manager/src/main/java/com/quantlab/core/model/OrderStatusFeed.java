package com.quantlab.core.model;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusFeed {

    @SerializedName("tvalue")
    private String tvalue;

    @SerializedName("name")
    private String name;

    @SerializedName("tt")
    private String tt;

    @SerializedName("a")
    private String a;

    @SerializedName("u")
    private String u;

    @SerializedName("qtf")
    private Integer qtf;

    @SerializedName("ptf")
    private Double ptf;

    @SerializedName("os")
    private String os;

    @SerializedName("pt")
    private String pt;

    @SerializedName("non")
    private String non;

    @SerializedName("fs")
    private Integer fs;

    @SerializedName("uf")
    private Integer uf;

    @SerializedName("od")
    private String od;

    @SerializedName("rpt")
    private String rpt;

    @SerializedName("tk")
    private String tk;

    @SerializedName("eoi")
    private String eoi;

    @SerializedName("ts")
    private String ts;

    @SerializedName("reqid")
    private String reqid;

    @SerializedName("discqty")
    private Integer discqty;

    @SerializedName("fillprc")
    private Double fillprc;

    @SerializedName("trigprc")
    private Double trigprc;

    @SerializedName("ordgentype")
    private String ordgentype;

    @SerializedName("prod")
    private String prod;

    @SerializedName("exchtim")
    private String exchtim;

    @SerializedName("syomid")
    private String syomid;

    @SerializedName("fillid")
    private String fillid;

    @SerializedName("valdate")
    private String valdate;

    @SerializedName("ordcrtria")
    private String ordcrtria;

    @SerializedName("custmtxt")
    private String custmtxt;

    @SerializedName("oumsg")
    private String oumsg;

    @SerializedName("guiordid")
    private String guiordid;

    @SerializedName("unqkey")
    private String unqkey;

    @SerializedName("ordintsts")
    private String ordintsts;

    @SerializedName("e")
    private String e;

    @SerializedName("txt")
    private String txt;

    @SerializedName("usecs")
    private Long usecs;

    @SerializedName("ssboe")
    private Long ssboe;

}
