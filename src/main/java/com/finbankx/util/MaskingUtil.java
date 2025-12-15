package com.finbankx.util;

public final class MaskingUtil {

    private MaskingUtil() {}

    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        String[] parts = email.split("@");
        String user = parts[0];
        String domain = parts[1];
        String maskedUser = user.length() <= 1 ? "*" : user.charAt(0) + "***";
        String maskedDomain = domain.length() <= 3 ? "***" : domain.charAt(0) + "***" + domain.charAt(domain.length() - 1);
        return maskedUser + "@" + maskedDomain;
    }

    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) {
            return phone;
        }
        return "***-***-" + phone.substring(phone.length() - 4);
    }

    public static String maskAccountNo(String accountNo) {
        if (accountNo == null || accountNo.length() <= 6) {
            return accountNo;
        }
        return accountNo.substring(0, 4) + "****" + accountNo.substring(accountNo.length() - 2);
    }
}

