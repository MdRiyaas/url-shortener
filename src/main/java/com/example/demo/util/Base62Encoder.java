package com.example.demo.util;

public class Base62Encoder {

    private static final String BASE62 = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    public static String encode(long value) {
        if (value == 0) {
            return String.valueOf(BASE62.charAt(0));
        }

        StringBuilder sb = new StringBuilder();
        while (value > 0) {
            int index = (int) (value % 62);
            sb.append(BASE62.charAt(index));
            value /= 62;
        }
        return sb.reverse().toString();
    }
}

