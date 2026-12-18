package com.pawandparcel.reward.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.pawandparcel.reward.RewardTransaction;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RewardSummaryDTO {
    private int totalPoints;
    private List<RewardTransaction> transactions;
}
