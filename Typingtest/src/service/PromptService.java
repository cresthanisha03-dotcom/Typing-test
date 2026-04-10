package service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.ConcurrentHashMap;

public class PromptService {
    private static final List<String> BEGINNER_PROMPTS = List.of(
            "The quick brown fox jumps over the lazy dog while a calm breeze moves through the trees.",
            "Typing every day builds confidence and helps students improve both speed and accuracy over time.",
            "Simple practice routines can create strong habits when each session is focused and consistent.");

    private static final List<String> INTERMEDIATE_PROMPTS = List.of(
            "Software design becomes easier to understand when each class has one clear responsibility and meaningful names.",
            "A productive typing session balances rhythm, focus, and patience so that accuracy improves along with speed.",
            "Academic projects are stronger when requirements, database structure, and user interface behavior all align.");

    private static final List<String> ADVANCED_PROMPTS = List.of(
            "Developers often discover that consistent measurement, thoughtful architecture, and careful exception handling produce more reliable systems.",
            "Practicing with punctuation, varied sentence lengths, and unfamiliar vocabulary helps typists adapt to realistic professional writing tasks.",
            "A well-structured application separates presentation, business logic, persistence, and state management to remain maintainable over time.");

    private static final List<String> EXPERT_PROMPTS = List.of(
            "Sophisticated software systems remain reliable when concurrency, observability, failure recovery, and disciplined abstractions are designed together from the beginning.",
            "Expert typists adapt quickly to punctuation-heavy prose, technical terminology, and long-form instructions without sacrificing rhythm, precision, or sustained concentration.",
            "A well-structured application separates presentation, business logic, persistence, and state management to remain maintainable over time.");

    private final Map<String, String> lastPromptByDifficulty = new ConcurrentHashMap<>();

    public String getPromptByDifficulty(String difficulty) {
        List<String> prompts;
        switch (difficulty) {
            case "BEGINNER":
                prompts = BEGINNER_PROMPTS;
                break;
            case "ADVANCED":
                prompts = ADVANCED_PROMPTS;
                break;
            case "EXPERT":
                prompts = EXPERT_PROMPTS;
                break;
            default:
                prompts = INTERMEDIATE_PROMPTS;
                break;
        }

        String normalizedDifficulty = difficulty == null ? "INTERMEDIATE" : difficulty;
        String previousPrompt = lastPromptByDifficulty.get(normalizedDifficulty);
        String selectedPrompt = prompts.get(ThreadLocalRandom.current().nextInt(prompts.size()));

        if (prompts.size() > 1 && selectedPrompt.equals(previousPrompt)) {
            int previousIndex = prompts.indexOf(selectedPrompt);
            int nextIndex = (previousIndex + 1 + ThreadLocalRandom.current().nextInt(prompts.size() - 1)) % prompts.size();
            selectedPrompt = prompts.get(nextIndex);
        }

        lastPromptByDifficulty.put(normalizedDifficulty, selectedPrompt);
        return selectedPrompt;
    }

    public String buildPromptForWordTarget(int targetWords, String difficulty) {
        StringBuilder builder = new StringBuilder();
        int wordCount = 0;

        while (wordCount < targetWords) {
            String prompt = getPromptByDifficulty(difficulty);
            builder.append(prompt).append(' ');
            wordCount = countWords(builder.toString());
        }

        return trimToWordTarget(builder.toString().trim(), targetWords);
    }

    private String trimToWordTarget(String text, int targetWords) {
        String[] words = text.split("\\s+");
        StringBuilder builder = new StringBuilder();

        for (int index = 0; index < Math.min(targetWords, words.length); index++) {
            builder.append(words[index]);
            if (index < targetWords - 1) {
                builder.append(' ');
            }
        }

        return builder.toString();
    }

    private int countWords(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return 0;
        }
        return trimmed.split("\\s+").length;
    }
}
