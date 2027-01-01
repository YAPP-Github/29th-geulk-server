package com.yapp.geulk.room.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateRoomRequest(
        @NotBlank
        @Size(max = 20)
        String name,

        @Size(max = 50)
        String penaltyContent,

        @Min(1)
        @Max(10)
        Integer penaltyThreshold
) {
    @JsonIgnore
    @AssertTrue
    public boolean isPenaltyPaired() {
        if (penaltyContent == null) {
            return penaltyThreshold == null;
        }
        return !penaltyContent.isBlank() && penaltyThreshold != null;
    }
}
