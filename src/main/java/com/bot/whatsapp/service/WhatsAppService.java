package com.bot.whatsapp.service;

import com.bot.whatsapp.dto.MessageBody;
import com.bot.whatsapp.dto.Options;
import com.bot.whatsapp.dto.TextMessage;
import com.bot.whatsapp.exeptions.NumberNotRegisteredException;
import com.bot.whatsapp.exeptions.WhatsAppSendException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class WhatsAppService {
    private final WebClient webClient;

    public WhatsAppService(WebClient.Builder builder) {
        String serverUrl = "http://127.0.0.1:8080";
        String apiKey = "1234";

        this.webClient = builder
                .baseUrl(serverUrl)
                .defaultHeader("apikey", apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    public String sendTextMessage(List<String> numbers, String text) {

        StringBuilder result = new StringBuilder();

        for (String number : numbers) {
            var body = new MessageBody(
                    number,
                    new Options(123, "composing"),
                    new TextMessage(text)
            );

            try {
                String response = getResponse(number, body, "/message/sendText/{instance}");

                result.append("✅ Enviado para ").append(number).append(": ").append(response).append("\n");

            } catch (NumberNotRegisteredException ex) {
                result.append("⚠️ Número inválido ou não registrado no WhatsApp: ").append(number).append("\n");
            } catch (Exception ex) {
                result.append("❌ Falha ao enviar para ").append(number).append(": ").append(ex.getMessage()).append("\n");
            }
        }

        return result.toString();
    }

    private String getResponse(String number, MessageBody body, String endpoint) {
        return webClient.post()
                .uri(endpoint, "python_number")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .onStatus(HttpStatusCode::isError, clientResponse ->
                        clientResponse.bodyToMono(String.class)
                                .flatMap(errorBody -> {
                                    // Aqui você pode analisar o JSON do erro
                                    if (errorBody.contains("\"exists\":false")) {
                                        return Mono.error(new NumberNotRegisteredException(number));
                                    } else {
                                        return Mono.error(new WhatsAppSendException(
                                                "Erro ao enviar mensagem para " + number + ": " + errorBody
                                        ));
                                    }
                                })
                )
                .bodyToMono(String.class)
                .block();
    }

}
