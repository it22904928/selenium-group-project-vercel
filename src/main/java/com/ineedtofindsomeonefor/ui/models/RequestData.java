package com.ineedtofindsomeonefor.ui.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)

public class RequestData {
    private String date;
    private String seeker;
    private String purpose;
    private String message;
}
