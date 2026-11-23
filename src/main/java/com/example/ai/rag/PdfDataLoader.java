package com.example.ai.rag;


import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PdfDataLoader {

    @Value("classpath:Eazybytes_HR_Policies.pdf")
    Resource policyFile;

    private VectorStore vectorStore;

    public PdfDataLoader(VectorStore vectorStore){
        this.vectorStore=vectorStore;
    }

    @PostConstruct
    public void loadPdf(){
        TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(policyFile);
        List<Document> docs = tikaDocumentReader.get();
        /// The TokenSplitter will split the document into smaller chunks.
        TokenTextSplitter tokenTextSplitter = TokenTextSplitter.builder()
                        .withChunkSize(200) /// no of tokens per chunk
                        .withMaxNumChunks(400) ///  max tokens per chunk
                        .build();
        vectorStore.add(tokenTextSplitter.split(docs));

    }

}
