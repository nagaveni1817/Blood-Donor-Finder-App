package com.example.myapplication;

import java.io.Serializable;

public class Request implements Serializable {

    public String name;
    public String bloodGroup;
    public String address;
    public String key;
    public String type; // hospital or blood bank

    public Request() {}
}