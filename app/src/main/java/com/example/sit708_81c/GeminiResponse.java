package com.example.sit708_81c;

import java.util.List;

public class GeminiResponse {

    private List<Candidate> candidates;

    public String getReplyText() {
        try {
            if (candidates != null &&
                    !candidates.isEmpty() &&
                    candidates.get(0).content != null &&
                    candidates.get(0).content.parts != null &&
                    !candidates.get(0).content.parts.isEmpty()) {

                return candidates.get(0).content.parts.get(0).text;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "Sorry, I could not generate a response.";
    }

    public static class Candidate {
        Content content;
    }

    public static class Content {
        List<Part> parts;
    }

    public static class Part {
        String text;
    }
}
