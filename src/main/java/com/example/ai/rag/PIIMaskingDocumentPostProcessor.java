package com.example.ai.rag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.postretrieval.document.DocumentPostProcessor;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.regex.Pattern;

public class PIIMaskingDocumentPostProcessor implements DocumentPostProcessor {


    private static final Logger logger = LoggerFactory.getLogger(PIIMaskingDocumentPostProcessor.class);

    // Regex patterns for common PII
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^(?:\\+1[-.\\s]?)?\\(?[2-9]\\d{2}\\)?[-.\\s]?[2-9]\\d{2}[-.\\s]?\\d{4}$",
            Pattern.CASE_INSENSITIVE);

    private static final String EMAIL_REPLACEMENT = "[REDACTED_EMAIL]";
    private static final String PHONE_REPLACEMENT = "[REDACTED_PHONE]";

    private PIIMaskingDocumentPostProcessor() {
    }
    @Override
    public List<Document> process(Query query, List<Document> list) {


        if(CollectionUtils.isEmpty(list)){
            return list;
        }
        logger.info("Masking sensitive information in documents for query: {}", query.text());

        return  list.stream()
                .map(listItem -> {
                    String text = listItem.getText()!=null? listItem.getText():"";
                    //Apply PII Masking
                    String maskedData = maskSensitiveInformation(text);
                    return  listItem.mutate()
                            .text(maskedData)
                            .metadata("pii_masked", true)
                            .build();
                })
                .toList();

    }


    private String maskSensitiveInformation(String text){
        String masked = text;
        //mask emails
        EMAIL_PATTERN.matcher(masked).replaceAll(EMAIL_REPLACEMENT);
        //mask phone number
        PHONE_PATTERN.matcher(masked).replaceAll(PHONE_REPLACEMENT);
        return  masked;
    }

    public static PIIMaskingDocumentPostProcessor builder() {
        return new PIIMaskingDocumentPostProcessor();
    }
}
