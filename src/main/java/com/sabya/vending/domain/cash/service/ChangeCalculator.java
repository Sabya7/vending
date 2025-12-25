package com.sabya.vending.domain.cash.service;

import com.sabya.vending.domain.vending.valueobject.Denomination;
import com.sabya.vending.domain.vending.valueobject.Money;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ChangeCalculator {

    public Map<Denomination, Integer> calculateChange(
            Money amount,
            Map<Denomination, Integer> availableDenominations) {

        long amountInPaise = amount.getAmountInPaise();

        if (amountInPaise == 0) {
            return Collections.emptyMap();
        }

        try {
            Map<Denomination, Integer> greedyResult = calculateChangeGreedy(amount, availableDenominations);
            if (greedyResult != null) {
                return greedyResult;
            }
        } catch (IllegalArgumentException e) {
        }

        return calculateChangeDP(amount, availableDenominations);
    }


    private Map<Denomination, Integer> calculateChangeGreedy(
            Money amount,
            Map<Denomination, Integer> availableDenominations) {
        
        long remaining = amount.getAmountInPaise();
        Map<Denomination, Integer> result = new HashMap<>();
        
        List<Denomination> sortedDenominations = new ArrayList<>(availableDenominations.keySet());
        sortedDenominations.sort((a, b) ->
                Long.compare(b.getValueInPaise(), a.getValueInPaise()));
        
        for (Denomination denom : sortedDenominations) {
            long denomValue = denom.getValueInPaise();
            int availableQty = availableDenominations.getOrDefault(denom, 0);
            
            if (availableQty > 0 && remaining >= denomValue) {
                int count = (int) Math.min(remaining / denomValue, availableQty);
                if (count > 0) {
                    result.put(denom, count);
                    remaining -= denomValue * count;
                }
            }
        }
        
        if (remaining != 0) {
            return null;
        }
        
        return result;
    }


    private Map<Denomination, Integer> calculateChangeDP(
            Money amount,
            Map<Denomination, Integer> availableDenominations) {

        long amountInPaise = amount.getAmountInPaise();

        List<Denomination> sortedDenominations = new ArrayList<>(availableDenominations.keySet());
        sortedDenominations.sort((a, b) ->
                Long.compare(b.getValueInPaise(), a.getValueInPaise()));

        long[] dp = new long[(int) amountInPaise + 1];
        Arrays.fill(dp, Long.MAX_VALUE);
        dp[0] = 0;

        Map<Long, Map<Denomination, Integer>> solution = new HashMap<>();
        solution.put(0L, new HashMap<>());

        for (Denomination denom : sortedDenominations) {
            long denomValue = denom.getValueInPaise();
            int availableQty = availableDenominations.getOrDefault(denom, 0);

            for (long currentAmount = amountInPaise; currentAmount >= denomValue; currentAmount--) {
                for (int count = 1; count <= availableQty; count++) {
                    long prevAmount = currentAmount - (denomValue * count);
                    if (prevAmount >= 0 && dp[(int) prevAmount] != Long.MAX_VALUE) {
                        long newCount = dp[(int) prevAmount] + count;
                        if (newCount < dp[(int) currentAmount]) {
                            dp[(int) currentAmount] = newCount;

                            Map<Denomination, Integer> newSolution = new HashMap<>(
                                    solution.get(prevAmount));
                            newSolution.put(denom,
                                    newSolution.getOrDefault(denom, 0) + count);
                            solution.put(currentAmount, newSolution);
                        }
                    }
                }
            }
        }

        if (dp[(int) amountInPaise] == Long.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "Cannot make exact change for amount: " + amount);
        }

        return solution.get(amountInPaise);
    }

    public boolean canMakeChange(Money amount, Map<Denomination, Integer> availableDenominations) {
        try {
            calculateChange(amount, availableDenominations);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}