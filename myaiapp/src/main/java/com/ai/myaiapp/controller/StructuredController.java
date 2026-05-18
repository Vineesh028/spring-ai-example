package com.ai.myaiapp.controller;

import com.ai.myaiapp.model.OtaUpdateResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class StructuredController {

    private final ChatClient chatClient;

    public StructuredController(ChatClient.Builder chatClientBuilder){

        this.chatClient = chatClientBuilder.build();
    }


    @Value("classpath:/prompttemplates/userprompttemplate.st")
    Resource userPromptTemplate;

    @Value("classpath:prompttemplates/structuredprompt-single.st")
    Resource structuredPromptTemplate;

    @Value("classpath:prompttemplates/structuredprompt-list.st")
    Resource structuredPromptListTemplate;

    @GetMapping("/structured")
    public ResponseEntity<OtaUpdateResponse> chatBean(@RequestParam("userName") String userName, @RequestParam("userMessage") String userMessage){

        OtaUpdateResponse response = this.chatClient.prompt()
                .system(structuredPromptTemplate)
                .user(promptUserSpec ->
                        promptUserSpec.text(userPromptTemplate)
                                .param("userName", userName)
                                .param("userMessage", userMessage))
                .call().entity(OtaUpdateResponse.class);

        return ResponseEntity.ok(response);

    }

    @GetMapping("/structured-list")
    public ResponseEntity<List<OtaUpdateResponse>> chatBeanList(
            @RequestParam String userName,
            @RequestParam String userMessage) {

        List<OtaUpdateResponse> responses =
                chatClient.prompt()
                        .system(structuredPromptListTemplate)
                        .user(u -> u.text(userPromptTemplate)
                                .param("userName", userName)
                                .param("userMessage", userMessage))
                        .call()
                        .entity(new ParameterizedTypeReference<List<OtaUpdateResponse>>() {});

        return ResponseEntity.ok(responses);
    }
}
