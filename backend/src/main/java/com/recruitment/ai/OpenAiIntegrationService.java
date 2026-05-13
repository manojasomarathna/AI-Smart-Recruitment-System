package com.recruitment.ai;

import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.service.OpenAiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
@Slf4j
public class OpenAiIntegrationService {

    private final OpenAiService openAiService;

    @Value("${openai.model}")
    private String model;

    public OpenAiIntegrationService(@Value("${openai.api.key}") String apiKey) {
        this.openAiService = new OpenAiService(apiKey, Duration.ofSeconds(60));
    }

    public String summarizeResume(String resumeText) {
        String prompt = """
                Analyze this resume and provide:
                1. Professional summary (2-3 sentences)
                2. Key skills (comma-separated list)
                3. Years of experience
                4. Top 3 strengths
                
                Resume:
                """ + resumeText;
        return callOpenAi(prompt);
    }

    public String extractSkills(String resumeText) {
        String prompt = """
                Extract all technical and soft skills from this resume.
                Return as a JSON array of strings. Only return the JSON array, nothing else.
                
                Resume:
                """ + resumeText;
        return callOpenAi(prompt);
    }

    public String analyzeJobMatch(String resumeText, String jobDescription, String jobRequirements) {
        String prompt = String.format("""
                Analyze how well this candidate matches the job. Return a JSON object with:
                {
                  "matchScore": <number 0-100>,
                  "skillsMatched": "<comma-separated matched skills>",
                  "skillsMissing": "<comma-separated missing skills>",
                  "summary": "<2-3 sentence assessment>"
                }
                
                Job Description: %s
                Job Requirements: %s
                
                Candidate Resume: %s
                
                Return only the JSON object, nothing else.
                """, jobDescription, jobRequirements, resumeText);
        return callOpenAi(prompt);
    }

    public String generateInterviewQuestions(String jobTitle, String jobDescription, String candidateSkills) {
        String prompt = String.format("""
                Generate 5 tailored interview questions for a %s position.
                Consider the job description and candidate's skills.
                Format as a numbered list.
                
                Job Description: %s
                Candidate Skills: %s
                """, jobTitle, jobDescription, candidateSkills);
        return callOpenAi(prompt);
    }

    public String generateCoverLetter(String candidateName, String jobTitle, String company,
                                       String resumeSummary, String jobDescription) {
        String prompt = String.format("""
                Write a professional cover letter for %s applying for %s at %s.
                Keep it concise (3 paragraphs), professional, and tailored.
                
                Candidate Profile: %s
                Job Description: %s
                """, candidateName, jobTitle, company, resumeSummary, jobDescription);
        return callOpenAi(prompt);
    }

    private String callOpenAi(String prompt) {
        try {
            ChatCompletionRequest request = ChatCompletionRequest.builder()
                    .model(model)
                    .messages(List.of(new ChatMessage("user", prompt)))
                    .maxTokens(1000)
                    .temperature(0.7)
                    .build();

            return openAiService.createChatCompletion(request)
                    .getChoices()
                    .get(0)
                    .getMessage()
                    .getContent();
        } catch (Exception e) {
            log.error("OpenAI API call failed: {}", e.getMessage());
            return "AI analysis unavailable at this time.";
        }
    }
}
