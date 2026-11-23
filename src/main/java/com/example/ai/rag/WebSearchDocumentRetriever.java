package com.example.ai.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.http.HttpHeaders;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.util.ArrayList;
import java.util.List;

public class WebSearchDocumentRetriever implements DocumentRetriever {

    private static final Logger logger = LoggerFactory.getLogger(WebSearchDocumentRetriever.class);

    private static final String TAVILY_API_KEY = "TAVILY_SEARCH_API_KEY";
    private static final String TAVILY_BASE_URL = "https://api.tavily.com/search";
    private static final int DEFAULT_RESULT_LIMIT = 5; // select top5 pages/results
    private final int resultLimit;
    private final RestClient restClient;


    public WebSearchDocumentRetriever(RestClient.Builder clientBuilder, int resultLimit) throws IllegalAccessException {
        String apiKey = System.getenv(TAVILY_API_KEY);
        this.restClient = clientBuilder
                .baseUrl(TAVILY_BASE_URL)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
        if(resultLimit<=0){
            throw new IllegalAccessException("resultLimit should be greater than 0");
        }
        this.resultLimit= resultLimit;

    }

    /**
     * Retreives documents from underlying data source based on the given query
     * @param query
     * @return
     */
    @Override
    public List<Document> retrieve(Query query) {

        String q = query.text();
        TavilyResponsePayload response = restClient.post()
                .body(new TavilyRequestPayload(q, "advanced", resultLimit))
                .retrieve()
                .body(TavilyResponsePayload.class);

        if(response == null  || CollectionUtils.isEmpty(response.results())){
            return List.of();
        }
        List<Document> docs = new ArrayList<>(response.results().size());
        for(TavilyResponsePayload.Hit hit :response.results()){
            //Map each Tavily hit into a Spring AI Document with metadata and score.
            Document doc = Document.builder()
                    .text(hit.content)
                    .metadata("title", hit.title)
                    .metadata("url", hit.url)
                    .score(hit.score)
                    .build();
            docs.add(doc);
        }
        return docs;
    }

    ///we have implemented the builder design pattern for this class
    public static Builder builder(){
        return new Builder();
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    record TavilyRequestPayload(String query, String searchDepth, int maxResults){}

    ///this is a nested record structure similar to nested class
    record TavilyResponsePayload(List<Hit> results){
        record Hit(String title, String url, String content, Double score){}
    }


    public static class Builder{
        private RestClient.Builder clientBuilder;
        private int resultLimit;

        private Builder(){}

        public Builder clientBuilder(RestClient.Builder clientBuilder){
            this.clientBuilder = clientBuilder;
            return this;
        }

        public Builder maxResults(int maxResults){
            if(maxResults<=0){
                throw new IllegalArgumentException("max results cannot be greater than 0");
            }
            this.resultLimit=maxResults;
            return this;
        }

        public WebSearchDocumentRetriever build() throws IllegalAccessException {
            return new WebSearchDocumentRetriever(this.clientBuilder, this.resultLimit);
        }

    }
}
