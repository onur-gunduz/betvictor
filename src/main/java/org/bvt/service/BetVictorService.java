package org.bvt.service;

import org.apache.logging.log4j.util.Strings;
import org.bvt.dto.ResultDto;
import org.bvt.producer.KafkaProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

@Service
public class BetVictorService {

    @Value("${hipsum.url}")
    private String HIPSUM_URL;

    @Value("${spring.kafka.topic}")
    private String topic;

    private final KafkaProducer kafkaProducer;

    private final RestTemplate restTemplate;

    private final ExecutorService executor;

    @Autowired
    public BetVictorService(RestTemplate restTemplate, KafkaProducer kafkaProducer, ExecutorService executor){
        this.restTemplate = restTemplate;
        this.kafkaProducer = kafkaProducer;
        this.executor = executor;
    }

    public ResultDto processText(int p){
        long startTime = System.currentTimeMillis();

        List<CompletableFuture<String>> futures = new ArrayList<>();

        for(int i = 0; i < p; i++)
            futures.add(CompletableFuture.supplyAsync(this::queryEndpoint, executor));

        List<String> result = futures.stream().map(CompletableFuture::join).toList();

        String mostFrequentWord = getMostFrequentWord(result);
        double avgParagraphSize = getAvgParagraphSize(result);
        double totalProcessingTime = (double) (System.currentTimeMillis() - startTime);
        double avgParagraphProcessingTime =  totalProcessingTime / p;

        ResultDto res = new ResultDto(mostFrequentWord, avgParagraphSize, avgParagraphProcessingTime , totalProcessingTime);
        kafkaProducer.sendMessage(topic, mostFrequentWord, res);

        return res;
    }

    private double getAvgParagraphSize(List<String> result) {
        return result.stream().mapToInt(r -> r.split(" ").length).average().orElse(0);
    }

    private String getMostFrequentWord(List<String> result) {
        Map<String, Integer> wordFreq = new HashMap<>();

        for (String paragraph : result) {
            String[] words = paragraph.replaceAll("[\\p{Punct}&&[^+'_-]]+", "").toLowerCase().split("\\s+");
            for(String word: words) {
                wordFreq.put(word, wordFreq.getOrDefault(word, 0) + 1);
            }
        }

        return wordFreq.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(Strings.EMPTY);
    }

    private String queryEndpoint(){
        return restTemplate.getForObject(HIPSUM_URL, String.class);
    }

}
