package org.bvt.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ResultDto(@JsonProperty("freq_word") String mostFrequentWord,
                        @JsonProperty("avg_paragraph_size") Double avgParagraphSize,
                        @JsonProperty("avg_paragraph_processing_time") Double avgParagraphProcessingTime,
                        @JsonProperty("total_processing_time") Double totalProcessingTime
) {}