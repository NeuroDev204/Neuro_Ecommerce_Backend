package com.neuro.exception;


public final class Regex {
    public static final String PHONE_NUMBER = "^(?:\\+84|0)(3[2-9]|5[25689]|7[06-9]|8[1-9]|9\\d)\\d{7}$";
    public static final String SEX = "^(MALE|FEMALE|OTHER)$";
    public static final String PASSWORD = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!.@#&()–[{}]:;',?/*~$^+=<>]).{8,20}$";
    public static final String USER_STATUS = "^(LOCK|ACTIVE)$";

}
