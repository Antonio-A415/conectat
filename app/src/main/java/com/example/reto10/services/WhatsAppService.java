package com.example.reto10.services;

import java.io.IOException;

import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class WhatsAppService {

    public void sendMessageVerificacion(String numero, String informacion) {
        OkHttpClient client = new OkHttpClient();

        RequestBody body = new FormBody.Builder()
                .add("token", "ajdhwu215arqoj25")
                .add("to", numero) // usar el parámetro en lugar de un número fijo
                .add("body", informacion) // usar el parámetro
                .build();

        Request request = new Request.Builder()
                .url("https://api.ultramsg.com/instance143219/messages/chat")
                .post(body)
                .addHeader("content-type", "application/x-www-form-urlencoded")
                .build();

        try {
            Response response = client.newCall(request).execute();
            System.out.println(response.body().string());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
