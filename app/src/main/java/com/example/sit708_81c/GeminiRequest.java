package com.example.sit708_81c;

import java.util.ArrayList;
import java.util.List;

public class GeminiRequest {

    private List<Content> contents;

    public GeminiRequest(String userMessage) {
        contents = new ArrayList<>();
        contents.add(new Content(userMessage));
    }

    public List<Content> getContents() {
        return contents;
    }

    public static class Content {
        private List<Part> parts;

        public Content(String text) {
            parts = new ArrayList<>();
            parts.add(new Part(text));
        }

        public List<Part> getParts() {
            return parts;
        }
    }

    public static class Part {
        private String text;

        public Part(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }
    }
}