package com.cena.rcs.board.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BoardDetailDto {
    private Long seq;
    private String nickname;
    private String content;
    private String title;

    @JsonProperty("write_date")
    private String writeDate;

    @JsonProperty("Like")
    private Long like;

    @JsonProperty("ILike")
    private Boolean iLike;
}