package com.example.myapplication.utils;

import android.util.Base64;
import org.json.JSONException;
import org.json.JSONObject;

public class JwtUtils {
    public static String getUserIdFromToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return null;
            }
            String payload = parts[1];
            payload = payload.replace('-', '+').replace('_', '/');
            switch (payload.length() % 4) {
                case 2: payload += "=="; break;
                case 3: payload += "="; break;
            }
            byte[] decodedBytes = Base64.decode(payload, Base64.DEFAULT);
            String decodedPayload = new String(decodedBytes);

            JSONObject jsonObject = new JSONObject(decodedPayload);

            if (jsonObject.has("id")) {
                return jsonObject.getString("id");
            } else if (jsonObject.has("sub")) {
                return jsonObject.getString("sub");
            } else {
                return null;
            }
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }
}
