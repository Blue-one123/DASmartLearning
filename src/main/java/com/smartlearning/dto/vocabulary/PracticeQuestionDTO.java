package com.smartlearning.dto.vocabulary;

import java.util.List;

/**
 * Response DTO for practice question data.
 */
public class PracticeQuestionDTO {

    private Long id;
    private String type;  // MC_MEANING, LISTEN_WRITE, VI_TO_EN, MATCHING, etc.
    private VocabularyDTO vocabulary;
    private List<OptionDTO> options;  // For MC questions
    private String audioUrl;          // For LISTEN_WRITE
    private String hint;              // For FILL_BLANK
    private Integer maxTime;          // For SPEED_REVIEW (in seconds)
    private String prompt;            // Question prompt text
    private List<MatchingPairDTO> matchingPairs;  // For MATCHING questions

    // Constructors
    public PracticeQuestionDTO() {}

    public PracticeQuestionDTO(Long id, String type, VocabularyDTO vocabulary) {
        this.id = id;
        this.type = type;
        this.vocabulary = vocabulary;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public VocabularyDTO getVocabulary() { return vocabulary; }
    public void setVocabulary(VocabularyDTO vocabulary) { this.vocabulary = vocabulary; }

    public List<OptionDTO> getOptions() { return options; }
    public void setOptions(List<OptionDTO> options) { this.options = options; }

    public String getAudioUrl() { return audioUrl; }
    public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }

    public String getHint() { return hint; }
    public void setHint(String hint) { this.hint = hint; }

    public Integer getMaxTime() { return maxTime; }
    public void setMaxTime(Integer maxTime) { this.maxTime = maxTime; }

    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }

    public List<MatchingPairDTO> getMatchingPairs() { return matchingPairs; }
    public void setMatchingPairs(List<MatchingPairDTO> matchingPairs) { this.matchingPairs = matchingPairs; }
}
