package com.pfm.util;

import com.google.gson.*;
import com.pfm.model.Expense;
import com.pfm.model.Income;
import com.pfm.model.Transaction;

import java.lang.reflect.Type;
import java.time.LocalDate;

public class GsonFactory {

    public static Gson createGson() {
        return new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(Transaction.class, new TransactionDeserializer())
                .setPrettyPrinting()
                .create();
    }

    private static class LocalDateAdapter implements JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {
        @Override
        public JsonElement serialize(LocalDate src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.toString());
        }

        @Override
        public LocalDate deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            return LocalDate.parse(json.getAsString());
        }
    }

    private static class TransactionDeserializer implements JsonDeserializer<Transaction> {
        @Override
        public Transaction deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            JsonObject jsonObject = json.getAsJsonObject();
            String type = jsonObject.get("type").getAsString();
            try {
                if ("INCOME".equals(type)) {
                    return context.deserialize(json, Income.class);
                } else if ("EXPENSE".equals(type)) {
                    return context.deserialize(json, Expense.class);
                } else {
                    // Default or error
                    return context.deserialize(json, Expense.class);
                }
            } catch (Exception e) {
                throw new JsonParseException("Failed to deserialize transaction: " + e.getMessage());
            }
        }
    }
}
