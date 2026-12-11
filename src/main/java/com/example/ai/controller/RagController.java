package com.example.ai.controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    @Value("classpath:/PromptTemplate/systemPromptRandomDataTemplate.st")
    private Resource randomPromptTemplate;

    @Value("classpath:/PromptTemplate/systemPromptPDFDataTemplate.st")
    private Resource pdfPromptTemplate;

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final ChatClient webSearchClient;
    private final ChatClient ragChatClient;


    public RagController(@Qualifier("chatMemoryChatClient") ChatClient chatClient,
                         VectorStore vectorStore,
                         @Qualifier("webSearchRAGChatClient") ChatClient webSearchClient,
                         @Qualifier("ragChatClient") ChatClient ragChatClient) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
        this.webSearchClient = webSearchClient;
        this.ragChatClient = ragChatClient;
    }

    @GetMapping("/random/chat")
    public ResponseEntity<String> randomChat(@RequestHeader("username")String username,
                                             @RequestParam("message")String message){
        /*
        The bottom line is the below lines till will be replaced
         */
        /*username is for chatmemory purpose and message is the actual user question being sent to the LLM.
        topK and similarityThreshold are fine tuning methods. topK method searches only the top 3 documents during the
        search method.The more the documents, the more the tokens it will consume when it is passed to the LLM as input
        SimilarityThreshold, selects those documents whose probability is 50% or more than that. */
        /*SearchRequest searchRequest = SearchRequest.builder().query(message).topK(3).similarityThreshold(0.5).build();
        /// since we have some filtering criteria we pass the object of searchRequest or else
        /// we pass the query directly.
        List<Document> similarDocs = vectorStore.similaritySearch(searchRequest);

        /// So first with the help of map() method, I'm trying to fetch the actual text information present in the Document.
        /// each of the document object I'm trying to collect as a single string, where each document text is going
        /// to be separated by using a line separator.
        String similarContext = similarDocs.stream().map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));
        System.out.println(similarContext);
        /// sending the LLM, the prompt containing the user question and the context given by the vectorDB.
         */
        String result = chatClient.prompt()
//                .system(promptSystemSpec ->
//                    promptSystemSpec.text(randomPromptTemplate)
//                            .param("documents", similarContext)
//
//                )
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, username))
                .user(message)
                .call()
                .content();
        return  ResponseEntity.ok(result);
    }


    @GetMapping("/document/chat")
    public ResponseEntity<String> documentChat(@RequestHeader("username")String username,
                                             @RequestParam("message")String message){
//        SearchRequest searchRequest = SearchRequest.builder().query(message).topK(3).similarityThreshold(0.5).build();
//        List<Document> similarDocs = vectorStore.similaritySearch(searchRequest);
//
//        String similarContext = similarDocs.stream().map(Document::getText)
//                .collect(Collectors.joining(System.lineSeparator()));
//        System.out.println(similarContext);
        String result = ragChatClient.prompt()
//                .system(promptSystemSpec ->
//                        promptSystemSpec.text(pdfPromptTemplate)
//                                .param("documents", similarContext)
//
//                )
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, username))
                .user(message)
                .call()
                .content();
        return  ResponseEntity.ok(result);
    }


    @GetMapping("/web-search/chat")
    public ResponseEntity<String> webSearchChat(@RequestHeader("username") String username,
                                                @RequestParam("message")String message){
        String result = webSearchClient.prompt()
//                .system(promptSystemSpec ->
//                    promptSystemSpec.text(randomPromptTemplate)
//                            .param("documents", similarContext)
//
//                )
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, username))
                .user(message)
                .call()
                .content();
        return  ResponseEntity.ok(result);

    }

}
