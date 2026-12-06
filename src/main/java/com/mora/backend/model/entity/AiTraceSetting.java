package com.mora.backend.model.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter @NoArgsConstructor
public class AiTraceSetting {
    @Id
    private Long spaceId;

    public AiTraceSetting(Long spaceId) {
        this.spaceId = spaceId;
    }
}
